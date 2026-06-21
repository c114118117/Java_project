package data_type;
public class Employee {
    private String id,department,username,password,role;
    public Employee(){}
    public Employee(String id,String department,String username,String password,String role){
        this.id=id; this.department=department; this.username=username;
        this.password=password; this.role=role;
    }
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public String getRole(){return role;} public void setRole(String v){role=v;}
    public boolean isAdmin(){return "admin".equals(role);}
    public boolean isDataMaintainer(){return "data_maintainer".equals(role)||"admin".equals(role);}
    @Override public String toString(){return "Employee["+id+","+username+","+role+"]";}
}
