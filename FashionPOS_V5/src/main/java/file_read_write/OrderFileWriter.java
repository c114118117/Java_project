package file_read_write;
import data_type.*;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.Formatter;

/** 保留舊版 CSV 寫入（相容性用，新版使用 db.OrderDAO） */
public class OrderFileWriter {
    public static boolean insertSaleOrder(SaleOrder order) {
        try (Formatter fmt = new Formatter(new FileWriter("mydatasets/orders.csv", true))) {
            fmt.format("%s,%s,%.0f,%s%n", order.getOrderId(),
                order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                order.getTotalAmount(), order.getCustomerId());
            return true;
        } catch (IOException e) { System.err.println("OrderFileWriter error: " + e.getMessage()); return false; }
    }
    public static boolean insertOrderDetail(OrderDetail detail) {
        try (Formatter fmt = new Formatter(new FileWriter("mydatasets/order_details.csv", true))) {
            fmt.format("%s,%s,%d%n", detail.getOrderId(), detail.getProductId(), detail.getQuantity());
            return true;
        } catch (IOException e) { System.err.println("OrderFileWriter error: " + e.getMessage()); return false; }
    }
}
