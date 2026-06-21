package app_order_entry_system;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import data_type.*;
import db.CustomerDAO; // 💡 引入剛剛新增方法的 CustomerDAO
import db.OrderDAO;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;
import javafx.scene.layout.*;
import javafx.util.converter.IntegerStringConverter;

public class OrderPane extends VBox {
    private final ObservableList<OrderDetailEntry> orderCart = FXCollections.observableArrayList();
    private final TableView<OrderDetailEntry> table = new TableView<>();
    private final Label totalLabel = new Label("總金額：$0");
    private final OrderDAO orderDAO = new OrderDAO();
    private final CustomerDAO customerDAO = new CustomerDAO(); // 💡 初始化 CustomerDAO
    
    // ── ✨ 核心修正一：移除寫死的常數，改為動態管理 ──
    private String currentCustomerId = "";
    private ComboBox<String> cmbCustIdInput; // ✨ 將原先的 TextField 改為 ComboBox 下拉選單

    public OrderPane() { 
        this("GUEST"); // 預設如果沒有帶入，則視為現場散客
    }
    
    public OrderPane(String customerId) {
        this.currentCustomerId = (customerId == null || customerId.isEmpty()) ? "GUEST" : customerId;
        setSpacing(8); 
        setPadding(new Insets(10, 0, 0, 0));
        
        initTopBar();   // ✨ 核心修正二：新增上方顧客設定工具列（已更換為下拉選單）
        initTable(); 
        initBottom();
    }

    public void setCustomerId(String id) { 
        if (id != null && !id.trim().isEmpty()) {
            this.currentCustomerId = id; 
            if (cmbCustIdInput != null) {
                // 如果有名單符合就選取，若無則直接設定顯示文字
                cmbCustIdInput.setValue(id);
            }
        }
    }

    // ── ✨ 核心修正三：頂部控制列改為下拉選單，並自資料庫載入會員名單 ──
    private void initTopBar() {
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(5, 10, 5, 10));
        topBar.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 4; -fx-background-radius: 4;");

        Label lblCustTitle = new Label("👤 當前結帳顧客 ID：");
        lblCustTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #444;");

        // ✨ 建立下拉選單，並開啟手動輸入/關鍵字搜尋防呆 (Editable)
        cmbCustIdInput = new ComboBox<>();
        cmbCustIdInput.setPromptText("選擇或手打 ID (散客請留 GUEST)");
        cmbCustIdInput.setPrefWidth(240); // 稍微加寬以容納 ID 與姓名
        cmbCustIdInput.setEditable(true);
        cmbCustIdInput.setStyle("-fx-background-radius: 4;");
        
        // ✨ 調用新方法撈取資料庫會員，並加入下拉清單中
        try {
            ObservableList<Customer> customerList = customerDAO.getAllCustomersForFX();
            for (Customer c : customerList) {
                cmbCustIdInput.getItems().add(c.getCustomerId() + " (" + c.getName() + ")");
            }
        } catch (Exception e) {
            System.out.println("加載點單會員名單失敗: " + e.getMessage());
        }

        // 設定初始預設選取文字
        cmbCustIdInput.setValue(currentCustomerId);
        
        // 當選單數值被變更或選擇時，動態同步更新內部變數
        cmbCustIdInput.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                String val = newVal.trim();
                // 如果是帶有命名的格式化項目，切開只拿前面的純 ID
                if (val.contains(" (")) {
                    currentCustomerId = val.split(" \\(")[0].trim();
                } else {
                    currentCustomerId = val;
                }
            } else {
                currentCustomerId = "GUEST";
            }
        });

        Label lblHint = new Label("💡 提示：下拉可選擇完整會員，亦可維持 GUEST 直接結帳。");
        lblHint.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

        topBar.getChildren().addAll(lblCustTitle, cmbCustIdInput, lblHint);
        getChildren().add(topBar);
    }

    @SuppressWarnings("unchecked")
    private void initTable() {
        table.setEditable(true);
        table.setPrefHeight(300); 
        table.setMinHeight(240);

        TableColumn<OrderDetailEntry, String> colName = new TableColumn<>("品名");
        colName.setCellValueFactory(new PropertyValueFactory<>("name")); 
        colName.setMinWidth(260);

        TableColumn<OrderDetailEntry, Integer> colPrice = new TableColumn<>("單價");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price")); 
        colPrice.setPrefWidth(70);

        TableColumn<OrderDetailEntry, Integer> colQty = new TableColumn<>("數量");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity")); 
        colQty.setPrefWidth(60);
        colQty.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colQty.setOnEditCommit(ev -> {
            OrderDetailEntry t = ev.getTableView().getItems().get(ev.getTablePosition().getRow());
            t.setQuantity(ev.getNewValue()); 
            refreshTotal();
        });

        TableColumn<OrderDetailEntry, Integer> colSub = new TableColumn<>("小計"); 
        colSub.setPrefWidth(80);
        colSub.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getPrice() * cd.getValue().getQuantity()).asObject());

        table.setItems(orderCart);
        table.getColumns().addAll(colName, colPrice, colQty, colSub);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        getChildren().add(table);
    }

    private void initBottom() {
        totalLabel.setStyle("-fx-font-size:16px; -fx-font-weight:bold; -fx-text-fill:#c0392b;");
        
        Button btnDel = new Button("🗑️  刪除");
        btnDel.setStyle("-fx-background-color:#e74c3c; -fx-text-fill:white; -fx-font-size:13px; -fx-padding:8 20; -fx-background-radius:6; -fx-cursor:hand;");
        btnDel.setOnAction(e -> {
            OrderDetailEntry sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) { 
                orderCart.remove(sel); 
                refreshTotal(); 
            }
        });
        
        Button btnCheckout = new Button("💳  結 帳");
        btnCheckout.setStyle("-fx-background-color:#c0392b; -fx-text-fill:white; -fx-font-size:14px; -fx-font-weight:bold; -fx-padding:8 28; -fx-background-radius:6; -fx-cursor:hand;");
        btnCheckout.setOnAction(e -> {
            if (orderCart.isEmpty()) { 
                showAlert("⚠️ 購物車是空的，請先加入商品。"); 
                return; 
            }
            
            // ✨ 確保結帳那一刻抓取的是選單內當前最新文字，並完美切出純 ID
            if (cmbCustIdInput != null && cmbCustIdInput.getValue() != null) {
                String val = cmbCustIdInput.getValue().trim();
                if (val.contains(" (")) {
                    currentCustomerId = val.split(" \\(")[0].trim();
                } else {
                    currentCustomerId = val;
                }
            }
            if (currentCustomerId.isEmpty()) {
                currentCustomerId = "GUEST"; // 留空防呆機制
            }

            double total = calcTotal();
            boolean ok = saveOrder(total);
            orderCart.clear(); 
            refreshTotal();
            
            showAlert(ok ? "✅ 結帳完成！\n金額：$" + Math.round(total) + "\n訂單已成功綁定顧客 [" + currentCustomerId + "] 並儲存。"
                         : "❌ 結帳完成！\n金額：$" + Math.round(total) + "\n（訂單儲存失敗，請檢查資料庫關聯）");
        });
        
        HBox row = new HBox(20); 
        row.setAlignment(Pos.CENTER_LEFT); 
        row.setPadding(new Insets(6, 0, 0, 0));
        Region spacer = new Region(); 
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        row.getChildren().addAll(totalLabel, spacer, btnDel, btnCheckout);
        getChildren().add(row);
    }

    private double calcTotal() {
        double t = 0; 
        for (OrderDetailEntry od : orderCart) {
            t += (double) od.getPrice() * od.getQuantity();
        } 
        return t;
    }
    
    private void refreshTotal() { 
        table.refresh(); 
        totalLabel.setText("總金額：$" + Math.round(calcTotal())); 
    }
    
    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); 
        a.setTitle("系統通知"); 
        a.setHeaderText(null); 
        a.setContentText(msg); 
        a.showAndWait();
    }

    public void addToCart(Product product, String color, String size) {
        String key = product.getProductId() + "|" + color + "|" + size;
        for (OrderDetailEntry item : orderCart) {
            if (item.getUniqueKey().equals(key)) { 
                item.setQuantity(item.getQuantity() + 1); 
                refreshTotal(); 
                return; 
            }
        }
        String displayName = product.getName();
        if (!color.isEmpty() || !size.isEmpty()) {
            displayName += " (" + color + (!color.isEmpty() && !size.isEmpty() ? "/" : "") + size + ")";
        }
        orderCart.add(new OrderDetailEntry(product.getProductId(), displayName, product.getPrice(), 1, color, size));
        refreshTotal();
    }
    
    public void addToCart(Product product) { 
        addToCart(product, "", ""); 
    }

    private boolean saveOrder(double total) {
        try {
            String orderId = "ord-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            SaleOrder so = new SaleOrder(); 
            so.setOrderId(orderId); 
            so.setOrderDate(LocalDateTime.now());
            so.setTotalAmount(total); 
            
            // 💡 核心注入點：此處將會帶入動態抓取到的最新 customerId 寫入資料庫
            so.setCustomerId(currentCustomerId); 
            so.setStatus("已完成");
            
            boolean ok = orderDAO.insertSaleOrder(so);
            if (ok) {
                for (OrderDetailEntry item : orderCart) {
                    OrderDetail d = new OrderDetail(orderId, item.getId(), item.getQuantity(), item.getColor(), item.getSize(), item.getPrice());
                    orderDAO.insertOrderDetail(d);
                }
            }
            return ok;
        } catch (Exception e) { 
            System.err.println("saveOrder error: " + e.getMessage()); 
            return false; 
        }
    }
}