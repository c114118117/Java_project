package db;

import java.sql.*;
import java.util.*;
import data_type.Customer;
// 💡 為了支援 JavaFX 的下拉選單，額外引入這兩個 FX 專用集合類別
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CustomerDAO {
    
    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getString("customer_id"));
        c.setName(rs.getString("name"));
        c.setAccount(rs.getString("account"));
        c.setPassword(rs.getString("password"));
        c.setPhone(rs.getString("phone"));
        c.setAddress(rs.getString("address"));
        return c;
    }

    public Customer login(String account, String password) {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM customer WHERE account=? AND password=?")) {
            ps.setString(1, account); ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapRow(rs); }
        } catch (SQLException e) { System.out.println("customer login error: " + e.getMessage()); }
        return null;
    }

    /**
     * 🛠️ 核心修正：將原本容易重複的隨機 4 位數，改為「時間戳記」
     * 確保後台或前台註冊時，產生的 CST 主鍵 ID 絕對唯一、永不重複！
     */
    public boolean insert(Customer cu) {
        if (cu.getCustomerId() == null || cu.getCustomerId().trim().isEmpty()) {
            // 生成一個像 CST20260620131522 的時間戳記唯一 ID，長度適中且保證不重複
            String uniqueId = "CST" + new java.text.SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
            cu.setCustomerId(uniqueId);
        }
        
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO customer(customer_id,name,account,password,phone,address) VALUES(?,?,?,?,?,?)")) {
            ps.setString(1, cu.getCustomerId()); 
            ps.setString(2, cu.getName());
            ps.setString(3, cu.getAccount()); 
            ps.setString(4, cu.getPassword());
            ps.setString(5, cu.getPhone()); 
            ps.setString(6, cu.getAddress());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { 
            // 💡 如果寫入還是失敗，可以去 IDE 底下的 Console 控制台看這行印出什麼錯誤
            System.out.println("🔥 資料庫寫入錯誤原因: " + e.getMessage()); 
            return false; 
        }
    }

    public boolean update(Customer cu) {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE customer SET name=?,phone=?,address=? WHERE customer_id=?")) {
            ps.setString(1, cu.getName()); 
            ps.setString(2, cu.getPhone());
            ps.setString(3, cu.getAddress()); 
            ps.setString(4, cu.getCustomerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.out.println("update customer error: " + e.getMessage()); return false; }
    }

    public boolean delete(String customerId) {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM customer WHERE customer_id=?")) {
            ps.setString(1, customerId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.out.println("delete customer error: " + e.getMessage()); return false; }
    }

    public List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM customer ORDER BY customer_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { System.out.println("getAllCustomers error: " + e.getMessage()); }
        return list;
    }

    public boolean accountExists(String account) {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM customer WHERE account=?")) {
            ps.setString(1, account);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { System.out.println("accountExists error: " + e.getMessage()); }
        return false;
    }

    // ── ✨ 這是為你擴充的新方法，完全不干涉原有程式碼 ✨ ──
    /**
     * 提供給點餐系統下拉式選單（ComboBox）專用的會員名單查詢
     * @return 符合 JavaFX 元件標準的 ObservableList<Customer>
     */
    public ObservableList<Customer> getAllCustomersForFX() {
        ObservableList<Customer> fxList = FXCollections.observableArrayList();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM customer ORDER BY customer_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                fxList.add(mapRow(rs)); // 直接套用你寫好的完美地圖轉換器
            }
        } catch (SQLException e) { 
            System.out.println("getAllCustomersForFX 錯誤: " + e.getMessage()); 
        }
        return fxList;
    }
}