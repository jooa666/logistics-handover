package com.logistics.entity;

public class Courier {
    private int id;
    private String code;         // 唯一编号，如 C001
    private String name;
    private String phone;
    private int dailyLimit = 20; // 每日上限，默认20
    private CourierStatus status = CourierStatus.ACTIVE;

    public Courier() {}
    public Courier(String code, String name, String phone, int dailyLimit) {
        this.code = code;
        this.name = name;
        this.phone = phone;
        this.dailyLimit = dailyLimit;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getDailyLimit() { return dailyLimit; }
    public void setDailyLimit(int dailyLimit) { this.dailyLimit = dailyLimit; }
    public CourierStatus getStatus() { return status; }
    public void setStatus(CourierStatus status) { this.status = status; }
}
