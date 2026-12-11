package com.lifesync.model;

import java.time.LocalDateTime;

public class Assignment {

    public enum SubmissionStatus {
        NOT_SUBMITTED,
        SUBMITTED,
        GRADED
    }

    private int id;
    private Integer taskId;
    private String subject;
    private String courseCode;
    private SubmissionStatus submissionStatus;
    private LocalDateTime submissionDate;
    private Double totalMarks;
    private Double obtainedMarks;
    private String instructions;

    public Assignment(Integer taskId, String subject, String courseCode,
                       LocalDateTime submissionDate, Double totalMarks,
                       Double obtainedMarks, String instructions) {

        this.taskId = taskId;
        this.subject = subject;
        this.courseCode = courseCode;
        this.submissionStatus = SubmissionStatus.NOT_SUBMITTED;
        this.submissionDate = submissionDate;
        this.totalMarks = totalMarks;
        this.obtainedMarks = obtainedMarks;
        this.instructions = instructions;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public SubmissionStatus getSubmissionStatus() {
        return submissionStatus;
    }

    public void setSubmissionStatus(SubmissionStatus submissionStatus) {
        this.submissionStatus = submissionStatus;
    }

    public LocalDateTime getSubmissionDate() {
        return submissionDate;
    }

    public void setSubmissionDate(LocalDateTime submissionDate) {
        this.submissionDate = submissionDate;
    }

    public Double getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(Double totalMarks) {
        this.totalMarks = totalMarks;
    }

    public Double getObtainedMarks() {
        return obtainedMarks;
    }

    public void setObtainedMarks(Double obtainedMarks) {
        this.obtainedMarks = obtainedMarks;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
}
