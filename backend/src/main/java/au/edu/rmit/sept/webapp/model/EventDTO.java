package au.edu.rmit.sept.webapp.model;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class EventDTO {
    @NotBlank
    private String name;

    @NotBlank
    private String startDate;

    @NotBlank
    private String startTime;

    @NotBlank
    private String endDate;

    @NotBlank
    private String endTime;

    @NotBlank
    private String desc;

    @NotBlank
    private int organiserID;

    @NotBlank
    private String category;

    @NotNull
    private List<String> keywords;


    @NotBlank
    private String location;


    @Min(1)
    @NotNull
    private int capacity;

    private int id;

    public EventDTO( int id, @NotBlank String name, @NotBlank String startDate, @NotBlank String startTime,
            @NotBlank String endDate, @NotBlank String endTime, @NotBlank String desc, @NotBlank int organiserID,
            @NotBlank String category, @NotNull List<String> keywords, @NotBlank String location,
            @Min(1) @NotNull int capacity) {
        this.name = name;
        this.startDate = startDate;
        this.startTime = startTime;
        this.endDate = endDate;
        this.endTime = endTime;
        this.desc = desc;
        this.organiserID = organiserID;
        this.category = category;
        this.keywords = keywords;
        this.location = location;
        this.capacity = capacity;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCapacity() {
        return this.capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStartDate() {
        return this.startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getStartTime() {
        return this.startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndDate() {
        return this.endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getEndTime() {
        return this.endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getDesc() {
        return this.desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public int getOrganiserID() {
        return this.organiserID;
    }

    public void setOrganiserID(int organiserID) {
        this.organiserID = organiserID;
    }

    public String getCategory() {
        return this.category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<String> getKeywords() {
        return this.keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation() {
        return this.location;
    }

}
