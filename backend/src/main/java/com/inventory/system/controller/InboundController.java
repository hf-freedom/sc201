package com.inventory.system.controller;

import com.inventory.system.model.InboundOrder;
import com.inventory.system.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inbound")
public class InboundController {
    
    @Autowired
    private InventoryService service;
    
    @GetMapping
    public List<InboundOrder> getAll() {
        return service.getAllInboundOrders();
    }
    
    @PostMapping
    public InboundOrder create(@RequestBody InboundOrder order) {
        return service.createInboundOrder(order);
    }
}
