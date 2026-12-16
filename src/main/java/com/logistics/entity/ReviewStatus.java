package com.logistics.entity;

/** 人工核查状态（V2.0 新增） */
public enum ReviewStatus {
    NONE("无"),
    PENDING("待人工核查"),
    RESOLVED("已解除");

    private final String label;
    ReviewStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
