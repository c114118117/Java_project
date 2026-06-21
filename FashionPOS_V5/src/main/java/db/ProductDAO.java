package db;
import java.sql.*;
import java.util.*;
import data_type.Product;

public class ProductDAO {
    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getString("product_id"));
        p.setCategory(rs.getString("category"));
        p.setName(rs.getString("name"));
        p.setPrice((int) rs.getDouble("price"));
        p.setImgUrl(rs.getString("image_url"));
        p.setDescription(rs.getString("description"));
        p.setColors(rs.getString("colors"));
        p.setSizes(rs.getString("sizes"));
        return p;
    }
    
    public boolean insert(Product p) {
        // 如果你的資料庫是 products，請手動把下方 product 改為 products
        String sql = "INSERT INTO product(product_id,category,name,price,image_url,description,colors,sizes) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1,p.getProductId()); ps.setString(2,p.getCategory());
            ps.setString(3,p.getName()); ps.setInt(4,p.getPrice());
            ps.setString(5,p.getImgUrl()); ps.setString(6,p.getDescription());
            ps.setString(7,p.getColors()); ps.setString(8,p.getSizes());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { 
            System.out.println("❌ 產品新增失敗，詳細原因: " + e.getMessage()); 
            return false; 
        }
    }
    
    // ── ✨ 核心修正：優化 update 方法並加入防呆與詳細錯誤捕捉 ──
    public boolean update(Product p) {
        if (p == null || p.getProductId() == null) return false;
        String sql = "UPDATE product SET category=?, name=?, price=?, image_url=?, description=?, colors=?, sizes=? WHERE product_id=?";
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getCategory()); 
            ps.setString(2, p.getName()); 
            ps.setInt(3, p.getPrice());
            ps.setString(4, p.getImgUrl()); 
            ps.setString(5, p.getDescription());
            ps.setString(6, p.getColors()); 
            ps.setString(7, p.getSizes()); 
            ps.setString(8, p.getProductId().trim());
            
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) { 
            System.out.println("❌ 產品更新失敗，詳細原因: " + e.getMessage()); 
            return false; 
        }
    }
    
    // ── ✨ 核心修正：優化 delete 方法 ──
    public boolean delete(Product p) {
        if (p == null) return false;
        return deleteById(p.getProductId());
    }

    // 直接傳入 ID 的防呆刪除方法
    public boolean deleteById(String productId) {
        if (productId == null || productId.isBlank()) return false;
        String sql = "DELETE FROM product WHERE product_id=?";
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, productId.trim()); 
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) { 
            System.out.println("❌ 產品刪除失敗，詳細原因: " + e.getMessage()); 
            return false; 
        }
    }
    
    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM product ORDER BY product_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { System.out.println("getAllProducts error: " + e.getMessage()); }
        return list;
    }
    
    public List<Product> getProductsById(String id) {
        List<Product> list = new ArrayList<>();
        if (id == null || id.isBlank()) return list;
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM product WHERE product_id=?")) {
            ps.setString(1, id.trim());
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { System.out.println("getById error: " + e.getMessage()); }
        return list;
    }
    
    public List<Product> getProductsByCategory(String cat) {
        List<Product> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM product WHERE category=?")) {
            ps.setString(1, cat);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { System.out.println("getByCategory error: " + e.getMessage()); }
        return list;
    }
    
    public List<Product> getProductsByName(String name) {
        List<Product> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM product WHERE name LIKE ?")) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { System.out.println("getByName error: " + e.getMessage()); }
        return list;
    }
    
    public String[] getCategories() {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (Product p : getAllProducts()) if (p.getCategory() != null) set.add(p.getCategory());
        return set.toArray(new String[0]);
    }
    
    public TreeMap<String, Product> getProducts() {
        TreeMap<String, Product> map = new TreeMap<>();
        for (Product p : getAllProducts()) map.put(p.getProductId(), p);
        return map;
    }
}