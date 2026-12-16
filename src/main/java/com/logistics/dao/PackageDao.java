package com.logistics.dao;

import com.logistics.entity.PackageStatus;
import com.logistics.entity.ReviewStatus;
import com.logistics.util.DBUtil;
import com.logistics.entity.Package;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PackageDao {
    public void insert(Package p) {
        String sql = "INSERT INTO package(code, tracking_no, receiver_name, address, phone, status, review_status) VALUES(?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCode());
            ps.setString(2, p.getTrackingNo());
            ps.setString(3, p.getReceiverName());
            ps.setString(4, p.getAddress());
            ps.setString(5, p.getPhone());
            ps.setString(6, p.getStatus().name());
            ps.setString(7, p.getReviewStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增包裹失败", e);
        }
    }

    public void updateStatus(String code, PackageStatus status) {
        String sql = "UPDATE package SET status=? WHERE code=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, code);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新包裹状态失败", e);
        }
    }

    public void updateReviewStatus(String code, ReviewStatus reviewStatus) {
        String sql = "UPDATE package SET review_status=? WHERE code=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reviewStatus.name());
            ps.setString(2, code);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新人工核查状态失败", e);
        }
    }

    public Package findByCode(String code) {
        String sql = "SELECT * FROM package WHERE code=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询包裹失败", e);
        }
        return null;
    }

    public Package findByTrackingNo(String trackingNo) {
        String sql = "SELECT * FROM package WHERE tracking_no=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trackingNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("按运单号查询包裹失败", e);
        }
        return null;
    }

    public List<Package> findByStatus(PackageStatus status) {
        List<Package> list = new ArrayList<>();
        String sql = "SELECT * FROM package WHERE status=? ORDER BY code";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("按状态查询包裹失败", e);
        }
        return list;
    }

    public List<Package> findAll() {
        List<Package> list = new ArrayList<>();
        String sql = "SELECT * FROM package ORDER BY code";
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("查询包裹列表失败", e);
        }
        return list;
    }

    private Package mapRow(ResultSet rs) throws SQLException {
        Package p = new Package();
        p.setId(rs.getInt("id"));
        p.setCode(rs.getString("code"));
        p.setTrackingNo(rs.getString("tracking_no"));
        p.setReceiverName(rs.getString("receiver_name"));
        p.setAddress(rs.getString("address"));
        p.setPhone(rs.getString("phone"));
        p.setStatus(PackageStatus.valueOf(rs.getString("status")));
        p.setReviewStatus(ReviewStatus.valueOf(rs.getString("review_status")));
        return p;
    }
}
