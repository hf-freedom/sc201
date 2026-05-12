package com.inventory.system.dto;

public class RejectRequest {
    private String transferId;
    private String reason;
    
    public String getTransferId() { return transferId; }
    public void setTransferId(String transferId) { this.transferId = transferId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
