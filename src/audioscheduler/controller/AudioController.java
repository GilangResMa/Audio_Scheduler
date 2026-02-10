package audioscheduler.controller;

import audioscheduler.model.Schedule;
import audioscheduler.model.ScheduleManager;
import audioscheduler.view.MainView;
import javax.sound.sampled.*;
import javazoom.jl.player.Player;
import javax.swing.SwingUtilities;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.nio.ByteBuffer;

public class AudioController {
    
    private MainView view;
    private ScheduleManager scheduleManager;
    
    private Clip currentClip;
    private Player mp3Player;
    
    private Timer scheduler;
    private Set<String> playedToday;
    
    public AudioController(MainView view) {
        this.view = view;
        this.scheduleManager = new ScheduleManager();
        this.playedToday = new HashSet<>();
        
        view.setController(this);
        refreshScheduleList();
        startScheduler();
    }
    

    public void addSchedule() {
        try {
            String timeStr = view.getTimeInput();
            String audioPath = view.getAudioPathInput();
            String description = view.getDescriptionInput();
            
            System.out.println("Adding schedule - Time: " + timeStr + ", Audio: " + audioPath);
            
            if (timeStr.isEmpty() || audioPath.isEmpty()) {
                view.showError("Waktu dan file audio harus diisi!", "Error");
                return;
            }
    
            timeStr = timeStr.replace('.', ':');
            if (!isValidTime(timeStr)) {
                view.showError("Format waktu tidak valid! Gunakan HH.MM (contoh: 00.00)", "Error");
                return;
            }
            
            File audioFile = new File(audioPath);
            System.out.println("Checking audio file: " + audioFile.getAbsolutePath() + " - Exists: " + audioFile.exists());
            if (!audioFile.exists()) {
                view.showError("File audio tidak ditemukan!\nPath: " + audioFile.getAbsolutePath(), "Error");
                return;
            }
            
            ArrayList<String> selectedDays = view.getSelectedDays();
            if (selectedDays.isEmpty()) {
                view.showError("Pilih minimal satu hari!", "Error");
                return;
            }
            
            if (description.isEmpty()) {
                description = audioFile.getName();
            }
            
            String localAudioPath = copyAudioToLocalFolder(audioFile);
            
            Schedule schedule = new Schedule(timeStr, localAudioPath, description, selectedDays);
            scheduleManager.addSchedule(schedule);
            refreshScheduleList();
            
            view.clearInputs();
            
            String displayTime = timeStr.replace(':', '.');
            view.setStatusText("Jadwal ditambahkan: " + displayTime + " WIB - " + description);
            
            System.out.println("Schedule added successfully!");
        } catch (Exception e) {
            System.err.println("Error in addSchedule: " + e.getMessage());
            e.printStackTrace();
            view.showError("Gagal menambah jadwal: " + e.getMessage(), "Error");
        }
    }

    public void deleteSchedule() {
        Schedule selectedSchedule = view.getSelectedSchedule();
        if (selectedSchedule == null) {
            view.showWarning("Pilih jadwal yang akan dihapus!", "Peringatan");
            return;
        }
        
        if (view.showConfirmDialog("Hapus jadwal yang dipilih?", "Konfirmasi")) {
            if (scheduleManager.deleteSchedule(selectedSchedule)) {
                refreshScheduleList();
                view.setStatusText("Jadwal dihapus");
            } else {
                view.showError("Gagal menghapus jadwal", "Error");
            }
        }
    }
    
    public void testPlay() {
        Schedule schedule = view.getSelectedSchedule();
        if (schedule == null) {
            view.showWarning("Pilih jadwal untuk di-test!", "Peringatan");
            return;
        }
        
        if (schedule != null) {
            playAudio(schedule.getAudioPath(), schedule.getDescription(), false, "");
        }
    }
    
    public void stopAudio() {
        if (currentClip != null && currentClip.isRunning()) {
            currentClip.stop();
            currentClip.close();
        }
        if (mp3Player != null) {
            mp3Player.close();
        }
        view.setStatusText("Audio dihentikan");
    }
    
    private String copyAudioToLocalFolder(File sourceFile) throws IOException {
        File audioDir = new File("audio");
        if (!audioDir.exists()) {
            audioDir.mkdirs();
            System.out.println("Created audio folder: " + audioDir.getAbsolutePath());
        }
        
        String fileName = sourceFile.getName();
        File destFile = new File(audioDir, fileName);
        
        int counter = 1;
        String nameWithoutExt = fileName.substring(0, fileName.lastIndexOf('.'));
        String extension = fileName.substring(fileName.lastIndexOf('.'));
        
        while (destFile.exists() && !Files.isSameFile(sourceFile.toPath(), destFile.toPath())) {
            fileName = nameWithoutExt + "_" + counter + extension;
            destFile = new File(audioDir, fileName);
            counter++;
        }
        
        if (!destFile.exists()) {
            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Copied audio file to: " + destFile.getAbsolutePath());
        } else {
            System.out.println("Audio file already exists: " + destFile.getAbsolutePath());
        }
        
        return "audio" + File.separator + fileName;
    }

    private void playAudio(String audioPath, String description, boolean showTime, String timeStr) {
        new Thread(() -> {
            try {
                stopAudio();
                
                String message = showTime ? 
                    "Memutar [" + timeStr.replace(':', '.') + " WIB]: " + description :
                    "Memutar: " + description;
                
                SwingUtilities.invokeLater(() -> view.setStatusText(message));
                
                File audioFile = new File(audioPath);
                String fileName = audioPath.toLowerCase();
                
                if (fileName.endsWith(".mp3")) {
                    FileInputStream fis = new FileInputStream(audioFile);
                    BufferedInputStream bis = new BufferedInputStream(fis);
                    mp3Player = new Player(bis);
                    mp3Player.play();
                } else {
                    AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
                    currentClip = AudioSystem.getClip();
                    currentClip.open(audioStream);
                    currentClip.start();
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> 
                    view.setStatusText("Error memutar audio: " + e.getMessage()));
            }
        }).start();
    }
    
    private void refreshScheduleList() {
        ArrayList<Schedule> sortedSchedules = scheduleManager.getSortedSchedules();
        view.refreshScheduleTable(sortedSchedules);
    }
    
    private void startScheduler() {
        scheduler = new Timer(true);
        scheduler.scheduleAtFixedRate(new TimerTask() {
            private LocalDate lastDate = LocalDate.now();
            
            @Override
            public void run() {
                LocalTime now = LocalTime.now();
                String currentTime = now.format(DateTimeFormatter.ofPattern("HH:mm"));
                String currentDay = getCurrentDay();
                LocalDate currentDate = LocalDate.now();
                
                // Reset played list at midnight
                if (!currentDate.equals(lastDate)) {
                    playedToday.clear();
                    lastDate = currentDate;
                }
                
                ArrayList<Schedule> schedules = scheduleManager.getAllSchedules();
                for (int i = 0; i < schedules.size(); i++) {
                    Schedule schedule = schedules.get(i);
                    String key = i + "_" + currentDate + "_" + schedule.getTime();
                    
                    if (schedule.getTime().equals(currentTime) && 
                        schedule.getDays().contains(currentDay) &&
                        !playedToday.contains(key)) {
                        
                        playAudio(schedule.getAudioPath(), schedule.getDescription(), 
                                 true, schedule.getTime());
                        playedToday.add(key);
                    }
                }
            }
        }, 0, 30000); 
    }
    
    private String getCurrentDay() {
        String[] days = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
        return days[LocalDate.now().getDayOfWeek().getValue() % 7];
    }
    
    private boolean isValidTime(String time) {
        try {
            LocalTime.parse(time, DateTimeFormatter.ofPattern("HH:mm"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
