package com.logistics.service;

import com.logistics.dao.CourierDao;
import com.logistics.dao.DeliveryAttemptDao;
import com.logistics.entity.Courier;
import com.logistics.entity.Package;
import com.logistics.entity.ReviewStatus;

import com.logistics.dao.PackageDao;
import com.logistics.entity.PackageStatus;

import java.util.ArrayList;
import java.util.List;

public class PackageService {
    private final PackageDao dao = new PackageDao();
    private final DeliveryAttemptDao attemptDao = new DeliveryAttemptDao();
    private final CourierDao courierDao = new CourierDao();

    public void addPackage(Package p) {
        if (p.getCode() == null || p.getCode().isBlank()) {
            throw new IllegalArgumentException("包裹编号不能为空");
        }
        if (p.getTrackingNo() == null || p.getTrackingNo().isBlank()) {
            throw new IllegalArgumentException("运单号不能为空");
        }
        if (dao.findByCode(p.getCode()) != null) {
            throw new IllegalArgumentException("包裹编号已存在：" + p.getCode());
        }
        if (dao.findByTrackingNo(p.getTrackingNo()) != null) {
            throw new IllegalArgumentException("运单号已存在：" + p.getTrackingNo());
        }
        dao.insert(p);
    }

    public List<Package> listAll() {
        return dao.findAll();
    }

    /** 可分配的包裹 = 待分配 + 已退回，且不在人工核查中 */
    public List<Package> listAssignable() {
        List<Package> result = new ArrayList<>();
        for (Package p : dao.findByStatus(PackageStatus.WAIT_ASSIGN)) {
            if (p.getReviewStatus() != ReviewStatus.PENDING) result.add(p);
        }
        for (Package p : dao.findByStatus(PackageStatus.RETURNED)) {
            if (p.getReviewStatus() != ReviewStatus.PENDING) result.add(p);
        }
        return result;
    }

    public Package findByCode(String code) {
        return dao.findByCode(code);
    }

    /** 查包裹当前配送员姓名 */
    public String currentCourierName(String packageCode) {
        String courierCode = attemptDao.findActiveCourierCode(packageCode);
        if (courierCode == null) return "—";
        Courier c = courierDao.findByCode(courierCode);
        return c == null ? courierCode : c.getName();
    }

    /** V2.0：解除人工核查 */
    public void resolveReview(String packageCode) {
        Package p = dao.findByCode(packageCode);
        if (p == null) throw new IllegalArgumentException("包裹不存在：" + packageCode);
        if (p.getReviewStatus() != ReviewStatus.PENDING) {
            throw new IllegalArgumentException("该包裹不在人工核查中");
        }
        dao.updateReviewStatus(packageCode, ReviewStatus.RESOLVED);
    }
}
