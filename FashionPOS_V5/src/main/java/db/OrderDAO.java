package db;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import data_type.*;

public class OrderDAO {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public boolean insertSaleOrder(SaleOrder so) {
        String sql = "INSERT INTO sale_order(order_id,order_date,total_amount,customer_id,status) VALUES(?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, so.getOrderId());
            ps.setString(2, FMT.format(so.getOrderDate()));
            ps.setDouble(3, so.getTotalAmount());
            ps.setString(4, so.getCustomerId());
            ps.setString(5, so.getStatus() == null ? "已完成" : so.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.out.println("insertSaleOrder error: " + e.getMessage()); return false; }
    }

    public boolean insertOrderDetail(OrderDetail d) {
        String sql = "INSERT INTO order_detail(order_id,product_id,quantity,color,size,unit_price) VALUES(?,?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getOrderId()); ps.setString(2, d.getProductId());
            ps.setInt(3, d.getQuantity()); ps.setString(4, d.getColor());
            ps.setString(5, d.getSize()); ps.setDouble(6, d.getUnitPrice());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.out.println("insertOrderDetail error: " + e.getMessage()); return false; }
    }

    public List<SaleOrder> getAllOrders() {
        List<SaleOrder> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM sale_order ORDER BY order_date DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SaleOrder so = new SaleOrder();
                so.setOrderId(rs.getString("order_id"));
                so.setOrderDate(LocalDateTime.parse(rs.getString("order_date"), FMT));
                so.setTotalAmount(rs.getDouble("total_amount"));
                so.setCustomerId(rs.getString("customer_id"));
                so.setStatus(rs.getString("status"));
                list.add(so);
            }
        } catch (SQLException e) { System.out.println("getAllOrders error: " + e.getMessage()); }
        return list;
    }

    public List<SaleOrder> getOrdersByCustomer(String customerId) {
        List<SaleOrder> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM sale_order WHERE customer_id=? ORDER BY order_date DESC")) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SaleOrder so = new SaleOrder();
                    so.setOrderId(rs.getString("order_id"));
                    so.setOrderDate(LocalDateTime.parse(rs.getString("order_date"), FMT));
                    so.setTotalAmount(rs.getDouble("total_amount"));
                    so.setCustomerId(rs.getString("customer_id"));
                    so.setStatus(rs.getString("status"));
                    list.add(so);
                }
            }
        } catch (SQLException e) { System.out.println("getOrdersByCustomer error: " + e.getMessage()); }
        return list;
    }

    public List<OrderDetail> getOrderDetailsByOrderId(String orderId) {
        List<OrderDetail> list = new ArrayList<>();
        String sql = "SELECT od.*, p.name AS product_name FROM order_detail od " +
                     "JOIN product p ON od.product_id = p.product_id WHERE od.order_id = ?";
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderDetail d = new OrderDetail();
                    d.setId(rs.getInt("id")); 
                    d.setOrderId(rs.getString("order_id"));
                    d.setProductId(rs.getString("product_id")); 
                    d.setQuantity(rs.getInt("quantity"));
                    d.setColor(rs.getString("color")); 
                    d.setSize(rs.getString("size"));
                    d.setUnitPrice(rs.getDouble("unit_price"));
                    // 藉由外部 setter 或在物件內定義，確保 PropertyValueFactory("productName") 能順利抓取
                    d.setProductName(rs.getString("product_name"));
                    // 計算並填入小計屬性，供 TableView 綁定
                    d.setSubtotal(d.getUnitPrice() * d.getQuantity());
                    list.add(d);
                }
            }
        } catch (SQLException e) { System.out.println("getOrderDetailsByOrderId error: " + e.getMessage()); }
        return list;
    }

    public boolean update(SaleOrder so) {
        String sql = "UPDATE sale_order SET status=? WHERE order_id=?";
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, so.getStatus());
            ps.setString(2, so.getOrderId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.out.println("update order error: " + e.getMessage()); return false; }
    }

    public double getTotalRevenue() {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(total_amount),0) FROM sale_order");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { System.out.println("getTotalRevenue error: " + e.getMessage()); }
        return 0;
    }

    public int getOrderCount() {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM sale_order");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { System.out.println("getOrderCount error: " + e.getMessage()); }
        return 0;
    }

    public List<Object[]> getBestSellingProducts(int limit) {
        List<Object[]> result = new ArrayList<>();
        String sql = "SELECT p.name, SUM(od.quantity) AS total_qty, SUM(od.quantity*od.unit_price) AS total_sales " +
                     "FROM order_detail od JOIN product p ON od.product_id=p.product_id " +
                     "GROUP BY p.product_id ORDER BY total_qty DESC LIMIT ?";
        try (Connection c = DBConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(new Object[]{rs.getString("name"),rs.getInt("total_qty"),rs.getDouble("total_sales")});
            }
        } catch (SQLException e) { System.out.println("getBestSelling error: " + e.getMessage()); }
        return result;
    }
}