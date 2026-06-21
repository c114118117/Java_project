package app_main;

import app_order_entry_system.AppOrderEntry;
import app_order_entry_system.SizeChartPane;
import app_product_maintenance.*;
import data_type.Employee;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

/**
 * 員工後台主畫面（依 role 控制可見選單）
 * role: admin -> 全功能
 * role: data_maintainer -> 商品維護 + 會員管理 + 報表
 * role: order_entry -> 點單系統
 */
public class StaffDashboard extends BorderPane {

    private final Employee employee;
    private final Runnable onLogout;
    private final StackPane contentArea = new StackPane();
    private VBox sidebar;

    public StaffDashboard(Employee employee, Runnable onLogout) {
        this.employee = employee;
        this.onLogout = onLogout;
        buildLayout();
    }

    private void buildLayout() {
        // ── TopBar ──
        HBox topBar = new HBox();
        topBar.setStyle("-fx-background-color:#ffffff; -fx-border-color:#ddd; -fx-border-width:0 0 1 0;");
        topBar.setPadding(new Insets(10,15,10,15)); 
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button toggleBtn = new Button("\u2630");
        toggleBtn.setStyle("-fx-background-color:transparent; -fx-font-size:22px; -fx-cursor:hand; -fx-text-fill:#333;");

        Label headerTitle = new Label("  \uD83D\uDC57 時尚服裝店 POS 後台");
        headerTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        headerTitle.setTextFill(Color.web("#c0392b"));

        Region spacer = new Region(); 
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label(employee.getUsername() + " (" + roleDisplayName() + ")");
        userLabel.setStyle("-fx-text-fill:#666; -fx-font-size:13px;");

        Button logoutBtn = new Button("\uD83D\uDEAA 登出");
        logoutBtn.setStyle("-fx-background-color:#e74c3c; -fx-text-fill:white; -fx-font-size:13px; -fx-padding:6 14; -fx-background-radius:6; -fx-cursor:hand;");
        logoutBtn.setOnAction(e -> onLogout.run());

        // 🛠️ 關鍵修正：建立一個專門放右側狀態的 HBox，並設定元件間距 (Spacing) 為 15
        HBox userInfoBox = new HBox(15);
        userInfoBox.setAlignment(Pos.CENTER_RIGHT); // 置中靠右對齊
        userInfoBox.getChildren().addAll(userLabel, logoutBtn);

        // ✅ 將剛剛組合好的 userInfoBox 放進 topBar 中
        topBar.getChildren().addAll(toggleBtn, headerTitle, spacer, userInfoBox);

        // ── Sidebar ──
        sidebar = new VBox();
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color:#1e1e2e;");
        Label menuTitle = new Label("選單 MENU");
        menuTitle.setStyle("-fx-text-fill:#aaa; -fx-font-size:12px; -fx-font-weight:bold; -fx-padding:20 20 8 20;");
        sidebar.getChildren().add(menuTitle);

        toggleBtn.setOnAction(e -> {
            sidebar.setVisible(!sidebar.isVisible());
            sidebar.setManaged(!sidebar.isManaged());
        });

        contentArea.setStyle("-fx-background-color:#f5f5f5;");

        // ── 依角色建立選單 ──
        Button firstBtn = null;
        if (employee.isAdmin() || "order_entry".equals(employee.getRole())) {
            Button btn = navButton("\uD83D\uDED2  點單系統");
            btn.setOnAction(e -> { setActive(btn); switchView(new AppOrderEntry().getRootPane()); });
            sidebar.getChildren().add(btn);
            if (firstBtn == null) firstBtn = btn;
        }
        if (employee.isDataMaintainer()) {
            Button btn = navButton("\uD83D\uDCE6  商品管理");
            btn.setOnAction(e -> { setActive(btn); switchView(new AppProductMaintenance()); });
            sidebar.getChildren().add(btn);
            if (firstBtn == null) firstBtn = btn;

            Button btnCust = navButton("\uD83D\uDC64  會員管理");
            btnCust.setOnAction(e -> { setActive(btnCust); switchView(new CustomerManagePane()); });
            sidebar.getChildren().add(btnCust);

            Button btnReport = navButton("\uD83D\uDCCA  營業報表");
            btnReport.setOnAction(e -> { setActive(btnReport); switchView(new ReportPane()); });
            sidebar.getChildren().add(btnReport);
        }
        if (employee.isAdmin()) {
            Button btnEmp = navButton("\uD83D\uDC68\u200D\uD83D\uDCBC  員工管理");
            btnEmp.setOnAction(e -> { setActive(btnEmp); switchView(new EmployeeManagePane()); });
            sidebar.getChildren().add(btnEmp);
        }
        Button btnSize = navButton("\uD83D\uDCCF  尺寸對照表");
        btnSize.setOnAction(e -> { setActive(btnSize); ScrollPane sp=new ScrollPane(new SizeChartPane()); sp.setFitToWidth(true); switchView(sp); });
        sidebar.getChildren().add(btnSize);

        setTop(topBar); setLeft(sidebar); setCenter(contentArea);
        if (firstBtn != null) firstBtn.fire();
    }

    private String roleDisplayName() {
        return switch(employee.getRole()){case "admin"->"最高管理員";case "data_maintainer"->"商品維護員";case "order_entry"->"點單人員";default->employee.getRole();};
    }

    private Button navButton(String text) {
        Button btn = new Button(text); btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color:transparent; -fx-text-fill:#ccc; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20;");
        btn.setOnMouseEntered(e -> { if (!btn.getStyleClass().contains("active")) btn.setStyle("-fx-background-color:#2e2e42; -fx-text-fill:#fff; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20;"); });
        btn.setOnMouseExited(e -> { if (!btn.getStyleClass().contains("active")) btn.setStyle("-fx-background-color:transparent; -fx-text-fill:#ccc; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20;"); });
        return btn;
    }

    private void setActive(Button activeBtn) {
        for (Node n : sidebar.getChildren()) {
            if (n instanceof Button) { Button b=(Button)n; b.getStyleClass().remove("active"); b.setStyle("-fx-background-color:transparent; -fx-text-fill:#ccc; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20;"); }
        }
        activeBtn.getStyleClass().add("active");
        activeBtn.setStyle("-fx-background-color:#c0392b; -fx-text-fill:#fff; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20;");
    }

    private void switchView(Node node) { contentArea.getChildren().setAll(node); }
}