package com.inventory.system.model;

public class OutboundOrderItem {
    private String id;
    private String productId;
    private String batchId;
    private int quantity;
    private int lockedQuantity;
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getLockedQuantity() { return lockedQuantity; }
    public void setLockedQuantity(int lockedQuantity) { this.lockedQuantity = lockedQuantity; }
}
