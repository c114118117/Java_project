package app_order_entry_system;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class AppOrderEntry extends Application {
    private String customerId = "customer-101";

    public AppOrderEntry() {}
    public AppOrderEntry(String customerId) { this.customerId = customerId; }

    @Override
    public void start(Stage stage) {
        stage.setScene(new Scene(getRootPane()));
        stage.setTitle("時尚服裝店 - 點單系統");
        stage.show();
    }

    public BorderPane getRootPane() {
        BorderPane root = new BorderPane(); root.setPadding(new Insets(14));
        ProductMenuPane menuPane = new ProductMenuPane();
        OrderPane orderPane = new OrderPane(customerId);
        menuPane.setOrderPane(orderPane);
        root.setCenter(menuPane); root.setBottom(orderPane);
        BorderPane.setMargin(orderPane, new Insets(12,0,0,0));
        return root;
    }

    public static void main(String[] args) { launch(args); }
}
