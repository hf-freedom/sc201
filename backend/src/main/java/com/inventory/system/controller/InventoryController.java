package com.inventory.system.controller;

import com.inventory.system.model.Inventory;
import com.inventory.system.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventories")
public class InventoryController {
    
    @Autowired
    private InventoryService service;
    
    @GetMapping
    public List<Inventory> getAll() {
        return service.getAllInventories();
    }
    
    @GetMapping("/summary")
    public Map<String, Object> getSummary(
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String productId) {
        return service.getInventorySummary(warehouseId, productId);
    }
}
