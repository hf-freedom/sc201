package com.inventory.system.repository;

import com.inventory.system.model.*;
import com.inventory.system.enums.*;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryRepository {
    private final Map<String, Warehouse> warehouses = new ConcurrentHashMap<>();
    private final Map<String, Product> products = new ConcurrentHashMap<>();
    private final Map<String, Batch> batches = new ConcurrentHashMap<>();
    private final Map<String, Inventory> inventories = new ConcurrentHashMap<>();
    private final Map<String, InboundOrder> inboundOrders = new ConcurrentHashMap<>();
    private final Map<String, OutboundOrder> outboundOrders = new ConcurrentHashMap<>();
    private final Map<String, TransferOrder> transferOrders = new ConcurrentHashMap<>();
    private final Map<String, ReplenishmentAlert> replenishmentAlerts = new ConcurrentHashMap<>();
    private final Map<String, ExceptionTask> exceptionTasks = new ConcurrentHashMap<>();
    
    public InMemoryRepository() {
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        LocalDateTime now = LocalDateTime.now();
        
        Warehouse w1 = new Warehouse();
        w1.setId("WH001");
        w1.setName("中心仓库");
        w1.setLocation("北京");
        w1.setFrozen(false);
        w1.setCreatedAt(now);
        w1.setUpdatedAt(now);
        
        Warehouse w2 = new Warehouse();
        w2.setId("WH002");
        w2.setName("华东仓库");
        w2.setLocation("上海");
        w2.setFrozen(false);
        w2.setCreatedAt(now);
        w2.setUpdatedAt(now);
        
        warehouses.put(w1.getId(), w1);
        warehouses.put(w2.getId(), w2);
        
        Warehouse w3 = new Warehouse();
        w3.setId("WH003");
        w3.setName("广州仓库");
        w3.setLocation("广州");
        w3.setFrozen(true);
        w3.setFrozenUntil(now.plusHours(24));
        w3.setCreatedAt(now);
        w3.setUpdatedAt(now);
        warehouses.put(w3.getId(), w3);
        
        Product p1 = new Product();
        p1.setId("P001");
        p1.setName("苹果");
        p1.setCode("APL001");
        p1.setCategory("水果");
        p1.setUnit("箱");
        p1.setSafetyStock(100);
        p1.setCreatedAt(now);
        p1.setUpdatedAt(now);
        
        Product p2 = new Product();
        p2.setId("P002");
        p2.setName("橙子");
        p2.setCode("ORG001");
        p2.setCategory("水果");
        p2.setUnit("箱");
        p2.setSafetyStock(80);
        p2.setCreatedAt(now);
        p2.setUpdatedAt(now);
        
        Product p3 = new Product();
        p3.setId("P003");
        p3.setName("香蕉");
        p3.setCode("BAN001");
        p3.setCategory("水果");
        p3.setUnit("箱");
        p3.setSafetyStock(60);
        p3.setCreatedAt(now);
        p3.setUpdatedAt(now);
        
        products.put(p1.getId(), p1);
        products.put(p2.getId(), p2);
        products.put(p3.getId(), p3);
        
        Batch b1 = new Batch();
        b1.setId("B001");
        b1.setBatchNo("B202401001");
        b1.setProductId("P001");
        b1.setProductionDate(now.minusDays(30));
        b1.setExpiryDate(now.plusDays(180));
        b1.setSupplier("供应商A");
        b1.setCreatedAt(now);
        
        Batch b2 = new Batch();
        b2.setId("B002");
        b2.setBatchNo("B202401002");
        b2.setProductId("P002");
        b2.setProductionDate(now.minusDays(20));
        b2.setExpiryDate(now.plusDays(150));
        b2.setSupplier("供应商B");
        b2.setCreatedAt(now);
        
        batches.put(b1.getId(), b1);
        batches.put(b2.getId(), b2);
        
        Inventory i1 = new Inventory();
        i1.setId(UUID.randomUUID().toString());
        i1.setWarehouseId("WH001");
        i1.setProductId("P001");
        i1.setBatchId("B001");
        i1.setQuantity(200);
        i1.setLockedQuantity(0);
        i1.setStockStatus(StockStatus.NORMAL);
        i1.setCreatedAt(now);
        i1.setUpdatedAt(now);
        
        Inventory i2 = new Inventory();
        i2.setId(UUID.randomUUID().toString());
        i2.setWarehouseId("WH001");
        i2.setProductId("P002");
        i2.setBatchId("B002");
        i2.setQuantity(150);
        i2.setLockedQuantity(0);
        i2.setStockStatus(StockStatus.NORMAL);
        i2.setCreatedAt(now);
        i2.setUpdatedAt(now);
        
        Inventory i3 = new Inventory();
        i3.setId(UUID.randomUUID().toString());
        i3.setWarehouseId("WH002");
        i3.setProductId("P001");
        i3.setBatchId("B001");
        i3.setQuantity(50);
        i3.setLockedQuantity(0);
        i3.setStockStatus(StockStatus.NORMAL);
        i3.setCreatedAt(now);
        i3.setUpdatedAt(now);
        
        inventories.put(i1.getId(), i1);
        inventories.put(i2.getId(), i2);
        inventories.put(i3.getId(), i3);
    }
    
    public Collection<Warehouse> getWarehouses() { return warehouses.values(); }
    public Warehouse getWarehouse(String id) { return warehouses.get(id); }
    public void saveWarehouse(Warehouse w) { warehouses.put(w.getId(), w); }
    
    public Collection<Product> getProducts() { return products.values(); }
    public Product getProduct(String id) { return products.get(id); }
    public void saveProduct(Product p) { products.put(p.getId(), p); }
    
    public Collection<Batch> getBatches() { return batches.values(); }
    public Batch getBatch(String id) { return batches.get(id); }
    public void saveBatch(Batch b) { batches.put(b.getId(), b); }
    
    public Collection<Inventory> getInventories() { return inventories.values(); }
    public Inventory getInventory(String id) { return inventories.get(id); }
    public void saveInventory(Inventory i) { inventories.put(i.getId(), i); }
    public void removeInventory(String id) { inventories.remove(id); }
    
    public Collection<InboundOrder> getInboundOrders() { return inboundOrders.values(); }
    public InboundOrder getInboundOrder(String id) { return inboundOrders.get(id); }
    public void saveInboundOrder(InboundOrder o) { inboundOrders.put(o.getId(), o); }
    
    public Collection<OutboundOrder> getOutboundOrders() { return outboundOrders.values(); }
    public OutboundOrder getOutboundOrder(String id) { return outboundOrders.get(id); }
    public void saveOutboundOrder(OutboundOrder o) { outboundOrders.put(o.getId(), o); }
    
    public Collection<TransferOrder> getTransferOrders() { return transferOrders.values(); }
    public TransferOrder getTransferOrder(String id) { return transferOrders.get(id); }
    public void saveTransferOrder(TransferOrder o) { transferOrders.put(o.getId(), o); }
    
    public Collection<ReplenishmentAlert> getReplenishmentAlerts() { return replenishmentAlerts.values(); }
    public ReplenishmentAlert getReplenishmentAlert(String id) { return replenishmentAlerts.get(id); }
    public void saveReplenishmentAlert(ReplenishmentAlert a) { replenishmentAlerts.put(a.getId(), a); }
    
    public Collection<ExceptionTask> getExceptionTasks() { return exceptionTasks.values(); }
    public ExceptionTask getExceptionTask(String id) { return exceptionTasks.get(id); }
    public void saveExceptionTask(ExceptionTask t) { exceptionTasks.put(t.getId(), t); }
}
