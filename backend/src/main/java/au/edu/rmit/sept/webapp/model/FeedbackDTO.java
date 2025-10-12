package au.edu.rmit.sept.webapp.model;

import jakarta.validation.constraints.NotNull;

public class FeedbackDTO {
    private int feedbackID;

    @NotNull
    private int feedbackEvent;
    @NotNull
    private short feedbackRating;
    @NotNull
    private String feedbackComment;
    @NotNull
    private int feedbackUser;

    public int getFeedbackEvent() {
        return feedbackEvent;
    }
    public void setFeedbackEvent(int feedbackEvent) {
        this.feedbackEvent = feedbackEvent;
    }
    public short getFeedbackRating() {
        return feedbackRating;
    }
    public void setFeedbackRating(short feedbackRating) {
        this.feedbackRating = feedbackRating;
    }
    public String getFeedbackComment() {
        return feedbackComment;
    }
    public void setFeedbackComment(String feedbackComment) {
        this.feedbackComment = feedbackComment;
    }
    public int getFeedbackUser() {
        return feedbackUser;
    }
    public void setFeedbackUser(int feedbackUser) {
        this.feedbackUser = feedbackUser;
    }

    public FeedbackDTO() {
        
    }

    public FeedbackDTO(int feedbackEvent, short feedbackRating, String feedbackComment, int feedbackUser) {
        this.feedbackEvent = feedbackEvent;
        this.feedbackRating = feedbackRating;
        this.feedbackComment = feedbackComment;
        this.feedbackUser = feedbackUser;
    }

    public FeedbackDTO(int feedbackID, int feedbackEvent, short feedbackRating, String feedbackComment, int feedbackUser) {
        this.feedbackID = feedbackID;
        this.feedbackEvent = feedbackEvent;
        this.feedbackRating = feedbackRating;
        this.feedbackComment = feedbackComment;
        this.feedbackUser = feedbackUser;
    }
    
}
