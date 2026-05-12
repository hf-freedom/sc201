package com.inventory.system.controller;

import com.inventory.system.model.Batch;
import com.inventory.system.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
public class BatchController {
    
    @Autowired
    private InventoryService service;
    
    @GetMapping
    public List<Batch> getAll() {
        return service.getAllBatches();
    }
    
    @PostMapping
    public Batch create(@RequestBody Batch batch) {
        return service.createBatch(batch);
    }
}
