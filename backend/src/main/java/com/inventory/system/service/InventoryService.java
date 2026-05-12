package com.inventory.system.service;

import com.inventory.system.enums.*;
import com.inventory.system.model.*;
import com.inventory.system.repository.InMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InventoryService {
    
    @Autowired
    private InMemoryRepository repository;
    
    public List<Warehouse> getAllWarehouses() {
        return new ArrayList<>(repository.getWarehouses());
    }
    
    public Warehouse getWarehouseById(String id) {
        return repository.getWarehouse(id);
    }
    
    public Warehouse createWarehouse(Warehouse warehouse) {
        warehouse.setId("WH" + System.currentTimeMillis());
        warehouse.setCreatedAt(LocalDateTime.now());
        warehouse.setUpdatedAt(LocalDateTime.now());
        warehouse.setFrozen(false);
        repository.saveWarehouse(warehouse);
        return warehouse;
    }
    
    public void freezeWarehouse(String warehouseId, LocalDateTime until) {
        Warehouse w = repository.getWarehouse(warehouseId);
        if (w != null) {
            w.setFrozen(true);
            w.setFrozenUntil(until);
            w.setUpdatedAt(LocalDateTime.now());
            repository.saveWarehouse(w);
        }
    }
    
    public void unfreezeWarehouse(String warehouseId) {
        Warehouse w = repository.getWarehouse(warehouseId);
        if (w != null) {
            w.setFrozen(false);
            w.setFrozenUntil(null);
            w.setUpdatedAt(LocalDateTime.now());
            repository.saveWarehouse(w);
        }
    }
    
    public List<Product> getAllProducts() {
        return new ArrayList<>(repository.getProducts());
    }
    
    public Product getProductById(String id) {
        return repository.getProduct(id);
    }
    
    public Product createProduct(Product product) {
        product.setId("P" + System.currentTimeMillis());
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        repository.saveProduct(product);
        return product;
    }
    
    public List<Batch> getAllBatches() {
        return new ArrayList<>(repository.getBatches());
    }
    
    public Batch createBatch(Batch batch) {
        batch.setId("B" + System.currentTimeMillis());
        batch.setCreatedAt(LocalDateTime.now());
        repository.saveBatch(batch);
        return batch;
    }
    
    public List<Inventory> getAllInventories() {
        return new ArrayList<>(repository.getInventories());
    }
    
    public Map<String, Object> getInventorySummary(String warehouseId, String productId) {
        List<Inventory> inventories = repository.getInventories().stream()
                .filter(i -> (warehouseId == null || warehouseId.equals(i.getWarehouseId())))
                .filter(i -> (productId == null || productId.equals(i.getProductId())))
                .collect(Collectors.toList());
        
        int totalQty = inventories.stream().mapToInt(Inventory::getQuantity).sum();
        int lockedQty = inventories.stream().mapToInt(Inventory::getLockedQuantity).sum();
        int availableQty = totalQty - lockedQty;
        
        int inTransitQty = repository.getTransferOrders().stream()
                .filter(t -> TransferOrderStatus.IN_TRANSIT.equals(t.getStatus()))
                .filter(t -> productId == null || t.getItems().stream().anyMatch(i -> productId.equals(i.getProductId())))
                .mapToInt(t -> t.getItems().stream()
                        .filter(i -> productId == null || productId.equals(i.getProductId()))
                        .mapToInt(TransferOrderItem::getQuantity)
                        .sum())
                .sum();
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalStock", totalQty);
        summary.put("lockedStock", lockedQty);
        summary.put("availableStock", availableQty);
        summary.put("inTransitStock", inTransitQty);
        summary.put("totalSupply", availableQty + inTransitQty);
        summary.put("details", inventories);
        return summary;
    }
    
    private void checkWarehouseNotFrozen(String warehouseId) {
        Warehouse w = repository.getWarehouse(warehouseId);
        if (w != null && w.isFrozen()) {
            throw new RuntimeException("仓库已冻结，无法进行库存操作");
        }
    }
    
    private Inventory findOrCreateInventory(String warehouseId, String productId, String batchId, StockStatus status) {
        return repository.getInventories().stream()
                .filter(i -> warehouseId.equals(i.getWarehouseId()))
                .filter(i -> productId.equals(i.getProductId()))
                .filter(i -> batchId.equals(i.getBatchId()))
                .filter(i -> status.equals(i.getStockStatus()))
                .findFirst()
                .orElseGet(() -> {
                    Inventory inv = new Inventory();
                    inv.setId(UUID.randomUUID().toString());
                    inv.setWarehouseId(warehouseId);
                    inv.setProductId(productId);
                    inv.setBatchId(batchId);
                    inv.setQuantity(0);
                    inv.setLockedQuantity(0);
                    inv.setStockStatus(status);
                    inv.setCreatedAt(LocalDateTime.now());
                    inv.setUpdatedAt(LocalDateTime.now());
                    repository.saveInventory(inv);
                    return inv;
                });
    }
    
    @Transactional
    public InboundOrder createInboundOrder(InboundOrder order) {
        checkWarehouseNotFrozen(order.getWarehouseId());
        
        order.setId("IN" + System.currentTimeMillis());
        order.setOrderNo("IN-" + System.currentTimeMillis());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        if (order.getItems() != null) {
            for (InboundOrderItem item : order.getItems()) {
                item.setId(UUID.randomUUID().toString());
                
                Inventory inv = findOrCreateInventory(order.getWarehouseId(), 
                        item.getProductId(), item.getBatchId(), StockStatus.NORMAL);
                inv.setQuantity(inv.getQuantity() + item.getQuantity());
                inv.setUpdatedAt(LocalDateTime.now());
                repository.saveInventory(inv);
            }
        }
        
        repository.saveInboundOrder(order);
        return order;
    }
    
    public List<InboundOrder> getAllInboundOrders() {
        return new ArrayList<>(repository.getInboundOrders());
    }
    
    @Transactional
    public OutboundOrder createOutboundOrder(OutboundOrder order) {
        checkWarehouseNotFrozen(order.getWarehouseId());
        
        order.setId("OUT" + System.currentTimeMillis());
        order.setOrderNo("OUT-" + System.currentTimeMillis());
        order.setStatus(OutboundOrderStatus.CREATED);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        if (order.getItems() != null) {
            for (OutboundOrderItem item : order.getItems()) {
                item.setId(UUID.randomUUID().toString());
                item.setLockedQuantity(0);
            }
        }
        
        repository.saveOutboundOrder(order);
        return order;
    }
    
    @Transactional
    public OutboundOrder lockOutboundOrder(String orderId) {
        OutboundOrder order = repository.getOutboundOrder(orderId);
        if (order == null || !OutboundOrderStatus.CREATED.equals(order.getStatus())) {
            throw new RuntimeException("出库单状态不正确，无法锁定");
        }
        
        checkWarehouseNotFrozen(order.getWarehouseId());
        
        for (OutboundOrderItem item : order.getItems()) {
            Map<String, Object> summary = getInventorySummary(order.getWarehouseId(), item.getProductId());
            int available = (Integer) summary.get("availableStock");
            int inTransit = (Integer) summary.get("inTransitStock");
            int totalSupply = available + inTransit;
            
            if (available < item.getQuantity()) {
                throw new RuntimeException("商品 " + item.getProductId() + 
                        " 可用库存不足，可用: " + available + 
                        ", 需求: " + item.getQuantity() +
                        ", 在途: " + inTransit +
                        ", 总供给: " + totalSupply);
            }
            
            List<Inventory> inventories = repository.getInventories().stream()
                    .filter(i -> order.getWarehouseId().equals(i.getWarehouseId()))
                    .filter(i -> item.getProductId().equals(i.getProductId()))
                    .filter(i -> StockStatus.NORMAL.equals(i.getStockStatus()))
                    .collect(Collectors.toList());
            
            int remaining = item.getQuantity();
            for (Inventory inv : inventories) {
                if (remaining <= 0) break;
                int canLock = inv.getQuantity() - inv.getLockedQuantity();
                int toLock = Math.min(canLock, remaining);
                if (toLock > 0) {
                    inv.setLockedQuantity(inv.getLockedQuantity() + toLock);
                    inv.setUpdatedAt(LocalDateTime.now());
                    repository.saveInventory(inv);
                    remaining -= toLock;
                }
            }
            
            item.setLockedQuantity(item.getQuantity());
        }
        
        order.setStatus(OutboundOrderStatus.LOCKED);
        order.setUpdatedAt(LocalDateTime.now());
        repository.saveOutboundOrder(order);
        return order;
    }
    
    @Transactional
    public OutboundOrder approveOutboundOrder(String orderId) {
        OutboundOrder order = repository.getOutboundOrder(orderId);
        if (order == null || !OutboundOrderStatus.LOCKED.equals(order.getStatus())) {
            throw new RuntimeException("出库单状态不正确，无法审核");
        }
        
        checkWarehouseNotFrozen(order.getWarehouseId());
        
        for (OutboundOrderItem item : order.getItems()) {
            List<Inventory> inventories = repository.getInventories().stream()
                    .filter(i -> order.getWarehouseId().equals(i.getWarehouseId()))
                    .filter(i -> item.getProductId().equals(i.getProductId()))
                    .filter(i -> StockStatus.NORMAL.equals(i.getStockStatus()))
                    .collect(Collectors.toList());
            
            int remaining = item.getQuantity();
            for (Inventory inv : inventories) {
                if (remaining <= 0) break;
                int deduct = Math.min(inv.getLockedQuantity(), remaining);
                if (deduct > 0) {
                    inv.setQuantity(inv.getQuantity() - deduct);
                    inv.setLockedQuantity(inv.getLockedQuantity() - deduct);
                    inv.setUpdatedAt(LocalDateTime.now());
                    repository.saveInventory(inv);
                    remaining -= deduct;
                }
            }
        }
        
        order.setStatus(OutboundOrderStatus.APPROVED);
        order.setUpdatedAt(LocalDateTime.now());
        repository.saveOutboundOrder(order);
        return order;
    }
    
    public List<OutboundOrder> getAllOutboundOrders() {
        return new ArrayList<>(repository.getOutboundOrders());
    }
    
    @Transactional
    public TransferOrder createTransferOrder(TransferOrder order) {
        checkWarehouseNotFrozen(order.getSourceWarehouseId());
        
        order.setId("TR" + System.currentTimeMillis());
        order.setOrderNo("TR-" + System.currentTimeMillis());
        order.setStatus(TransferOrderStatus.REQUESTED);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        if (order.getItems() != null) {
            for (TransferOrderItem item : order.getItems()) {
                item.setId(UUID.randomUUID().toString());
                item.setReceivedQuantity(0);
            }
        }
        
        repository.saveTransferOrder(order);
        return order;
    }
    
    @Transactional
    public TransferOrder processTransferOutbound(String transferId) {
        TransferOrder order = repository.getTransferOrder(transferId);
        if (order == null || !TransferOrderStatus.REQUESTED.equals(order.getStatus())) {
            throw new RuntimeException("调拨单状态不正确，无法出库");
        }
        
        checkWarehouseNotFrozen(order.getSourceWarehouseId());
        
        for (TransferOrderItem item : order.getItems()) {
            Map<String, Object> summary = getInventorySummary(order.getSourceWarehouseId(), item.getProductId());
            int available = (Integer) summary.get("availableStock");
            if (available < item.getQuantity()) {
                throw new RuntimeException("商品 " + item.getProductId() + " 可用库存不足");
            }
            
            List<Inventory> inventories = repository.getInventories().stream()
                    .filter(i -> order.getSourceWarehouseId().equals(i.getWarehouseId()))
                    .filter(i -> item.getProductId().equals(i.getProductId()))
                    .filter(i -> StockStatus.NORMAL.equals(i.getStockStatus()))
                    .collect(Collectors.toList());
            
            int remaining = item.getQuantity();
            for (Inventory inv : inventories) {
                if (remaining <= 0) break;
                int deduct = Math.min(inv.getQuantity() - inv.getLockedQuantity(), remaining);
                if (deduct > 0) {
                    inv.setQuantity(inv.getQuantity() - deduct);
                    inv.setUpdatedAt(LocalDateTime.now());
                    repository.saveInventory(inv);
                    remaining -= deduct;
                }
            }
        }
        
        order.setStatus(TransferOrderStatus.OUTBOUND);
        order.setUpdatedAt(LocalDateTime.now());
        repository.saveTransferOrder(order);
        return order;
    }
    
    @Transactional
    public TransferOrder markInTransit(String transferId) {
        TransferOrder order = repository.getTransferOrder(transferId);
        if (order == null || !TransferOrderStatus.OUTBOUND.equals(order.getStatus())) {
            throw new RuntimeException("调拨单状态不正确，无法标记运输中");
        }
        
        order.setStatus(TransferOrderStatus.IN_TRANSIT);
        order.setUpdatedAt(LocalDateTime.now());
        repository.saveTransferOrder(order);
        return order;
    }
    
    @Transactional
    public TransferOrder confirmInbound(String transferId, Map<String, Integer> receivedQuantities) {
        TransferOrder order = repository.getTransferOrder(transferId);
        if (order == null || !TransferOrderStatus.IN_TRANSIT.equals(order.getStatus())) {
            throw new RuntimeException("调拨单状态不正确，无法确认入库");
        }
        
        checkWarehouseNotFrozen(order.getTargetWarehouseId());
        
        for (TransferOrderItem item : order.getItems()) {
            int received = receivedQuantities.getOrDefault(item.getId(), item.getQuantity());
            item.setReceivedQuantity(received);
            
            Inventory inv = findOrCreateInventory(order.getTargetWarehouseId(), 
                    item.getProductId(), item.getBatchId(), StockStatus.NORMAL);
            inv.setQuantity(inv.getQuantity() + received);
            inv.setUpdatedAt(LocalDateTime.now());
            repository.saveInventory(inv);
            
            if (received < item.getQuantity()) {
                ExceptionTask task = new ExceptionTask();
                task.setId(UUID.randomUUID().toString());
                task.setTransferOrderId(transferId);
                task.setTaskType("SHORTAGE");
                task.setReason("收货数量不足，应收: " + item.getQuantity() + ", 实收: " + received);
                task.setProductId(item.getProductId());
                task.setBatchId(item.getBatchId());
                task.setQuantity(item.getQuantity() - received);
                task.setSourceWarehouseId(order.getSourceWarehouseId());
                task.setTargetWarehouseId(order.getTargetWarehouseId());
                task.setResolved(false);
                task.setCreatedAt(LocalDateTime.now());
                repository.saveExceptionTask(task);
            }
        }
        
        order.setStatus(TransferOrderStatus.INBOUND_CONFIRMED);
        order.setUpdatedAt(LocalDateTime.now());
        repository.saveTransferOrder(order);
        return order;
    }
    
    @Transactional
    public TransferOrder rejectTransfer(String transferId, String reason) {
        TransferOrder order = repository.getTransferOrder(transferId);
        if (order == null || !TransferOrderStatus.IN_TRANSIT.equals(order.getStatus())) {
            throw new RuntimeException("调拨单状态不正确，无法拒收");
        }
        
        order.setStatus(TransferOrderStatus.REJECTED);
        order.setRejectReason(reason);
        order.setUpdatedAt(LocalDateTime.now());
        
        for (TransferOrderItem item : order.getItems()) {
            ExceptionTask task = new ExceptionTask();
            task.setId(UUID.randomUUID().toString());
            task.setTransferOrderId(transferId);
            task.setTaskType("RETURN");
            task.setReason(reason);
            task.setProductId(item.getProductId());
            task.setBatchId(item.getBatchId());
            task.setQuantity(item.getQuantity());
            task.setSourceWarehouseId(order.getTargetWarehouseId());
            task.setTargetWarehouseId(order.getSourceWarehouseId());
            task.setResolved(false);
            task.setCreatedAt(LocalDateTime.now());
            repository.saveExceptionTask(task);
            
            Inventory inv = findOrCreateInventory(order.getSourceWarehouseId(), 
                    item.getProductId(), item.getBatchId(), StockStatus.NORMAL);
            inv.setQuantity(inv.getQuantity() + item.getQuantity());
            inv.setUpdatedAt(LocalDateTime.now());
            repository.saveInventory(inv);
        }
        
        repository.saveTransferOrder(order);
        return order;
    }
    
    @Transactional
    public TransferOrder completeTransfer(String transferId) {
        TransferOrder order = repository.getTransferOrder(transferId);
        if (order == null || !TransferOrderStatus.INBOUND_CONFIRMED.equals(order.getStatus())) {
            throw new RuntimeException("调拨单状态不正确，无法完成");
        }
        
        order.setStatus(TransferOrderStatus.COMPLETED);
        order.setUpdatedAt(LocalDateTime.now());
        repository.saveTransferOrder(order);
        return order;
    }
    
    public List<TransferOrder> getAllTransferOrders() {
        return new ArrayList<>(repository.getTransferOrders());
    }
    
    public List<ReplenishmentAlert> checkAndGenerateReplenishmentAlerts() {
        List<ReplenishmentAlert> alerts = new ArrayList<>();
        
        for (Product product : repository.getProducts()) {
            for (Warehouse warehouse : repository.getWarehouses()) {
                Map<String, Object> summary = getInventorySummary(warehouse.getId(), product.getId());
                int available = (Integer) summary.get("availableStock");
                int inTransit = (Integer) summary.get("inTransitStock");
                int totalSupply = available + inTransit;
                
                if (totalSupply < product.getSafetyStock()) {
                    boolean exists = repository.getReplenishmentAlerts().stream()
                            .anyMatch(a -> product.getId().equals(a.getProductId()) 
                                    && warehouse.getId().equals(a.getWarehouseId())
                                    && !a.isResolved());
                    
                    if (!exists) {
                        ReplenishmentAlert alert = new ReplenishmentAlert();
                        alert.setId(UUID.randomUUID().toString());
                        alert.setProductId(product.getId());
                        alert.setWarehouseId(warehouse.getId());
                        alert.setCurrentStock(available);
                        alert.setSafetyStock(product.getSafetyStock());
                        alert.setInTransitQuantity(inTransit);
                        alert.setMessage("商品 " + product.getName() + " 库存低于安全库存。当前可用: " + 
                                available + ", 在途: " + inTransit + ", 安全库存: " + product.getSafetyStock());
                        alert.setResolved(false);
                        alert.setCreatedAt(LocalDateTime.now());
                        repository.saveReplenishmentAlert(alert);
                        alerts.add(alert);
                    }
                }
            }
        }
        
        return alerts;
    }
    
    public List<ReplenishmentAlert> getAllReplenishmentAlerts() {
        return new ArrayList<>(repository.getReplenishmentAlerts());
    }
    
    public List<ExceptionTask> getAllExceptionTasks() {
        return new ArrayList<>(repository.getExceptionTasks());
    }
    
    @Transactional
    public ExceptionTask resolveExceptionTask(String taskId, String resolution) {
        ExceptionTask task = repository.getExceptionTask(taskId);
        if (task == null || task.isResolved()) {
            throw new RuntimeException("异常任务状态不正确");
        }
        
        task.setResolved(true);
        task.setResolution(resolution);
        task.setResolvedAt(LocalDateTime.now());
        repository.saveExceptionTask(task);
        
        if ("RETURN".equals(task.getTaskType())) {
            TransferOrder transfer = repository.getTransferOrder(task.getTransferOrderId());
            if (transfer != null) {
                transfer.setStatus(TransferOrderStatus.RETURNED);
                transfer.setUpdatedAt(LocalDateTime.now());
                repository.saveTransferOrder(transfer);
            }
        }
        
        return task;
    }
    
    @Transactional
    public void checkStaleTransferOrders() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(48);
        
        for (TransferOrder order : repository.getTransferOrders()) {
            if ((TransferOrderStatus.OUTBOUND.equals(order.getStatus()) || 
                 TransferOrderStatus.IN_TRANSIT.equals(order.getStatus()))
                    && order.getUpdatedAt().isBefore(threshold)) {
                order.setStatus(TransferOrderStatus.RISK);
                order.setUpdatedAt(LocalDateTime.now());
                repository.saveTransferOrder(order);
                
                ExceptionTask task = new ExceptionTask();
                task.setId(UUID.randomUUID().toString());
                task.setTransferOrderId(order.getId());
                task.setTaskType("STALE");
                task.setReason("调拨单长时间未完成，状态: " + order.getStatus());
                task.setSourceWarehouseId(order.getSourceWarehouseId());
                task.setTargetWarehouseId(order.getTargetWarehouseId());
                task.setResolved(false);
                task.setCreatedAt(LocalDateTime.now());
                repository.saveExceptionTask(task);
            }
        }
    }
}
