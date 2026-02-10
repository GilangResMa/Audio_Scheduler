package audioscheduler.model;

import org.json.simple.*;
import org.json.simple.parser.*;
import java.io.*;
import java.util.ArrayList;

public class ScheduleManager {
    private ArrayList<Schedule> schedules;
    private String scheduleFilePath;
    
    public ScheduleManager() {
        schedules = new ArrayList<>();
        scheduleFilePath = "schedules.json";
        loadSchedules();
    }

    public void addSchedule(Schedule schedule) {
        schedules.add(schedule);
        saveSchedules();
    }
    
    public boolean deleteSchedule(int index) {
        if (index >= 0 && index < schedules.size()) {
            schedules.remove(index);
            saveSchedules();
            return true;
        }
        return false;
    }
    
    public boolean deleteSchedule(Schedule schedule) {
        if (schedule == null) return false;

        for (int i = 0; i < schedules.size(); i++) {
            Schedule s = schedules.get(i);
            if (s.getTime().equals(schedule.getTime()) &&
                s.getAudioPath().equals(schedule.getAudioPath()) &&
                s.getDescription().equals(schedule.getDescription()) &&
                s.getDays().equals(schedule.getDays())) {
                schedules.remove(i);
                saveSchedules();
                return true;
            }
        }
        return false;
    }
    
    public ArrayList<Schedule> getAllSchedules() {
        return schedules;
    }
    
    public Schedule getSchedule(int index) {
        if (index >= 0 && index < schedules.size()) {
            return schedules.get(index);
        }
        return null;
    }
    
    public ArrayList<Schedule> getSortedSchedules() {
        ArrayList<Schedule> sortedSchedules = new ArrayList<>(schedules);
        sortedSchedules.sort((s1, s2) -> {
            if (s1.getDays().size() == 7 && s2.getDays().size() != 7) return -1;
            if (s1.getDays().size() != 7 && s2.getDays().size() == 7) return 1;
            
            String[] dayOrder = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
            int day1Index = 7, day2Index = 7;
            
            for (int i = 0; i < dayOrder.length; i++) {
                if (s1.getDays().contains(dayOrder[i]) && day1Index == 7) {
                    day1Index = i;
                }
                if (s2.getDays().contains(dayOrder[i]) && day2Index == 7) {
                    day2Index = i;
                }
            }
            
            return Integer.compare(day1Index, day2Index);
        });
        
        return sortedSchedules;
    }
    
    @SuppressWarnings("unchecked")
    private void saveSchedules() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (Schedule schedule : schedules) {
                JSONObject obj = new JSONObject();
                obj.put("time", schedule.getTime());
                obj.put("audio_path", schedule.getAudioPath());
                obj.put("description", schedule.getDescription());
                
                JSONArray daysArray = new JSONArray();
                for (String day : schedule.getDays()) {
                    daysArray.add(day);
                }
                obj.put("days", daysArray);
                obj.put("enabled", true);
                jsonArray.add(obj);
            }
            
            try (FileWriter file = new FileWriter(scheduleFilePath)) {
                file.write(jsonArray.toJSONString());
                file.flush();
            }
        } catch (Exception e) {
            System.err.println("Failed to save schedules: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadSchedules() {
        File file = new File(scheduleFilePath);
        if (!file.exists()) {
            return;
        }
        
        try {
            JSONParser parser = new JSONParser();
            JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(file));
            
            for (Object obj : jsonArray) {
                JSONObject jsonObj = (JSONObject) obj;
                String time = (String) jsonObj.get("time");
                String audioPath = (String) jsonObj.get("audio_path");
                String description = (String) jsonObj.get("description");
                
                JSONArray daysArray = (JSONArray) jsonObj.get("days");
                ArrayList<String> days = new ArrayList<>();
                for (Object day : daysArray) {
                    days.add((String) day);
                }
                
                schedules.add(new Schedule(time, audioPath, description, days));
            }
        } catch (Exception e) {
            System.err.println("Failed to load schedules: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
