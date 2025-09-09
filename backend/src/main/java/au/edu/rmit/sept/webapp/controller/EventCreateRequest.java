package au.edu.rmit.sept.webapp.controller;

import java.util.List;

public class EventCreateRequest {
    private String name;
    private String date;
    private String time;
    private String desc;
    private List<String> attendees;
    private int organiserID;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }

    public List<String> getAttendees() { return attendees; }
    public void setAttendees(List<String> attendees) { this.attendees = attendees; }

    public int getOrganiserID() { return organiserID; }
    public void setOrganiserID(int organiserID) { this.organiserID = organiserID; }

}
