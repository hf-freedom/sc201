package com.inventory.system.controller;

import com.inventory.system.model.*;
import com.inventory.system.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {
    
    @Autowired
    private InventoryService service;
    
    @GetMapping
    public List<Warehouse> getAll() {
        return service.getAllWarehouses();
    }
    
    @GetMapping("/{id}")
    public Warehouse getById(@PathVariable String id) {
        return service.getWarehouseById(id);
    }
    
    @PostMapping
    public Warehouse create(@RequestBody Warehouse warehouse) {
        return service.createWarehouse(warehouse);
    }
    
    @PostMapping("/{id}/freeze")
    public void freeze(@PathVariable String id, @RequestBody Map<String, String> params) {
        LocalDateTime until = params.get("until") != null 
            ? LocalDateTime.parse(params.get("until").replace("Z", ""))
            : LocalDateTime.now().plusHours(24);
        service.freezeWarehouse(id, until);
    }
    
    @PostMapping("/{id}/unfreeze")
    public void unfreeze(@PathVariable String id) {
        service.unfreezeWarehouse(id);
    }
}
