package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.dto.UserDTO;

public class UserDAOImpl implements UserDAO {

    private UserDTO mapRow(ResultSet rs) throws Exception {
        UserDTO user = new UserDTO();
        user.setUserId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        return user;
    }

    public int registerUser(UserDTO user) {
        int result = 0;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "INSERT INTO user (name, email, password) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            result = ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public boolean isEmailExists(String email) {
        boolean exists = false;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT id FROM user WHERE email = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                exists = true;
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return exists;
    }

    public boolean isEmailUsedByOther(String email, int userId) {
        boolean used = false;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT id FROM user WHERE email = ? AND id <> ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                used = true;
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return used;
    }

    public UserDTO login(String email, String password) {
        UserDTO user = null;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT * FROM user WHERE email = ? AND password = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                user = mapRow(rs);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return user;
    }

    public UserDTO getUserById(int userId) {
        UserDTO user = null;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT * FROM user WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                user = mapRow(rs);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return user;
    }

    public List<UserDTO> getAllCustomers() {
        List<UserDTO> list = new ArrayList<UserDTO>();
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT * FROM user WHERE email <> ? ORDER BY id";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, ADMIN_EMAIL);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<UserDTO> searchCustomers(String keyword) {
        List<UserDTO> list = new ArrayList<UserDTO>();
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT * FROM user WHERE (name LIKE ? OR email LIKE ?) AND email <> ? ORDER BY id";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, ADMIN_EMAIL);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public int updateProfile(int userId, String name, String email) {
        int result = 0;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "UPDATE user SET name = ?, email = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, userId);
            result = ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public int updatePassword(int userId, String newPassword) {
        int result = 0;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "UPDATE user SET password = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            result = ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public int deleteUser(int userId) {
        int result = 0;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "DELETE FROM user WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            result = ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}