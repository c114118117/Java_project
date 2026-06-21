package data_type;
public class Product {
    private String productId, category, name, imgUrl, description, colors, sizes;
    private int price;
    public Product(String productId,String category,String name,int price,String imgUrl,String description){
        this.productId=productId; this.category=category; this.name=name;
        this.price=price; this.imgUrl=imgUrl; this.description=description;
        this.colors=""; this.sizes="";
    }
    public Product(){}
    public String getProductId(){return productId;} public void setProductId(String v){productId=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getDescription(){return description==null?"":description;} public void setDescription(String v){description=v;}
    public int getPrice(){return price;} public void setPrice(int v){price=v;}
    public String getImgUrl(){return imgUrl;} public void setImgUrl(String v){imgUrl=v;}
    public String getColors(){return colors==null?"":colors;} public void setColors(String v){colors=v==null?"":v;}
    public String getSizes(){return sizes==null?"":sizes;} public void setSizes(String v){sizes=v==null?"":v;}
    public String[] getColorArray(){
        if(colors==null||colors.trim().isEmpty()) return new String[0];
        return colors.split(",");
    }
    public String[] getSizeArray(){
        if(sizes==null||sizes.trim().isEmpty()) return new String[0];
        return sizes.split(",");
    }
    @Override public String toString(){return "Product["+productId+","+name+","+price+"]";}
}
