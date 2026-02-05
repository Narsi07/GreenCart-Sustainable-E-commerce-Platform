package com.greencart.model;

import java.time.LocalDateTime;

public class LocationLog {
    private Long id;
    private Long jobId;
    private Double latitude;
    private Double longitude;
    private LocalDateTime timestamp;

    // Constructors
    public LocationLog() {
        this.timestamp = LocalDateTime.now();
    }

    public LocationLog(Long jobId, Double latitude, Double longitude) {
        this.jobId = jobId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
