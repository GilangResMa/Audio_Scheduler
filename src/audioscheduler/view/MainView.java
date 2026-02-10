package audioscheduler.view;

import audioscheduler.controller.AudioController;
import audioscheduler.model.Schedule;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainView extends JFrame {
    
    private JTextField timeEntry;
    private JTextField audioPathEntry;
    private JTextField descEntry;
    private Map<String, JCheckBox> dayCheckboxes;
    private DefaultTableModel tableModel;
    private JTable scheduleTable;
    private JLabel statusLabel;
    private ArrayList<Schedule> currentSortedSchedules;
    
    private AudioController controller;
    
    public MainView() {
        dayCheckboxes = new HashMap<>();
        initComponents();
    }
    
    public void setController(AudioController controller) {
        this.controller = controller;
    }
    
    private void initComponents() {
        setTitle("Announcement Scheduler v1.0");
        setSize(1050, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        BackgroundPanel backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(new BorderLayout());
        setContentPane(backgroundPanel);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setOpaque(false);
        
        mainPanel.add(createHeader());
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createInputPanel());
        mainPanel.add(Box.createVerticalStrut(15));        
        mainPanel.add(createScheduleListPanel());
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(createControlPanel());
        JPanel statusBar = createStatusBar();
        
        backgroundPanel.add(mainPanel, BorderLayout.CENTER);
        backgroundPanel.add(statusBar, BorderLayout.SOUTH);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BorderLayout(15, 0));
        header.setBackground(new Color(91, 155, 213));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JLabel logo = new JLabel();
        int logoWidth = 0;
        int logoHeight = 0;
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/audioscheduler/Logo.png"));
            logoWidth = icon.getIconWidth() / 4;
            logoHeight = icon.getIconHeight() / 4;
            
            Image originalImg = icon.getImage();
            BufferedImage scaledImg = new BufferedImage(logoWidth, logoHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = scaledImg.createGraphics();
            
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
            
            g2d.drawImage(originalImg, 0, 0, logoWidth, logoHeight, null);
            g2d.dispose();
            
            logo.setIcon(new ImageIcon(scaledImg));
        } catch (Exception e) {
            logo.setFont(new Font("Segoe UI", Font.PLAIN, 40));
            logo.setForeground(Color.WHITE);
            logoWidth = 60;
        }
        
        JLabel spacer = new JLabel();
        spacer.setPreferredSize(new Dimension(logoWidth, logoHeight));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        
        JLabel title = new JLabel("Pemutar Pengumuman Otomatis");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Kelola pemutaran pengumuman menggunakan audio secara otomatis sesuai jadwal");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(new Color(245, 245, 245));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titlePanel.add(Box.createVerticalGlue());
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);
        titlePanel.add(Box.createVerticalGlue());
        
        header.add(logo, BorderLayout.WEST);
        header.add(titlePanel, BorderLayout.CENTER);
        header.add(spacer, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createInputPanel() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.X_AXIS));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));
        
        TransparentPanel inputGroup = new TransparentPanel(0.20f);
        inputGroup.setLayout(new BorderLayout());
        inputGroup.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(91, 155, 213), 2),
            "Tambah Jadwal Baru",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        inputGroup.setPreferredSize(new Dimension(950, 280));
        inputGroup.setMaximumSize(new Dimension(950, 280));
        
        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.setOpaque(false);
        
        JPanel inputContainer = new JPanel(new GridBagLayout());
        inputContainer.setOpaque(false);
        inputContainer.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        int row = 0;
        
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        inputContainer.add(new JLabel("Waktu (HH.MM):"), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        timeEntry = new JTextField("00.00", 12);
        styleTextField(timeEntry);
        inputContainer.add(timeEntry, gbc);
        
        gbc.gridx = 2;
        inputContainer.add(new JLabel("WIB"), gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        inputContainer.add(new JLabel("File Audio:"), gbc);
        
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        audioPathEntry = new JTextField(35);
        styleTextField(audioPathEntry);
        inputContainer.add(audioPathEntry, gbc);
        
        gbc.gridx = 2;
        JButton browseBtn = createStyledButton("Browse", new Color(91, 155, 213));
        browseBtn.setPreferredSize(new Dimension(100, 33));
        browseBtn.addActionListener(e -> browseAudio());
        inputContainer.add(browseBtn, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        inputContainer.add(new JLabel("Deskripsi:"), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 2;
        descEntry = new JTextField(35);
        styleTextField(descEntry);
        inputContainer.add(descEntry, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        inputContainer.add(new JLabel("Hari:"), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        daysPanel.setOpaque(false);
        
        String[] days = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
        for (String day : days) {
            JCheckBox cb = new JCheckBox(day, true);
            cb.setOpaque(false);
            dayCheckboxes.put(day, cb);
            daysPanel.add(cb);
        }
        inputContainer.add(daysPanel, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 5, 5, 5);
        JButton addBtn = createStyledButton("Tambah Jadwal", new Color(102, 187, 106));
        addBtn.setPreferredSize(new Dimension(180, 38));
        addBtn.addActionListener(e -> {
            if (controller != null) {
                controller.addSchedule();
            }
        });
        inputContainer.add(addBtn, gbc);
        
        centerWrapper.add(inputContainer);
        inputGroup.add(centerWrapper, BorderLayout.CENTER);
        
        wrapper.add(Box.createHorizontalGlue());
        wrapper.add(inputGroup);
        wrapper.add(Box.createHorizontalGlue());
        
        return wrapper;
    }
    
    private JPanel createScheduleListPanel() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.X_AXIS));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        
        TransparentPanel listGroup = new TransparentPanel(0.10f);
        listGroup.setLayout(new BorderLayout());
        listGroup.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(229, 115, 115), 2),
            "Daftar Jadwal",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        listGroup.setPreferredSize(new Dimension(950, 310));
        listGroup.setMaximumSize(new Dimension(950, 310));
        
        String[] columns = {"Waktu", "Deskripsi", "Hari", "File Audio"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        scheduleTable = new JTable(tableModel);
        scheduleTable.setRowHeight(35);
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scheduleTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        scheduleTable.setShowGrid(true);
        scheduleTable.setGridColor(new Color(230, 230, 230));
        scheduleTable.setIntercellSpacing(new Dimension(1, 1));
        scheduleTable.setSelectionBackground(new Color(144, 202, 249, 80));
        scheduleTable.setSelectionForeground(Color.BLACK);
        scheduleTable.setBackground(Color.WHITE);
        scheduleTable.setForeground(Color.BLACK);
        
        JTableHeader header = scheduleTable.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(70, 130, 180));
                c.setForeground(Color.WHITE);
                c.setFont(new Font("Segoe UI", Font.BOLD, 14));
                ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setOpaque(true);
        
        JScrollPane scrollPane = new JScrollPane(scheduleTable);
        scrollPane.setPreferredSize(new Dimension(0, 230));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        listGroup.add(scrollPane, BorderLayout.CENTER);
        
        wrapper.add(Box.createHorizontalGlue());
        wrapper.add(listGroup);
        wrapper.add(Box.createHorizontalGlue());
        
        return wrapper;
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        controlPanel.setOpaque(false);
        controlPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        JButton deleteBtn = createStyledButton("Hapus Jadwal", new Color(229, 115, 115));
        deleteBtn.setPreferredSize(new Dimension(160, 40));
        deleteBtn.addActionListener(e -> {
            if (controller != null) {
                controller.deleteSchedule();
            }
        });
        
        JButton testBtn = createStyledButton("Test Putar", new Color(102, 187, 106));
        testBtn.setPreferredSize(new Dimension(160, 40));
        testBtn.addActionListener(e -> {
            if (controller != null) {
                controller.testPlay();
            }
        });
        
        JButton stopBtn = createStyledButton("Stop Audio", new Color(158, 158, 158));
        stopBtn.setPreferredSize(new Dimension(160, 40));
        stopBtn.addActionListener(e -> {
            if (controller != null) {
                controller.stopAudio();
            }
        });
        
        controlPanel.add(deleteBtn);
        controlPanel.add(testBtn);
        controlPanel.add(stopBtn);
        
        return controlPanel;
    }
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));
        statusBar.setBackground(Color.WHITE);
        
        statusLabel = new JLabel("Siap");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JLabel copyrightLabel = new JLabel("© 2026 Simbah_Ngoding");
        copyrightLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        copyrightLabel.setForeground(new Color(120, 120, 120));
        copyrightLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(copyrightLabel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(0, 0, 0, 0));
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });
        
        return btn;
    }
    
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }
    
    private void browseAudio() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                String name = f.getName().toLowerCase();
                return f.isDirectory() || name.endsWith(".mp3") || 
                       name.endsWith(".wav") || name.endsWith(".ogg");
            }
            
            @Override
            public String getDescription() {
                return "Audio Files (*.mp3, *.wav, *.ogg)";
            }
        });
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            audioPathEntry.setText(fileChooser.getSelectedFile().getAbsolutePath());
        }
    }
    
    public String getTimeInput() {
        return timeEntry.getText().trim();
    }
    
    public String getAudioPathInput() {
        return audioPathEntry.getText().trim();
    }
    
    public String getDescriptionInput() {
        return descEntry.getText().trim();
    }
    
    public ArrayList<String> getSelectedDays() {
        ArrayList<String> selectedDays = new ArrayList<>();
        for (Map.Entry<String, JCheckBox> entry : dayCheckboxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                selectedDays.add(entry.getKey());
            }
        }
        return selectedDays;
    }
    
    public int getSelectedTableRow() {
        return scheduleTable.getSelectedRow();
    }
    
    public void clearInputs() {
        audioPathEntry.setText("");
        descEntry.setText("");
        timeEntry.setText("00.00");
    }
    
    public void setStatusText(String text) {
        statusLabel.setText(text);
    }
    
    public void refreshScheduleTable(ArrayList<Schedule> schedules) {
        this.currentSortedSchedules = schedules;
        tableModel.setRowCount(0);
        
        for (Schedule schedule : schedules) {
            String daysStr;
            if (schedule.getDays().size() == 7) {
                daysStr = "Setiap Hari";
            } else {
                daysStr = String.join(", ", schedule.getDays());
            }
            String timeDisplay = schedule.getTime().replace(':', '.') + " WIB";
            tableModel.addRow(new Object[]{
                timeDisplay,
                schedule.getDescription(),
                daysStr,
                new File(schedule.getAudioPath()).getName()
            });
        }
    }
    
    public void showError(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    public void showWarning(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }
    
    public boolean showConfirmDialog(String message, String title) {
        return JOptionPane.showConfirmDialog(this, message, title, 
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    
    public Schedule getSelectedSchedule() {
        int row = getSelectedTableRow();
        if (row >= 0 && currentSortedSchedules != null && row < currentSortedSchedules.size()) {
            return currentSortedSchedules.get(row);
        }
        return null;
    }
}
