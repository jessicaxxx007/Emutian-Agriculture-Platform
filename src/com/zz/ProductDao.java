package com.zz;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    // 新增产品
    public static boolean addProduct(Product product) {
        String sql = "INSERT INTO product " +
                "(farmer_id, name, category, price, stock, image) VALUES (?, ?, ?, ?, ?, ?)";
        int rows = DBUtils.executeUpdate(sql, product.getFarmerId(), product.getName(), product.getCategory(),
                product.getPrice(), product.getStock(), product.getImage());
        return rows > 0;
    }

    // 删除产品
    public static boolean delProductById(int productId, int farmerId) {
        String sql = "DELETE FROM product WHERE id = ? AND farmer_id = ?";
        int rows = DBUtils.executeUpdate(sql, productId, farmerId);
        return rows > 0;
    }

    // 获取指定农民的农产品
    public static List<Product> getProductsByFarmerId(int farmerId) {
        String sql = "SELECT * FROM product WHERE farmer_id = ? ORDER BY create_time DESC";
        return DBUtils.executeQuery(sql, rs -> {
            List<Product> products = new ArrayList<>();
            while (rs.next()) {
                products.add(parseProductFromResultSet(rs));
            }
            return products;
        }, farmerId);
    }

    // 获取所有的农产品
    public static List<Product> getAllProducts() {
        String sql = "SELECT * FROM product ORDER BY create_time DESC";
        return DBUtils.executeQuery(sql, rs -> {
            List<Product> products = new ArrayList<>();
            while (rs.next()) {
                products.add(parseProductFromResultSet(rs));
            }
            return products;
        });
    }

    // 获取分页农产品信息
    public static PageResult<Product> getProductsByPage(int page, int pageSize, String keyword) {
        int offset = (page - 1) * pageSize;
        String countSql = "SELECT COUNT(*) AS total FROM product ";
        String sql = "SELECT * FROM product ";

        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            countSql += "AND name LIKE CONCAT('%', ?, '%') ";
            sql += "AND name LIKE CONCAT('%', ?, '%') ";
            params.add(keyword.trim());
        }

        int total = DBUtils.executeQuery(countSql, rs -> {
            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
        }, params.toArray());

        sql += "ORDER BY update_time DESC LIMIT ?, ? ";
        params.add(offset);
        params.add(pageSize);
        List<Product> farmers = DBUtils.executeQuery(sql, rs -> {
            List<Product> list = new ArrayList<>();
            while (rs.next()) {
                Product product = parseProductFromResultSet(rs);
                product.setFarmerName(UserDao.getUsernameById(product.getFarmerId()));
                list.add(product);
            }
            return list;
        }, params.toArray());
        System.out.println(farmers);
        return new PageResult<>(farmers, total, page, pageSize);
    }

    // 从ResultSet解析Product对象
    private static Product parseProductFromResultSet(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setFarmerId(rs.getInt("farmer_id"));
        product.setName(rs.getString("name"));
        product.setCategory(rs.getString("category"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStock(rs.getInt("stock"));
        product.setImage(rs.getString("image"));
        product.setCreateTime(rs.getString("create_time"));
        product.setUpdateTime(rs.getString("update_time"));
        return product;
    }
}