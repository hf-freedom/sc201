package com.inventory.system.controller;

import com.inventory.system.model.OutboundOrder;
import com.inventory.system.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/outbound")
public class OutboundController {
    
    @Autowired
    private InventoryService service;
    
    @GetMapping
    public List<OutboundOrder> getAll() {
        return service.getAllOutboundOrders();
    }
    
    @PostMapping
    public OutboundOrder create(@RequestBody OutboundOrder order) {
        return service.createOutboundOrder(order);
    }
    
    @PostMapping("/{id}/lock")
    public OutboundOrder lock(@PathVariable String id) {
        return service.lockOutboundOrder(id);
    }
    
    @PostMapping("/{id}/approve")
    public OutboundOrder approve(@PathVariable String id) {
        return service.approveOutboundOrder(id);
    }
}
