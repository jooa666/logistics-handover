package com.logistics.service;

import com.logistics.dao.CourierDao;
import com.logistics.entity.Courier;
import com.logistics.entity.CourierStatus;

import java.util.List;
import java.util.stream.Collectors;

public class CourierService {
    private final CourierDao dao = new CourierDao();

    public void addCourier(Courier c) {
        if (c.getCode() == null || c.getCode().isBlank()) {
            throw new IllegalArgumentException("配送员编号不能为空");
        }
        if (c.getName() == null || c.getName().isBlank()) {
            throw new IllegalArgumentException("配送员姓名不能为空");
        }
        if (dao.findByCode(c.getCode()) != null) {
            throw new IllegalArgumentException("配送员编号已存在：" + c.getCode());
        }
        if (c.getDailyLimit() <= 0) {
            throw new IllegalArgumentException("每日上限必须大于 0");
        }
        dao.insert(c);
    }

    /** 修改配送员信息：可改姓名/电话/上限/状态 */
    public void updateCourier(Courier c) {
        if (c.getCode() == null || c.getCode().isBlank()) {
            throw new IllegalArgumentException("配送员编号不能为空");
        }
        if (c.getName() == null || c.getName().isBlank()) {
            throw new IllegalArgumentException("配送员姓名不能为空");
        }
        Courier existing = dao.findByCode(c.getCode());
        if (existing == null) {
            throw new IllegalArgumentException("配送员不存在：" + c.getCode());
        }
        if (c.getDailyLimit() <= 0) {
            throw new IllegalArgumentException("每日上限必须大于 0");
        }
        if (c.getStatus() == null) {
            c.setStatus(existing.getStatus());
        }
        dao.update(c);
    }

    public Courier findByCode(String code) {
        return dao.findByCode(code);
    }

    public void disable(String code) {
        if (dao.findByCode(code) == null) {
            throw new IllegalArgumentException("配送员不存在：" + code);
        }
        dao.disable(code);
    }

    public List<Courier> listAll() {
        return dao.findAll();
    }

    public List<Courier> listActive() {
        return dao.findAll().stream()
                .filter(c -> c.getStatus() == CourierStatus.ACTIVE)
                .collect(Collectors.toList());
    }
}
