package app_main;

import app_order_entry_system.*;
import data_type.Customer;
import data_type.OrderDetail; 
import db.OrderDAO;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import java.util.List;

public class CustomerDashboard extends BorderPane {

    private final Customer customer;
    private final Runnable onLogout;
    private final StackPane contentArea = new StackPane();
    private VBox sidebar;

    public CustomerDashboard(Customer customer, Runnable onLogout) {
        this.customer = customer;
        this.onLogout = onLogout;
        buildLayout();
    }

    private void buildLayout() {
        HBox topBar = new HBox();
        topBar.setStyle("-fx-background-color:#ffffff; -fx-border-color:#ddd; -fx-border-width:0 0 1 0;");
        topBar.setPadding(new Insets(12, 20, 12, 20)); 
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button toggleBtn = new Button("\u2630");
        toggleBtn.setStyle("-fx-background-color:transparent; -fx-font-size:22px; -fx-cursor:hand; -fx-text-fill:#333;");

        Label headerTitle = new Label("  👗 時尚服裝專賣店");
        headerTitle.setFont(Font.font("Microsoft JhengHei", FontWeight.BOLD, 18));
        headerTitle.setTextFill(Color.web("#c0392b"));

        // 中間的主要大彈性分隔塊
        Region mainSpacer = new Region(); 
        HBox.setHgrow(mainSpacer, Priority.ALWAYS);

        Label userLabel = new Label("👋 歡迎光臨，" + customer.getName() + " 尊貴會員 ");
        userLabel.setStyle("-fx-text-fill:#444; -fx-font-size:14px; -fx-font-weight:bold; -fx-font-family: 'Microsoft JhengHei';");

        // 🔥 問題1修復：加強右側間隔，推開登出按鈕
        Region spacerRight = new Region();
        spacerRight.setPrefWidth(20);

        Button logoutBtn = new Button("🚪 安全登出");
        logoutBtn.setStyle("-fx-background-color:#e74c3c; -fx-text-fill:white; -fx-font-size:13px; -fx-padding:7 16; -fx-background-radius:6; -fx-cursor:hand; -fx-font-weight:bold; -fx-font-family: 'Microsoft JhengHei';");
        
        logoutBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("登出系統確認");
            alert.setHeaderText(null);
            alert.setContentText("確定要結束本次購物並返回登入主頁嗎？");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    onLogout.run();
                }
            });
        });

        topBar.getChildren().addAll(toggleBtn, headerTitle, mainSpacer, userLabel, spacerRight, logoutBtn);

        sidebar = new VBox();
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color:#1e1e2e;");
        Label menuTitle = new Label("選單 MENU");
        menuTitle.setStyle("-fx-text-fill:#aaa; -fx-font-size:12px; -fx-font-weight:bold; -fx-padding:20 20 8 20; -fx-font-family: 'Microsoft JhengHei';");
        sidebar.getChildren().add(menuTitle);

        toggleBtn.setOnAction(e -> { sidebar.setVisible(!sidebar.isVisible()); sidebar.setManaged(!sidebar.isManaged()); });

        contentArea.setStyle("-fx-background-color:#f5f5f5;");

        Button btnOrder = navButton("🛒  選購時尚商品");
        Button btnHistory = navButton("📋  我的購買紀錄");
        Button btnSize = navButton("📏  國際尺寸對照");

        btnOrder.setOnAction(e -> { setActive(btnOrder); switchView(new AppOrderEntry(customer.getCustomerId()).getRootPane()); });
        btnHistory.setOnAction(e -> { setActive(btnHistory); switchView(buildOrderHistoryView()); });
        btnSize.setOnAction(e -> { setActive(btnSize); ScrollPane sp=new ScrollPane(new SizeChartPane()); sp.setFitToWidth(true); switchView(sp); });

        sidebar.getChildren().addAll(btnOrder, btnHistory, btnSize);
        setTop(topBar); setLeft(sidebar); setCenter(contentArea);
        btnOrder.fire();
    }

    private Node buildOrderHistoryView() {
        OrderDAO orderDAO = new OrderDAO();
        var orders = orderDAO.getOrdersByCustomer(customer.getCustomerId());

        GridPane mainGrid = new GridPane();
        mainGrid.setPadding(new Insets(20));
        mainGrid.setHgap(20);
        mainGrid.setVgap(10);

        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(40);
        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(60);
        mainGrid.getColumnConstraints().addAll(col1, col2);

        VBox leftBox = new VBox(12);
        Label title = new Label("📋 歷史購物訂單紀錄");
        title.setFont(Font.font("Microsoft JhengHei", FontWeight.BOLD, 18)); 
        title.setTextFill(Color.web("#c0392b"));
        leftBox.getChildren().add(title);

        ScrollPane orderListScroll = new ScrollPane();
        VBox orderCardsContainer = new VBox(10);
        orderCardsContainer.setPadding(new Insets(5));
        orderListScroll.setContent(orderCardsContainer);
        orderListScroll.setFitToWidth(true);
        orderListScroll.setPrefHeight(550);
        leftBox.getChildren().add(orderListScroll);

        VBox rightBox = new VBox(12);
        Label detailTitle = new Label("📦 訂單商品明細 (請點選左側歷史訂單切換)");
        detailTitle.setFont(Font.font("Microsoft JhengHei", FontWeight.BOLD, 16));
        detailTitle.setTextFill(Color.web("#2c3e50"));
        
        TableView<OrderDetail> detailTable = new TableView<>();
        detailTable.setPrefHeight(550);
        detailTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<OrderDetail, String> colProductName = new TableColumn<>("商品名稱");
        colProductName.setCellValueFactory(new PropertyValueFactory<>("productName")); 
        colProductName.setPrefWidth(180);

        TableColumn<OrderDetail, Double> colPrice = new TableColumn<>("單價");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice")); // 修正：映射底層正確的屬性名 unitPrice
        colPrice.setPrefWidth(90);

        TableColumn<OrderDetail, Integer> colQty = new TableColumn<>("數量");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colQty.setPrefWidth(70);

        TableColumn<OrderDetail, Double> colSubtotal = new TableColumn<>("小計金額");
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colSubtotal.setPrefWidth(110);

        detailTable.getColumns().addAll(colProductName, colPrice, colQty, colSubtotal);
        rightBox.getChildren().addAll(detailTitle, detailTable);

        mainGrid.add(leftBox, 0, 0);
        mainGrid.add(rightBox, 1, 0);

        if (orders.isEmpty()) {
            orderCardsContainer.getChildren().add(new Label("目前您在小店內尚無任何購買清單。"));
            return mainGrid;
        }

        for (var so : orders) {
            VBox card = new VBox(6);
            card.setPadding(new Insets(14));
            card.setStyle("-fx-background-color:white; -fx-background-radius:8; -fx-border-color:#ddd; -fx-border-radius:8; -fx-cursor:hand; -fx-effect:dropshadow(gaussian,rgba(0,0,0,0.04),6,0,0,1);");
            
            Label orderId = new Label("訂單編號：" + so.getOrderId()); 
            orderId.setStyle("-fx-font-weight:bold; -fx-font-size:13px; -fx-font-family: 'Microsoft JhengHei';");
            Label date = new Label("交易時間：" + so.getOrderDate().toString().replace("T"," "));
            Label amount = new Label("結帳總計：$" + String.format("%,.0f", so.getTotalAmount())); 
            amount.setStyle("-fx-font-weight:bold; -fx-text-fill:#c0392b; -fx-font-size:14px;");
            Label status = new Label("物流狀態：" + so.getStatus());
            status.setStyle("-fx-text-fill:#34495e; -fx-font-weight:bold;");
            
            card.getChildren().addAll(orderId, date, amount, status);

            // 🔥 聯動大復活：點選卡片動態載入明細
            card.setOnMouseClicked(e -> {
                orderCardsContainer.getChildren().forEach(n -> n.setStyle("-fx-background-color:white; -fx-background-radius:8; -fx-border-color:#ddd; -fx-border-radius:8; -fx-cursor:hand;"));
                card.setStyle("-fx-background-color:#fff5f5; -fx-background-radius:8; -fx-border-color:#c0392b; -fx-border-radius:8; -fx-cursor:hand; -fx-border-width:1.5;");
                
                detailTitle.setText("📦 訂單編號 [" + so.getOrderId() + "] 的詳細清單如下：");
                
                // 調用修好的全新資料庫實作方法
                List<OrderDetail> details = orderDAO.getOrderDetailsByOrderId(so.getOrderId());
                detailTable.getItems().setAll(details);
            });

            orderCardsContainer.getChildren().add(card);
        }

        return mainGrid;
    }

    private Button navButton(String text) {
        Button btn = new Button(text); btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color:transparent; -fx-text-fill:#ccc; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20; -fx-font-family: 'Microsoft JhengHei';");
        btn.setOnMouseEntered(e -> { if (!btn.getStyleClass().contains("active")) btn.setStyle("-fx-background-color:#2e2e42; -fx-text-fill:#fff; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20; -fx-font-family: 'Microsoft JhengHei';"); });
        btn.setOnMouseExited(e -> { if (!btn.getStyleClass().contains("active")) btn.setStyle("-fx-background-color:transparent; -fx-text-fill:#ccc; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20; -fx-font-family: 'Microsoft JhengHei';"); });
        return btn;
    }
    
    private void setActive(Button active) {
        for (Node n : sidebar.getChildren()) { if (n instanceof Button){Button b=(Button)n; b.getStyleClass().remove("active"); b.setStyle("-fx-background-color:transparent; -fx-text-fill:#ccc; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20; -fx-font-family: 'Microsoft JhengHei';");} }
        active.getStyleClass().add("active"); active.setStyle("-fx-background-color:#c0392b; -fx-text-fill:#fff; -fx-font-size:14px; -fx-alignment:center-left; -fx-padding:13 20; -fx-font-family: 'Microsoft JhengHei';");
    }
    
    private void switchView(Node node) { contentArea.getChildren().setAll(node); }
}