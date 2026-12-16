package com.logistics.entity;

public class DeliveryAttempt {
    private int id;
    private String code;          // 唯一编号
    private String packageCode;   // 包裹编号
    private String courierCode;   // 配送员编号
    private String assignDate;    // 分配的业务日期 yyyy-MM-dd
    private String assignTime;    // 分配时间 yyyy-MM-dd HH:mm:ss
    private String pickupTime;    // 领取时间
    private String result;        // SIGNED=签收 / FAILED=失败 / null=未完成
    private String failReason;    // 失败原因
    private String returnTime;    // 实际退回时间

    public DeliveryAttempt() {}
    public DeliveryAttempt(String code, String packageCode, String courierCode) {
        this.code = code;
        this.packageCode = packageCode;
        this.courierCode = courierCode;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getPackageCode() { return packageCode; }
    public void setPackageCode(String packageCode) { this.packageCode = packageCode; }
    public String getCourierCode() { return courierCode; }
    public void setCourierCode(String courierCode) { this.courierCode = courierCode; }
    public String getAssignDate() { return assignDate; }
    public void setAssignDate(String assignDate) { this.assignDate = assignDate; }
    public String getAssignTime() { return assignTime; }
    public void setAssignTime(String assignTime) { this.assignTime = assignTime; }
    public String getPickupTime() { return pickupTime; }
    public void setPickupTime(String pickupTime) { this.pickupTime = pickupTime; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }
    public String getReturnTime() { return returnTime; }
    public void setReturnTime(String returnTime) { this.returnTime = returnTime; }
}
