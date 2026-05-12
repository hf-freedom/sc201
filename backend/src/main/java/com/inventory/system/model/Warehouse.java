package com.inventory.system.model;

import java.time.LocalDateTime;

public class Warehouse {
    private String id;
    private String name;
    private String location;
    private boolean frozen;
    private LocalDateTime frozenUntil;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public boolean isFrozen() { return frozen; }
    public void setFrozen(boolean frozen) { this.frozen = frozen; }
    public LocalDateTime getFrozenUntil() { return frozenUntil; }
    public void setFrozenUntil(LocalDateTime frozenUntil) { this.frozenUntil = frozenUntil; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
