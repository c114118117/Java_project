package data_type;
public class OrderDetailEntry {
    private String id,name,color,size;
    private int price,quantity;
    public OrderDetailEntry(){}
    public OrderDetailEntry(String id,String name,int price,int quantity,String color,String size){
        this.id=id; this.name=name; this.price=price; this.quantity=quantity;
        this.color=color==null?"":color; this.size=size==null?"":size;
    }
    public OrderDetailEntry(String id,String name,int price,int quantity){
        this(id,name,price,quantity,"","");
    }
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public int getPrice(){return price;} public void setPrice(int v){price=v;}
    public int getQuantity(){return quantity;} public void setQuantity(int v){quantity=v;}
    public String getColor(){return color==null?"":color;} public void setColor(String v){color=v;}
    public String getSize(){return size==null?"":size;} public void setSize(String v){size=v;}
    public String getUniqueKey(){return id+"|"+color+"|"+size;}
}
