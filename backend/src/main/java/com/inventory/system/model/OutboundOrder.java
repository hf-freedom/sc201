package com.inventory.system.model;

import com.inventory.system.enums.OutboundOrderStatus;
import java.time.LocalDateTime;
import java.util.List;

public class OutboundOrder {
    private String id;
    private String orderNo;
    private String warehouseId;
    private String customer;
    private OutboundOrderStatus status;
    private String remark;
    private List<OutboundOrderItem> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getWarehouseId() { return warehouseId; }
    public void setWarehouseId(String warehouseId) { this.warehouseId = warehouseId; }
    public String getCustomer() { return customer; }
    public void setCustomer(String customer) { this.customer = customer; }
    public OutboundOrderStatus getStatus() { return status; }
    public void setStatus(OutboundOrderStatus status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public List<OutboundOrderItem> getItems() { return items; }
    public void setItems(List<OutboundOrderItem> items) { this.items = items; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
