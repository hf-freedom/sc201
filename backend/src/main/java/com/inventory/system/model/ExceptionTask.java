package com.inventory.system.model;

import java.time.LocalDateTime;

public class ExceptionTask {
    private String id;
    private String transferOrderId;
    private String taskType;
    private String reason;
    private String productId;
    private String batchId;
    private int quantity;
    private String sourceWarehouseId;
    private String targetWarehouseId;
    private boolean resolved;
    private String resolution;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTransferOrderId() { return transferOrderId; }
    public void setTransferOrderId(String transferOrderId) { this.transferOrderId = transferOrderId; }
    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getSourceWarehouseId() { return sourceWarehouseId; }
    public void setSourceWarehouseId(String sourceWarehouseId) { this.sourceWarehouseId = sourceWarehouseId; }
    public String getTargetWarehouseId() { return targetWarehouseId; }
    public void setTargetWarehouseId(String targetWarehouseId) { this.targetWarehouseId = targetWarehouseId; }
    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
}
