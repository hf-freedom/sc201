package com.inventory.system.model;

import com.inventory.system.enums.StockStatus;
import java.time.LocalDateTime;

public class Inventory {
    private String id;
    private String warehouseId;
    private String productId;
    private String batchId;
    private int quantity;
    private int lockedQuantity;
    private StockStatus stockStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getWarehouseId() { return warehouseId; }
    public void setWarehouseId(String warehouseId) { this.warehouseId = warehouseId; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getLockedQuantity() { return lockedQuantity; }
    public void setLockedQuantity(int lockedQuantity) { this.lockedQuantity = lockedQuantity; }
    public StockStatus getStockStatus() { return stockStatus; }
    public void setStockStatus(StockStatus stockStatus) { this.stockStatus = stockStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
