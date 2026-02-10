package audioscheduler.model;

import java.util.ArrayList;

public class Schedule {
    private String time;
    private String audioPath;
    private String description;
    private ArrayList<String> days;
    
    public Schedule(String time, String audioPath, String description, ArrayList<String> days) {
        this.time = time;
        this.audioPath = audioPath;
        this.description = description;
        this.days = days;
    }
    
    public String getTime() {
        return time;
    }
    
    public String getAudioPath() {
        return audioPath;
    }
    
    public String getDescription() {
        return description;
    }
    
    public ArrayList<String> getDays() {
        return days;
    }
    
    public void setTime(String time) {
        this.time = time;
    }
    
    public void setAudioPath(String audioPath) {
        this.audioPath = audioPath;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setDays(ArrayList<String> days) {
        this.days = days;
    }
}
