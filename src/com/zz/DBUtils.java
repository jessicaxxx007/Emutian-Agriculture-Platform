package com.zz;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// 数据库连接工具类
public class DBUtils {

    private static final String URL = "jdbc:mysql://localhost/emutian?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root"; // MySQL用户名
    private static final String PASSWORD = "123456"; // MySQL密码
    private static Connection conn = null;

    // 加载驱动
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL驱动加载成功");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("驱动加载失败：" + e.getMessage());
        }
    }

    // 通用 增删改
    public static int executeUpdate(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            // 设置SQL参数
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]); // 参数索引从1开始
            }
            return pstmt.executeUpdate(); // 返回影响的行数
        } catch (SQLException e) {
            e.printStackTrace();
            return -1; // 执行失败返回-1
        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    // 通用 查
    public static <T> T executeQuery(String sql, ResultSetHandler<T> handler, Object... params) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            // 设置SQL参数
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            rs = pstmt.executeQuery();
            return handler.handle(rs); // 调用回调处理结果集
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // 连接数据库
    private static Connection getConnection() {
        if (conn != null) {
            return conn;
        }
        try {
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException("数据库连接失败：" + e.getMessage());
        }
    }

    private static void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try {
            if (conn != null)
                conn.close();
            if (pstmt != null)
                pstmt.close();
            if (rs != null)
                rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public interface ResultSetHandler<T> {
        T handle(ResultSet rs) throws SQLException;
    }
}
