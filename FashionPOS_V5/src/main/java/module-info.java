module fashionpos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    opens app_main to javafx.graphics;
    opens app_order_entry_system to javafx.graphics;
    opens app_product_maintenance to javafx.graphics;
    opens auth to javafx.graphics;
    opens data_type to javafx.base;
    opens db to javafx.base;
}
