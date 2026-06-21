package data_type;
public class Customer {
    private String customerId,name,account,password,phone,address;
    public Customer(){}
    public Customer(String customerId,String name,String account,String password,String phone,String address){
        this.customerId=customerId; this.name=name; this.account=account;
        this.password=password; this.phone=phone; this.address=address;
    }
    public String getCustomerId(){return customerId;} public void setCustomerId(String v){customerId=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getAccount(){return account;} public void setAccount(String v){account=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public String getPhone(){return phone==null?"":phone;} public void setPhone(String v){phone=v;}
    public String getAddress(){return address==null?"":address;} public void setAddress(String v){address=v;}
    @Override public String toString(){return "Customer["+customerId+","+name+"]";}
}
