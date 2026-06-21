package db;

import java.sql.*;
import java.util.*;
import data_type.Employee;

public class EmployeeDAO {

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setId(rs.getString("id"));
        emp.setDepartment(rs.getString("department"));
        emp.setUsername(rs.getString("username"));
        emp.setPassword(rs.getString("password"));
        emp.setRole(rs.getString("role"));
        return emp;
    }

    /**
     * 🔑 核心修復：補回員工登入驗證方法（解決 image_bd23e6.png 的紅字報錯問題）
     */
    public Employee login(String username, String password) {
        String sql = "SELECT * FROM employee WHERE username=? AND password=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username); 
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) { 
                if (rs.next()) {
                    return mapRow(rs); 
                }
            }
        } catch (SQLException e) { 
            System.out.println("employee login error: " + e.getMessage()); 
        }
        return null;
    }

    /**
     * 💡 自動化防呆：自動根據目前資料庫最大的 emp 編號往下累加，避免重複
     */
    public String getNextEmployeeId() {
        String sql = "SELECT id FROM employee WHERE id LIKE 'emp%' ORDER BY id DESC LIMIT 1";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String maxId = rs.getString("id"); // 取得目前最大如 "emp002"
                int num = Integer.parseInt(maxId.substring(3)); // 切出數字 2
                return "emp" + String.format("%03d", num + 1); // 轉成 "emp003"
            }
        } catch (Exception e) {
            System.out.println("計算下一個員工ID失敗: " + e.getMessage());
        }
        return "emp001"; // 如果資料庫完全沒資料，預設從 emp001 開始
    }

    public boolean insert(Employee emp) {
        // 如果傳進來的 ID 是空的，主動幫它計算並填入下一個可用 ID
        if (emp.getId() == null || emp.getId().trim().isEmpty()) {
            emp.setId(getNextEmployeeId());
        }

        String sql = "INSERT INTO employee(id, department, username, password, role) VALUES(?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            
            ps.setString(1, emp.getId());
            ps.setString(2, emp.getDepartment());
            ps.setString(3, emp.getUsername());
            ps.setString(4, emp.getPassword());
            ps.setString(5, emp.getRole());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("🔥 員工資料庫寫入失敗原因: " + e.getMessage());
            return false;
        }
    }

    public boolean update(Employee emp) {
        String sql = "UPDATE employee SET department=?, username=?, role=? WHERE id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, emp.getDepartment());
            ps.setString(2, emp.getUsername());
            ps.setString(3, emp.getRole());
            ps.setString(4, emp.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("update employee error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(String id) {
        String sql = "DELETE FROM employee WHERE id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("delete employee error: " + e.getMessage());
            return false;
        }
    }

    public List<Employee> getAllEmployees() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM employee ORDER BY id";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("getAllEmployees error: " + e.getMessage());
        }
        return list;
    }
}