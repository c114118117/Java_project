package app_product_maintenance;

import data_type.Customer;
import db.CustomerDAO;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;
import javafx.scene.layout.*;

/**
 * 會員管理後台：提供搜尋、新增(連動註冊)、刪除及更新功能
 */
public class CustomerManagePane extends VBox {
    private final CustomerDAO dao = new CustomerDAO();
    private final ObservableList<Customer> list = FXCollections.observableArrayList(dao.getAllCustomers());
    private final Label statusLabel = new Label("狀態：就緒");
    private TableView<Customer> table;

    // 用於新增會員的文字欄位
    private TextField tfName, tfAcc, tfPw, tfPhone, tfAddr;

    public CustomerManagePane() {
        setSpacing(12); 
        setPadding(new Insets(16)); 
        setStyle("-fx-background-color:#f9f9f9; -fx-font-family: 'Microsoft JhengHei';");
        
        table = initTable();
        
        // 頂部結合「新增表單 + 更新/刪除按鈕」的工具列
        getChildren().addAll(createToolbar(), table, statusLabel);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    @SuppressWarnings("unchecked")
    private TableView<Customer> initTable() {
        TableView<Customer> t = new TableView<>(); t.setEditable(true);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Customer,String> colId   = col("會員ID","customerId"); colId.setPrefWidth(100);
        TableColumn<Customer,String> colName = col("姓名","name"); colName.setPrefWidth(100);
        TableColumn<Customer,String> colAcc  = col("帳號","account"); colAcc.setPrefWidth(110);
        TableColumn<Customer,String> colPhone= col("電話","phone"); colPhone.setPrefWidth(120);
        TableColumn<Customer,String> colAddr = col("地址","address"); colAddr.setPrefWidth(220);

        setHandler(colName,"name"); setHandler(colPhone,"phone"); setHandler(colAddr,"address");
        t.getColumns().addAll(colId,colName,colAcc,colPhone,colAddr);
        t.setItems(list); return t;
    }

    private TableColumn<Customer,String> col(String title, String prop) {
        TableColumn<Customer,String> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setCellFactory(TextFieldTableCell.forTableColumn()); return c;
    }

    private void setHandler(TableColumn<Customer,String> col, String prop) {
        col.setOnEditCommit(ev -> { 
            Customer c = ev.getRowValue(); 
            switch(prop){
                case "name": c.setName(ev.getNewValue()); break;
                case "phone": c.setPhone(ev.getNewValue()); break;
                case "address": c.setAddress(ev.getNewValue()); break;
            } 
            // 💡 核心修正：雙擊修改完欄位按 Enter 時，主動同步回 SQL 資料庫
            if (dao.update(c)) {
                statusLabel.setText("已即時同步更新會員資料庫變更。");
            } else {
                statusLabel.setText("更新失敗：資料庫同步出錯。");
                list.setAll(dao.getAllCustomers());
            }
        });
    }

    /**
     * 🔥 核心修正：功能全面重組改為「新增、刪除、更新」的一體化工具列
     */
    private VBox createToolbar() {
        VBox mainToolbar = new VBox(10);
        mainToolbar.setStyle("-fx-background-color: #f0f0f0; -fx-padding: 12; -fx-background-radius: 6; -fx-border-color: #ddd; -fx-border-radius: 6;");

        // ── 1. 新增會員輸入欄位區 (連動前台註冊所需之完整核心欄位) ──
        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(8); inputGrid.setVgap(6);

        tfName = new TextField(); tfName.setPromptText("姓名 (必填)"); tfName.setPrefWidth(100);
        tfAcc = new TextField(); tfAcc.setPromptText("帳號 (必填)"); tfAcc.setPrefWidth(110);
        tfPw = new PasswordField(); tfPw.setPromptText("初始密碼 (必填)"); tfPw.setPrefWidth(110);
        tfPhone = new TextField(); tfPhone.setPromptText("電話"); tfPhone.setPrefWidth(120);
        tfAddr = new TextField(); tfAddr.setPromptText("通訊地址"); tfAddr.setPrefWidth(180);

        inputGrid.add(new Label("姓名:"), 0, 0); inputGrid.add(tfName, 1, 0);
        inputGrid.add(new Label("帳號:"), 2, 0); inputGrid.add(tfAcc, 3, 0);
        inputGrid.add(new Label("密碼:"), 4, 0); inputGrid.add(tfPw, 5, 0);
        inputGrid.add(new Label("電話:"), 0, 1); inputGrid.add(tfPhone, 1, 1);
        inputGrid.add(new Label("地址:"), 2, 1); inputGrid.add(tfAddr, 3, 1, 3, 1); // 跨欄延伸

        // ── 2. 三大動作功能按鈕 ──
        HBox actionBox = new HBox(12);
        actionBox.setAlignment(Pos.CENTER_LEFT);

        Button btnAdd = new Button("➕ 新增會員"); styleBtn(btnAdd, "#27ae60");
        Button btnUpdate = new Button("🔄 更新會員資料"); styleBtn(btnUpdate, "#3498db");
        Button btnDelete = new Button("❌ 刪除會員"); styleBtn(btnDelete, "#e74c3c");
        Button btnRefresh = new Button("🔄 重新整理表格"); styleBtn(btnRefresh, "#7f8c8d");

        // 動作 1：新增會員
        btnAdd.setOnAction(e -> {
            String name = tfName.getText().trim();
            String acc = tfAcc.getText().trim();
            String pw = tfPw.getText();

            if(name.isEmpty() || acc.isEmpty() || pw.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "提示", "必須填寫姓名、帳號與密碼！");
                statusLabel.setText("錯誤：必須填寫姓名、帳號與密碼！");
                return;
            }

            Customer newCustomer = new Customer();
            newCustomer.setName(name);
            newCustomer.setAccount(acc); 
            newCustomer.setPassword(pw);
            newCustomer.setPhone(tfPhone.getText().trim());
            newCustomer.setAddress(tfAddr.getText().trim());

            try {
                // 💡 關鍵漏洞修正：這裡原本錯呼叫為 dao.update()，現修正為正確的 dao.insert() 或是底層新增方法
                // 如果底層 DAO 新增會員的方法叫作 insertCustomer()，請自行在此微調方法名：
                boolean ok = dao.insert(newCustomer); 
                
                if (ok) {
                    showAlert(Alert.AlertType.INFORMATION, "成功", "新增會員成功！");
                    statusLabel.setText("成功於後台新增會員: " + name);
                    clearFields();
                    list.setAll(dao.getAllCustomers()); // 全自動從 DB 重新撈取並強制同步呈現在表格上！
                } else {
                    showAlert(Alert.AlertType.ERROR, "失敗", "新增會員失敗，可能帳號重複。");
                    statusLabel.setText("資料庫寫入失敗。");
                }
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "錯誤", "呼叫資料庫方法異常：" + ex.getMessage());
            }
        });

        // 動作 2：更新會員資料 (同步表格內選中該列後的變更)
        btnUpdate.setOnAction(e -> {
            Customer c = table.getSelectionModel().getSelectedItem();
            if (c != null) {
                boolean ok = dao.update(c); 
                if (ok) {
                    showAlert(Alert.AlertType.INFORMATION, "成功", "會員 [" + c.getName() + "] 資料更新成功！");
                    statusLabel.setText("已成功將資料庫變更更新: " + c.getName());
                    list.setAll(dao.getAllCustomers()); // 自動同步
                } else {
                    showAlert(Alert.AlertType.ERROR, "失敗", "資料庫拒绝修改變更。");
                    statusLabel.setText("更新失敗");
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "提示", "請先從下方表格點選一位會員再點更新！");
                statusLabel.setText("提示：請先從下方表格點選一位會員再點更新！");
            }
        });

        // 動作 3：刪除會員
        btnDelete.setOnAction(e -> {
            Customer c = table.getSelectionModel().getSelectedItem();
            if (c != null) {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION);
                a.setTitle("確認刪除會員");
                a.setHeaderText(null);
                a.setContentText("確定要將會員 [" + c.getName() + "] 從系統中刪除嗎？");
                a.showAndWait().ifPresent(r -> {
                    if (r == ButtonType.OK) {
                        boolean ok = dao.delete(c.getCustomerId());
                        if (ok) {
                            showAlert(Alert.AlertType.INFORMATION, "成功", "該會員已被完全移除。");
                            list.remove(c);
                            statusLabel.setText("已成功刪除會員: " + c.getName());
                        } else {
                            showAlert(Alert.AlertType.ERROR, "錯誤", "資料庫外鍵拒絕刪除該資料。");
                            statusLabel.setText("資料庫刪除失敗");
                        }
                    }
                });
            } else {
                showAlert(Alert.AlertType.WARNING, "提示", "請選取欲刪除的會員！");
                statusLabel.setText("提示：請選取欲刪除的會員！");
            }
        });

        btnRefresh.setOnAction(e -> { 
            list.setAll(dao.getAllCustomers()); 
            statusLabel.setText("已動態重新整理，全系統共 " + list.size() + " 筆會員"); 
        });

        actionBox.getChildren().addAll(btnAdd, btnUpdate, btnDelete, btnRefresh);
        mainToolbar.getChildren().addAll(inputGrid, actionBox);
        return mainToolbar;
    }

    private void clearFields() {
        tfName.clear(); tfAcc.clear(); tfPw.clear(); tfPhone.clear(); tfAddr.clear();
    }

    private void styleBtn(Button b, String bg) { 
        b.setStyle("-fx-background-color:" + bg + "; -fx-text-fill:white; -fx-font-size:13px; -fx-padding:7 16; -fx-background-radius:5; -fx-cursor:hand; -fx-font-weight:bold;"); 
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}