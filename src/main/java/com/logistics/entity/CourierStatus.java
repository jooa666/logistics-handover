package com.logistics.entity;

public enum CourierStatus {
    ACTIVE("在职"),
    INACTIVE("停用");

    private final String label;
    CourierStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
