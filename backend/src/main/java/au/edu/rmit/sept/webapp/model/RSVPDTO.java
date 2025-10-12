package au.edu.rmit.sept.webapp.model;

public class RSVPDTO {
    private int userID;
    private int eventID;
    private int RSVPID;

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public void setEventID(int eventID) {
        this.eventID = eventID;
    }

    public void setRSVPID(int rSVPID) {
        RSVPID = rSVPID;
    }

    public int getRSVPID() {
        return RSVPID;
    }

    public int getUserID() {
        return userID;
    }

    public int getEventID() {
        return eventID;
    }
}
