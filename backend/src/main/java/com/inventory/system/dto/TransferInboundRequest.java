package com.inventory.system.dto;

import java.util.Map;

public class TransferInboundRequest {
    private String transferId;
    private Map<String, Integer> receivedQuantities;
    
    public String getTransferId() { return transferId; }
    public void setTransferId(String transferId) { this.transferId = transferId; }
    public Map<String, Integer> getReceivedQuantities() { return receivedQuantities; }
    public void setReceivedQuantities(Map<String, Integer> receivedQuantities) { this.receivedQuantities = receivedQuantities; }
}
