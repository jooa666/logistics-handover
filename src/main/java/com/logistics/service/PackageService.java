package com.logistics.service;

import com.logistics.dao.CourierDao;
import com.logistics.dao.DeliveryAttemptDao;
import com.logistics.entity.Courier;
import com.logistics.entity.Package;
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

    public List<Package> listAssignable() {
        List<Package> result = new ArrayList<>();
        result.addAll(dao.findByStatus(PackageStatus.WAIT_ASSIGN));
        result.addAll(dao.findByStatus(PackageStatus.RETURNED));
        return result;
    }

    public Package findByCode(String code) {
        return dao.findByCode(code);
    }

    public String currentCourierName(String packageCode) {
        String courierCode = attemptDao.findActiveCourierCode(packageCode);
        if (courierCode == null) return "—";
        Courier c = courierDao.findByCode(courierCode);
        return c == null ? courierCode : c.getName();
    }
}
