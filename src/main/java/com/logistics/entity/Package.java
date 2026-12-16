package com.logistics.entity;

public class Package {
    private int id;
    private String code;
    private String trackingNo;
    private String receiverName;
    private String address;
    private String phone;
    private PackageStatus status = PackageStatus.WAIT_ASSIGN;
    private ReviewStatus reviewStatus = ReviewStatus.NONE;

    public Package() {}
    public Package(String code, String trackingNo, String receiverName,
                   String address, String phone) {
        this.code = code;
        this.trackingNo = trackingNo;
        this.receiverName = receiverName;
        this.address = address;
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTrackingNo() { return trackingNo; }
    public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public PackageStatus getStatus() { return status; }
    public void setStatus(PackageStatus status) { this.status = status; }

    public ReviewStatus getReviewStatus() { return reviewStatus; }
    public void setReviewStatus(ReviewStatus reviewStatus) { this.reviewStatus = reviewStatus; }
}
