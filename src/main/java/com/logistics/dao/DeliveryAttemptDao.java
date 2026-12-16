package com.logistics.dao;

import com.logistics.entity.DeliveryAttempt;
import com.logistics.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeliveryAttemptDao {
    public void insert(DeliveryAttempt a) {
        String sql = "INSERT INTO delivery_attempt(code, package_code, courier_code, assign_date, assign_time, pickup_time, result, fail_reason, fail_category, return_time) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getCode());
            ps.setString(2, a.getPackageCode());
            ps.setString(3, a.getCourierCode());
            ps.setString(4, a.getAssignDate());
            ps.setString(5, a.getAssignTime());
            ps.setString(6, a.getPickupTime());
            ps.setString(7, a.getResult());
            ps.setString(8, a.getFailReason());
            ps.setString(9, a.getFailCategory());
            ps.setString(10, a.getReturnTime());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增配送尝试失败", e);
        }
    }

    public void update(DeliveryAttempt a) {
        String sql = "UPDATE delivery_attempt SET pickup_time=?, result=?, fail_reason=?, fail_category=?, return_time=? WHERE code=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getPickupTime());
            ps.setString(2, a.getResult());
            ps.setString(3, a.getFailReason());
            ps.setString(4, a.getFailCategory());
            ps.setString(5, a.getReturnTime());
            ps.setString(6, a.getCode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新配送尝试失败", e);
        }
    }

    public DeliveryAttempt findByCode(String code) {
        String sql = "SELECT * FROM delivery_attempt WHERE code=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询配送尝试失败", e);
        }
        return null;
    }

    public DeliveryAttempt findActiveByPackage(String packageCode) {
        String sql = "SELECT * FROM delivery_attempt WHERE package_code=? AND result IS NULL";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, packageCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询包裹进行中尝试失败", e);
        }
        return null;
    }

    public int countByCourierAndDate(String courierCode, String assignDate) {
        String sql = "SELECT COUNT(*) FROM delivery_attempt WHERE courier_code=? AND assign_date=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courierCode);
            ps.setString(2, assignDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计配送数量失败", e);
        }
        return 0;
    }

    public List<DeliveryAttempt> findAll() {
        List<DeliveryAttempt> list = new ArrayList<>();
        String sql = "SELECT * FROM delivery_attempt ORDER BY code";
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("查询配送尝试列表失败", e);
        }
        return list;
    }

    public List<DeliveryAttempt> findUnfinished() {
        List<DeliveryAttempt> list = new ArrayList<>();
        String sql = "SELECT * FROM delivery_attempt WHERE result IS NULL " +
                "OR (result='FAILED' AND return_time IS NULL) ORDER BY code";
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("查询未完结任务失败", e);
        }
        return list;
    }

    public List<DeliveryAttempt> findByCourierAndDate(String courierCode, String assignDate) {
        List<DeliveryAttempt> list = new ArrayList<>();
        String sql = "SELECT * FROM delivery_attempt WHERE courier_code=? AND assign_date=? ORDER BY code";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courierCode);
            ps.setString(2, assignDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("按配送员日期查询失败", e);
        }
        return list;
    }

    /** 查某包裹最近 N 条失败记录（按时间倒序），用于判断连续失败 */
    public List<DeliveryAttempt> findRecentFailedByPackage(String packageCode, int limit) {
        List<DeliveryAttempt> list = new ArrayList<>();
        String sql = "SELECT * FROM delivery_attempt WHERE package_code=? AND result='FAILED' ORDER BY id DESC LIMIT ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, packageCode);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询包裹最近失败记录失败", e);
        }
        return list;
    }

    private DeliveryAttempt mapRow(ResultSet rs) throws SQLException {
        DeliveryAttempt a = new DeliveryAttempt();
        a.setId(rs.getInt("id"));
        a.setCode(rs.getString("code"));
        a.setPackageCode(rs.getString("package_code"));
        a.setCourierCode(rs.getString("courier_code"));
        a.setAssignDate(rs.getString("assign_date"));
        a.setAssignTime(rs.getString("assign_time"));
        a.setPickupTime(rs.getString("pickup_time"));
        a.setResult(rs.getString("result"));
        a.setFailReason(rs.getString("fail_reason"));
        a.setFailCategory(rs.getString("fail_category"));
        a.setReturnTime(rs.getString("return_time"));
        return a;
    }

    public String findActiveCourierCode(String packageCode) {
        String sql = "SELECT courier_code FROM delivery_attempt WHERE package_code=? AND result IS NULL";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, packageCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("courier_code");
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询包裹当前配送员失败", e);
        }
        return null;
    }
}
