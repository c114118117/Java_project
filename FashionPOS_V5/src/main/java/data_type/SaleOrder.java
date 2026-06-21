package data_type;
import java.time.LocalDateTime;
public class SaleOrder {
    private String orderId,customerId,status;
    private LocalDateTime orderDate;
    private double totalAmount;
    public SaleOrder(){}
    public SaleOrder(String orderId,LocalDateTime orderDate,double totalAmount,String customerId){
        this.orderId=orderId; this.orderDate=orderDate;
        this.totalAmount=totalAmount; this.customerId=customerId; this.status="已完成";
    }
    public String getOrderId(){return orderId;} public void setOrderId(String v){orderId=v;}
    public LocalDateTime getOrderDate(){return orderDate;} public void setOrderDate(LocalDateTime v){orderDate=v;}
    public double getTotalAmount(){return totalAmount;} public void setTotalAmount(double v){totalAmount=v;}
    public String getCustomerId(){return customerId;} public void setCustomerId(String v){customerId=v;}
    public String getStatus(){return status==null?"已完成":status;} public void setStatus(String v){status=v;}
    @Override public String toString(){return "SaleOrder["+orderId+","+totalAmount+","+customerId+"]";}
}
