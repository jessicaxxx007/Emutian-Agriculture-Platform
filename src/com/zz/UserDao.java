package com.zz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    // 判断用户是否存在
    public static Boolean isUsernameExists(String username) {
        System.out.println("查询用户：" + username);/*  */
        return getUserByUsername(username) != null;
    }

    // 添加用户
    public static void addUser(User user) {
        String sql = "INSERT INTO user (username, password, phone, role, register_time) VALUES (?, ?, ?, ?, ?)";
        int rows = DBUtils.executeUpdate(sql, user.getUsername(), user.getPassword(), user.getPhone(), user.getRole(),
                user.getRegisterTime());
        if (rows > 0) {
            System.out.println("用户添加成功");
        } else {
            System.out.println("用户添加失败");
        }
    }

    // 删除用户
    public static void delUserById(int id) {
        String sql = "DELETE FROM user WHERE id = ?";
        int rows = DBUtils.executeUpdate(sql, id);
        if (rows > 0) {
            System.out.println("用户删除成功");
        } else {
            System.out.println("未找到ID为" + id + "的用户");
        }
    }

    // 查询所有用户
    public static List<User> getAllUsers() {
        String sql = "SELECT * FROM user";
        return DBUtils.executeQuery(sql, rs -> {
            List<User> userList = new ArrayList<>();
            while (rs.next()) {
                userList.add(parseUserFromResultSet(rs));
            }
            return userList;
        });
    }

    // 查询专家信息
    public static List<User> getExpertUsers() {
        String sql = "SELECT * FROM user WHERE role = 'expert'";
        return DBUtils.executeQuery(sql, rs -> {
            List<User> userList = new ArrayList<>();
            while (rs.next()) {
                userList.add(parseUserFromResultSet(rs));
            }
            return userList;
        });
    }

    // 获取分页农民信息
    public static PageResult<User> getFarmersByPage(int page, int pageSize, String keyword) {
        int offset = (page - 1) * pageSize;
        String countSql = "SELECT COUNT(*) AS total FROM user WHERE role = 'farmer' ";
        String sql = "SELECT * FROM user WHERE role = 'farmer' ";

        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            countSql += "AND username LIKE CONCAT('%', ?, '%') ";
            sql += "AND username LIKE CONCAT('%', ?, '%') ";
            params.add(keyword.trim());
        }

        int total = DBUtils.executeQuery(countSql, rs -> {
            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
        }, params.toArray());

        sql += "ORDER BY register_time DESC LIMIT ?, ? ";
        params.add(offset);
        params.add(pageSize);
        List<User> farmers = DBUtils.executeQuery(sql, rs -> {
            List<User> list = new ArrayList<>();
            while (rs.next()) {
                list.add(parseUserFromResultSet(rs));
            }
            return list;
        }, params.toArray());

        return new PageResult<>(farmers, total, page, pageSize);
    }

    // 根据Id获取用户
    public static User getUserById(int userId) {
        String sql = "SELECT * FROM user WHERE id = ?";
        return DBUtils.executeQuery(sql, rs -> {
            User user = null;
            if (rs.next()) {
                user = parseUserFromResultSet(rs);
            }
            return user;
        }, userId);
    }

    // 根据名字获取用户
    public static User getUserByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        return DBUtils.executeQuery(sql, rs -> {
            User user = null;
            if (rs.next()) {
                user = parseUserFromResultSet(rs);
            }
            return user;
        }, username);
    }

    // 登录信息
    public static User getUserByUsernameAndPassword(String username, String password) {
        String sql = "SELECT * FROM user WHERE username = ? AND password = ?";
        return DBUtils.executeQuery(sql, rs -> {
            User user = null;
            if (rs.next()) {
                user = parseUserFromResultSet(rs);
            }
            return user;
        }, username, password);
    }

    public static String getUsernameById(int userId) {
        String sql = "SELECT username FROM user WHERE id = ?";
        return DBUtils.executeQuery(sql, rs -> {
            if (rs.next()) {
                return rs.getString("username"); // 提取用户名
            }
            return null; // 无此用户返回null
        }, userId);
    }

    public static int getExpertIdByUsername(String username) {
        String sql = "SELECT id FROM user WHERE username = ? AND role = 'expert'";
        return DBUtils.executeQuery(sql, rs -> {
            if (rs.next()) {
                return rs.getInt("id");
            }
            throw new RuntimeException("目标专家不存在");
        }, username);
    }

    public static boolean updateUser(User updatedUser) {
        if (updatedUser == null || updatedUser.getUserId() <= 0) {
            return false; // 用户ID不能为空
        }
        String sql = "UPDATE user SET phone = ?,  " +
                "image = ?, address = ?, specialty = ? WHERE id = ?";

        int rowsAffected = DBUtils.executeUpdate(sql, updatedUser.getPhone(),
                updatedUser.getImage(), updatedUser.getAddress(), updatedUser.getSpecialty(),
                updatedUser.getUserId());
        return rowsAffected > 0;
    }

    // 从ResultSet解析Question对象
    private static User parseUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setImage(rs.getString("image"));
        user.setAddress(rs.getString("address"));
        user.setSpecialty(rs.getString("specialty"));
        user.setRegisterTime(rs.getString("register_time"));
        return user;
    }

}
