package data_type;
public class OrderDetail {
    private int id,quantity;
    private String orderId,productId,color,size;
    private double unitPrice;
    public OrderDetail(){}
    public OrderDetail(String orderId,String productId,int quantity,String color,String size,double unitPrice){
        this.orderId=orderId; this.productId=productId; this.quantity=quantity;
        this.color=color==null?"":color; this.size=size==null?"":size; this.unitPrice=unitPrice;
    }
    public OrderDetail(String orderId,String productId,int quantity){
        this(orderId,productId,quantity,"","",0);
    }
    public int getId(){return id;} public void setId(int v){id=v;}
    public String getOrderId(){return orderId;} public void setOrderId(String v){orderId=v;}
    public String getProductId(){return productId;} public void setProductId(String v){productId=v;}
    public int getQuantity(){return quantity;} public void setQuantity(int v){quantity=v;}
    public String getColor(){return color==null?"":color;} public void setColor(String v){color=v;}
    public String getSize(){return size==null?"":size;} public void setSize(String v){size=v;}
    public double getUnitPrice(){return unitPrice;} public void setUnitPrice(double v){unitPrice=v;}
    
    // ... 你原本已有的其他欄位 (id, orderId, productId 等) ...

    // ➕ 請在類別內補上這兩個欄位
    private String productName;
    private double subtotal;

    // ➕ 補上對應的 Getter 與 Setter
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}
