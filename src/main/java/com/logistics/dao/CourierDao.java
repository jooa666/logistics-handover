package com.logistics.dao;

import com.logistics.entity.Courier;
import com.logistics.entity.CourierStatus;
import com.logistics.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourierDao {
    public void insert(Courier c) {
        String sql = "INSERT INTO courier(code, name, phone, daily_limit, status) VALUES(?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCode());
            ps.setString(2, c.getName());
            ps.setString(3, c.getPhone());
            ps.setInt(4, c.getDailyLimit());
            ps.setString(5, c.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增配送员失败", e);
        }
    }

    public void update(Courier c) {
        String sql = "UPDATE courier SET name=?, phone=?, daily_limit=?, status=? WHERE code=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.setInt(3, c.getDailyLimit());
            ps.setString(4, c.getStatus().name());
            ps.setString(5, c.getCode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新配送员失败", e);
        }
    }

    public void disable(String code) {
        String sql = "UPDATE courier SET status='INACTIVE' WHERE code=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("停用配送员失败", e);
        }
    }

    public Courier findByCode(String code) {
        String sql = "SELECT * FROM courier WHERE code=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询配送员失败", e);
        }
        return null;
    }

    public List<Courier> findAll() {
        List<Courier> list = new ArrayList<>();
        String sql = "SELECT * FROM courier ORDER BY code";
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("查询配送员列表失败", e);
        }
        return list;
    }

    private Courier mapRow(ResultSet rs) throws SQLException {
        Courier c = new Courier();
        c.setId(rs.getInt("id"));
        c.setCode(rs.getString("code"));
        c.setName(rs.getString("name"));
        c.setPhone(rs.getString("phone"));
        c.setDailyLimit(rs.getInt("daily_limit"));
        c.setStatus(CourierStatus.valueOf(rs.getString("status")));
        return c;
    }
}
