package com.logistics.entity;

/** 失败原因分类（V2.0 新增） */
public enum FailCategory {
    ADDRESS("地址问题"),
    RECIPIENT_ABSENT("收件人不在"),
    REFUSED("拒收"),
    OTHER("其他");

    private final String label;
    FailCategory(String label) { this.label = label; }
    public String getLabel() { return label; }
}
