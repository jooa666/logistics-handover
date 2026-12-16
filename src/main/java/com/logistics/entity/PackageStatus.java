package com.logistics.entity;

public enum PackageStatus {
    WAIT_ASSIGN("待分配"),
    ASSIGNED("已分配"),
    DELIVERING("配送中"),
    WAIT_RETURN("待退回"),
    SIGNED("已签收"),
    RETURNED("已退回");

    private final String label;
    PackageStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
