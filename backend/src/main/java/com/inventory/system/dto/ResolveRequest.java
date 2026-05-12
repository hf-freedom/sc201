package com.inventory.system.dto;

public class ResolveRequest {
    private String taskId;
    private String resolution;
    
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
}
