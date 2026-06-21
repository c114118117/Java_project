package app_main;

import app_main.LoginPane;
import data_type.Customer;
import data_type.Employee;
import db.CustomerDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * 主程式入口：
 * 1. 顯示登入畫面
 * 2. 會員登入 -> CustomerDashboard（選購商品、我的訂單、尺寸表）
 * 3. 員工登入 -> StaffDashboard  （依角色：商品管理/會員管理/報表/員工管理/點單）
 */
public class AppPosMain extends Application {

    private Stage primaryStage;
    private final CustomerDAO customerDAO = new CustomerDAO(); // 引入資料庫存取物件

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("\uD83D\uDC57 時尚服裝店 POS 系統");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        showLoginScreen();
        stage.show();
    }

    private void showLoginScreen() {
        LoginPane loginPane = new LoginPane();
        
        // 這裡維持乾淨的方法參照 (Method Reference) 寫法
        loginPane.setOnCustomerLogin(this::showCustomerDashboard);
        loginPane.setOnEmployeeLogin(this::showStaffDashboard);
        
        // 將登入畫面的註冊點擊事件，串接給彈出註冊視窗的方法
        loginPane.setOnRegister(this::showRegisterWindow);
        
        Scene scene = new Scene(loginPane, 980, 680);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    // ── ✨ 獨立註冊彈窗：舒適留白、按鈕上提不切邊 ✨ ──
    private void showRegisterWindow() {
        Stage regStage = new Stage();
        regStage.initModality(Modality.APPLICATION_MODAL); // 鎖定底層視窗
        regStage.setTitle("🎁 尊榮會員獨立註冊中心");
        regStage.setResizable(false);

        // 🤍 將內部元件垂直間距微調為 12，給底部按鈕更多往上提的空間
        VBox root = new VBox(12);
        root.setPadding(new Insets(25, 30, 25, 30));
        root.setAlignment(Pos.CENTER_LEFT);
        
        // 背景維持舒適純白底
        root.setStyle("-fx-background-color: #ffffff; -fx-font-family: 'Microsoft JhengHei';");

        Label lblTitle = new Label("歡迎加入時尚服裝店會員");
        // 使用指定的質感磚紅 (#bd3b29)
        lblTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #bd3b29;");
        root.getChildren().add(lblTitle);

        // 表單欄位
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10); // 微調格子垂直間距

        TextField tfName = new TextField(); tfName.setPromptText("例如：王小明");
        TextField tfAccount = new TextField(); tfAccount.setPromptText("英文字母或數字");
        PasswordField tfPassword = new PasswordField(); tfPassword.setPromptText("設定您的登入密碼");
        TextField tfPhone = new TextField(); tfPhone.setPromptText("例如：0912345678");
        TextField tfAddress = new TextField(); tfAddress.setPromptText("例如：高雄市三民區...");

        // 欄位輸入框樣式
        String textFieldStyle = "-fx-padding: 8; -fx-background-color: #ffffff; -fx-border-color: #cccccc; -fx-border-radius: 4; -fx-background-radius: 4; -fx-faint-focus-color: transparent; -fx-focus-color: #bd3b29;";
        tfName.setStyle(textFieldStyle);
        tfAccount.setStyle(textFieldStyle);
        tfPassword.setStyle(textFieldStyle);
        tfPhone.setStyle(textFieldStyle);
        tfAddress.setStyle(textFieldStyle);

        // 欄位標籤文字改為指定的磚紅字
        String labelStyle = "-fx-text-fill: #bd3b29; -fx-font-weight: bold; -fx-font-size: 14px;";
        Label l1 = new Label("姓名："); l1.setStyle(labelStyle);
        Label l2 = new Label("帳號："); l2.setStyle(labelStyle);
        Label l3 = new Label("密碼："); l3.setStyle(labelStyle);
        Label l4 = new Label("電話："); l4.setStyle(labelStyle);
        Label l5 = new Label("地址："); l5.setStyle(labelStyle);

        grid.add(l1, 0, 0); grid.add(tfName, 1, 0);
        grid.add(l2, 0, 1); grid.add(tfAccount, 1, 1);
        grid.add(l3, 0, 2); grid.add(tfPassword, 1, 2);
        grid.add(l4, 0, 3); grid.add(tfPhone, 1, 3);
        grid.add(l5, 0, 4); grid.add(tfAddress, 1, 4);
        
        root.getChildren().add(grid);

        // 錯誤提示訊息區
        Label lblMsg = new Label();
        lblMsg.setStyle("-fx-text-fill: #d63031; -fx-font-weight: bold; -fx-font-size: 13px;");
        
        Button btnSubmit = new Button("確認註冊並開通帳號");
        btnSubmit.setMaxWidth(Double.MAX_VALUE);
        
        // 按鈕風格：完美重現登入按鈕的質感磚紅滿版風格
        String btnNormal = "-fx-background-color: #bd3b29; -fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold; -fx-padding: 11; -fx-background-radius: 5; -fx-cursor: hand;";
        String btnHover = "-fx-background-color: #9c2f21; -fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold; -fx-padding: 11; -fx-background-radius: 5; -fx-cursor: hand;";
        
        btnSubmit.setStyle(btnNormal);
        btnSubmit.setOnMouseEntered(e -> btnSubmit.setStyle(btnHover));
        btnSubmit.setOnMouseExited(e -> btnSubmit.setStyle(btnNormal));

        btnSubmit.setOnAction(e -> {
            String name = tfName.getText().trim();
            String account = tfAccount.getText().trim();
            String password = tfPassword.getText();
            String phone = tfPhone.getText().trim();
            String address = tfAddress.getText().trim();

            if (name.isEmpty() || account.isEmpty() || password.isEmpty()) {
                lblMsg.setText("⚠️ 姓名、帳號與密碼為必填欄位！");
                return;
            }

            // 建立新會員資料
            Customer newCust = new Customer();
            newCust.setName(name);
            newCust.setAccount(account);  
            newCust.setPassword(password);
            newCust.setPhone(phone);
            newCust.setAddress(address);

            // 寫入資料庫
            boolean success = customerDAO.insert(newCust);
            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "🎉 註冊成功！歡迎成為我們的尊榮會員！", ButtonType.OK);
                alert.setHeaderText(null);
                alert.showAndWait();
                regStage.close(); 
            } else {
                lblMsg.setText("❌ 註冊失敗：帳號可能已被重複註冊。");
            }
        });

        root.getChildren().addAll(lblMsg, btnSubmit);

        // 📐 核心修正：將視窗大小擴展為寬 420、高 430，確保按鈕往上拉提且絕對不切邊！
        Scene scene = new Scene(root, 420, 430);
        regStage.setScene(scene);
        regStage.show();
    }

    private void showCustomerDashboard(Customer customer) {
        CustomerDashboard dashboard = new CustomerDashboard(customer, this::showLoginScreen);
        primaryStage.setScene(new Scene(dashboard, 1200, 768));
        primaryStage.centerOnScreen();
    }

    private void showStaffDashboard(Employee employee) {
        StaffDashboard dashboard = new StaffDashboard(employee, this::showLoginScreen);
        primaryStage.setScene(new Scene(dashboard, 1200, 768));
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) { launch(args); }
}