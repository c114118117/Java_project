package app_product_maintenance;

import data_type.Employee;
import db.EmployeeDAO;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;
import javafx.scene.layout.*;

public class EmployeeManagePane extends VBox {
    private final EmployeeDAO dao = new EmployeeDAO();
    private final ObservableList<Employee> list = FXCollections.observableArrayList(dao.getAllEmployees());
    private final Label statusLabel = new Label("狀態：就緒");
    private TableView<Employee> table;

    // 欄位元件宣告
    private TextField tfEmpId, tfDept, tfUser, tfPw, tfRole;

    public EmployeeManagePane() {
        setSpacing(12); 
        setPadding(new Insets(16)); 
        setStyle("-fx-background-color:#f9f9f9; -fx-font-family: 'Microsoft JhengHei';");
        
        table = initTable();
        getChildren().addAll(createToolbar(), table, statusLabel);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    @SuppressWarnings("unchecked")
    private TableView<Employee> initTable() {
        TableView<Employee> t = new TableView<>(); t.setEditable(true);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Employee,String> colId   = col("員工ID (不可改)","id"); colId.setPrefWidth(90);
        TableColumn<Employee,String> colDept = col("部門","department"); colDept.setPrefWidth(90);
        TableColumn<Employee,String> colUser = col("帳號","username"); colUser.setPrefWidth(110);
        TableColumn<Employee,String> colRole = col("角色","role"); colRole.setPrefWidth(130);
        
        colDept.setOnEditCommit(e -> {
            Employee emp = e.getRowValue(); emp.setDepartment(e.getNewValue());
            updateEmployeeToDB(emp);
        });
        colUser.setOnEditCommit(e -> {
            Employee emp = e.getRowValue(); emp.setUsername(e.getNewValue());
            updateEmployeeToDB(emp);
        });
        colRole.setOnEditCommit(e -> {
            Employee emp = e.getRowValue(); emp.setRole(e.getNewValue());
            updateEmployeeToDB(emp);
        });
        
        t.getColumns().addAll(colId, colDept, colUser, colRole);
        t.setItems(list); 
        return t;
    }

    private TableColumn<Employee,String> col(String title, String prop) {
        TableColumn<Employee,String> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop)); 
        c.setCellFactory(TextFieldTableCell.forTableColumn()); 
        return c;
    }

    private HBox createToolbar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(5, 0, 5, 0));

        // 💡 優化：將 ID 輸入框設定為「自動計算、唯讀灰色外觀」，這樣使用者完全不需要手動猜下一個 ID 是多少
        tfEmpId = new TextField(dao.getNextEmployeeId()); 
        tfEmpId.setEditable(false); 
        tfEmpId.setPrefWidth(80);
        tfEmpId.setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: #555;"); 

        tfDept = new TextField(); tfDept.setPromptText("部門"); tfDept.setPrefWidth(80);
        tfUser = new TextField(); tfUser.setPromptText("帳號"); tfUser.setPrefWidth(90);
        tfPw = new PasswordField(); tfPw.setPromptText("密碼"); tfPw.setPrefWidth(90);
        tfRole = new TextField(); tfRole.setPromptText("角色 (管理員/店員)"); tfRole.setPrefWidth(120);

        Button btnAdd = new Button("➕ 新增員工");
        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        
        btnAdd.setOnAction(e -> {
            String id = tfEmpId.getText().trim();
            String dept = tfDept.getText().trim();
            String user = tfUser.getText().trim();
            String pw = tfPw.getText();
            String role = tfRole.getText().trim();

            // 修正檢驗條件：既然 ID 是系統自動帶入，必填項只需檢査帳號與密碼
            if (user.isEmpty() || pw.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "提示", "帳號與密碼為必填項目！");
                statusLabel.setText("錯誤：帳號與密碼為必填項目！");
                return;
            }

            Employee emp = new Employee();
            emp.setId(id); 
            emp.setDepartment(dept);
            emp.setUsername(user); 
            emp.setPassword(pw); 
            emp.setRole(role);

            if (dao.insert(emp)) {
                showAlert(Alert.AlertType.INFORMATION, "成功", "已成功新增員工：" + user);
                statusLabel.setText("成功：成功新增員工 " + user);
                
                // 新增成功後清空輸入欄位，並「重新加載」下一個沒人用的新 ID（例如自動跳轉為 emp004）
                tfDept.clear(); tfUser.clear(); tfPw.clear(); tfRole.clear();
                list.setAll(dao.getAllEmployees()); 
                tfEmpId.setText(dao.getNextEmployeeId()); 
            } else {
                showAlert(Alert.AlertType.ERROR, "錯誤", "新增員工失敗，請查看後台 IDE 控制台詳細錯誤原因。");
                statusLabel.setText("錯誤：新增員工失敗。");
            }
        });

        Button btnDel = new Button("🗑️ 刪除選定");
        btnDel.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        
        btnDel.setOnAction(e -> {
            Employee selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "提示", "請先在下方表格內選取欲刪除的員工列！");
                statusLabel.setText("提示：請先在下方表格內選取欲刪除的員工列！");
                return;
            }
            
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "確定要刪除員工 [" + selected.getUsername() + "] 嗎？", ButtonType.YES, ButtonType.NO);
            confirm.setTitle("確認刪除");
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                if (dao.delete(selected.getId())) {
                    showAlert(Alert.AlertType.INFORMATION, "成功", "員工已成功刪除！");
                    list.remove(selected);
                    statusLabel.setText("成功：已將員工 " + selected.getUsername() + " 自資料庫移除。");
                    tfEmpId.setText(dao.getNextEmployeeId()); // 刪除資料後更新預期新 ID
                } else {
                    showAlert(Alert.AlertType.ERROR, "錯誤", "資料庫拒絕刪除該員工。");
                    statusLabel.setText("錯誤：資料庫拒絕刪除該員工。");
                }
            }
        });

        bar.getChildren().addAll(
            new Label("ID:"), tfEmpId, 
            new Label("部門:"), tfDept, 
            new Label("帳號:"), tfUser, 
            new Label("密碼:"), tfPw, 
            new Label("角色:"), tfRole, 
            btnAdd, btnDel
        );
        return bar;
    }

    private void updateEmployeeToDB(Employee emp) {
        if (dao.update(emp)) {
            statusLabel.setText("更新成功：員工 " + emp.getUsername() + " 數據已同步至雲端。");
        } else {
            statusLabel.setText("更新失敗：資料庫拒絕寫入。");
            list.setAll(dao.getAllEmployees()); 
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}