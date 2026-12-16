package com.logistics.entity;

public class DeliveryAttempt {
    private int id;
    private String code;
    private String packageCode;
    private String courierCode;
    private String assignDate;
    private String assignTime;
    private String pickupTime;
    private String result;
    private String failReason;
    private String failCategory;
    private String returnTime;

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

    public String getFailCategory() { return failCategory; }
    public void setFailCategory(String failCategory) { this.failCategory = failCategory; }

    public String getReturnTime() { return returnTime; }
    public void setReturnTime(String returnTime) { this.returnTime = returnTime; }
}
