package com.inventory.system.controller;

import com.inventory.system.dto.RejectRequest;
import com.inventory.system.dto.TransferInboundRequest;
import com.inventory.system.model.TransferOrder;
import com.inventory.system.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfer")
public class TransferController {
    
    @Autowired
    private InventoryService service;
    
    @GetMapping
    public List<TransferOrder> getAll() {
        return service.getAllTransferOrders();
    }
    
    @PostMapping
    public TransferOrder create(@RequestBody TransferOrder order) {
        return service.createTransferOrder(order);
    }
    
    @PostMapping("/{id}/outbound")
    public TransferOrder outbound(@PathVariable String id) {
        return service.processTransferOutbound(id);
    }
    
    @PostMapping("/{id}/in-transit")
    public TransferOrder inTransit(@PathVariable String id) {
        return service.markInTransit(id);
    }
    
    @PostMapping("/confirm-inbound")
    public TransferOrder confirmInbound(@RequestBody TransferInboundRequest request) {
        return service.confirmInbound(request.getTransferId(), request.getReceivedQuantities());
    }
    
    @PostMapping("/reject")
    public TransferOrder reject(@RequestBody RejectRequest request) {
        return service.rejectTransfer(request.getTransferId(), request.getReason());
    }
    
    @PostMapping("/{id}/complete")
    public TransferOrder complete(@PathVariable String id) {
        return service.completeTransfer(id);
    }
}
