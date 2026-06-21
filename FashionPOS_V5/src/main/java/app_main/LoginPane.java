package app_main;

import data_type.Customer;
import data_type.Employee;
import db.CustomerDAO;
import db.EmployeeDAO;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LoginPane extends GridPane {

    private Consumer<Customer> customerLoginHandler;
    private Consumer<Employee> employeeLoginHandler;
    private Runnable registerHandler; // ── ✨ 保持標準的註冊點擊處理器 ──
    
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    private boolean isStaffMode = false; 
    private final TextField tfUser;
    private final PasswordField tfPw;
    private final Label lblUser, lblPw, lblHint, errLabel;
    private final Button btnLogin;
    private final Hyperlink lnkRegister;

    public LoginPane() {
        this.setStyle("-fx-background-color: #ffffff; -fx-font-family: 'Microsoft JhengHei';");
        
        ColumnConstraints colLeft = new ColumnConstraints();
        colLeft.setPercentWidth(42);
        ColumnConstraints colRight = new ColumnConstraints();
        colRight.setPercentWidth(58);
        this.getColumnConstraints().addAll(colLeft, colRight);
        
        RowConstraints rowFull = new RowConstraints();
        rowFull.setPercentHeight(100);
        this.getRowConstraints().add(rowFull);

        // 🎨 左半邊：深色質感滿版視覺區
        VBox leftSection = new VBox(25);
        leftSection.setAlignment(Pos.CENTER);
        leftSection.setPadding(new Insets(40));
        leftSection.setStyle("-fx-background-color: linear-gradient(to bottom right, #d63031, #8c1c1c);");

        Label brandIcon = new Label("👗");
        brandIcon.setFont(Font.font("Segoe UI", 75));
        
        Label brandTitle = new Label("時尚服裝店 POS");
        brandTitle.setFont(Font.font("Microsoft JhengHei", FontWeight.BOLD, 34));
        brandTitle.setTextFill(Color.WHITE);

        Label brandSub = new Label("智能管理系統 · Smart Management System ");
        brandSub.setFont(Font.font("Microsoft JhengHei", 14));
        brandSub.setTextFill(Color.web("#ecf0f1")); 
        brandSub.setOpacity(0.85);

        leftSection.getChildren().addAll(brandIcon, brandTitle, brandSub);

        // 📝 右半邊：俐落滿版表單區
        VBox rightSection = new VBox(20);
        rightSection.setAlignment(Pos.CENTER);
        rightSection.setPadding(new Insets(60));
        rightSection.setMaxWidth(460);
        
        StackPane rightWrapper = new StackPane(rightSection);
        rightWrapper.setStyle("-fx-background-color: #ffffff;");

        HBox toggleBar = new HBox(0);
        toggleBar.setAlignment(Pos.CENTER);
        toggleBar.setStyle("-fx-border-color: #e0e0e0; -fx-border-width: 1; -fx-border-radius: 6; -fx-background-radius: 6;");
        
        Button btnCust = new Button("會員登入入口");
        Button btnStaff = new Button("員工管理後台");
        btnCust.setMaxWidth(Double.MAX_VALUE);
        btnStaff.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnCust, Priority.ALWAYS);
        HBox.setHgrow(btnStaff, Priority.ALWAYS);
        
        toggleBar.getChildren().addAll(btnCust, btnStaff);

        VBox formBox = new VBox(12);
        formBox.setAlignment(Pos.CENTER_LEFT);

        lblUser = new Label("會員帳號");
        lblUser.setStyle("-fx-text-fill: #333; -fx-font-weight: bold; -fx-font-size: 14px;");
        tfUser = new TextField();
        tfUser.setPromptText("請輸入您的會員帳號");
        tfUser.setStyle("-fx-padding: 12; -fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 6; -fx-background-radius: 6; -fx-font-size: 14px;");

        lblPw = new Label("密碼");
        lblPw.setStyle("-fx-text-fill: #333; -fx-font-weight: bold; -fx-font-size: 14px;");
        tfPw = new PasswordField();
        tfPw.setPromptText("請輸入您的密碼");
        tfPw.setStyle("-fx-padding: 12; -fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 6; -fx-background-radius: 6; -fx-font-size: 14px;");

        errLabel = new Label("");
        errLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px; -fx-font-weight: bold;");

        formBox.getChildren().addAll(lblUser, tfUser, lblPw, tfPw, errLabel);

        btnLogin = new Button("尊榮登入 / 開始選購");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 13; -fx-background-radius: 6; -fx-cursor: hand;");

        lnkRegister = new Hyperlink("🎁 還沒有服裝店帳號？點此立即註冊新會員");
        lnkRegister.setStyle("-fx-text-fill: #c0392b; -fx-underline: false; -fx-font-size: 13px;");
        
        // ── ✨ 乾淨標準的作法：點擊時只通知大腦（主程式）去負責換頁 ──
        lnkRegister.setOnAction(e -> {
            if (registerHandler != null) {
                registerHandler.run();
            }
        });

        lblHint = new Label("💡 測試環境內建會員：wang / wang123");
        lblHint.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");

        rightSection.getChildren().addAll(toggleBar, formBox, btnLogin, lnkRegister, lblHint);

        Runnable updateToggleStyle = () -> {
            errLabel.setText(""); 
            tfUser.clear();
            tfPw.clear();
            if (!isStaffMode) {
                btnCust.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11; -fx-background-radius: 5 0 0 5; -fx-cursor: hand;");
                btnStaff.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; -fx-padding: 11; -fx-cursor: hand;");
                lblUser.setText("會員帳號");
                tfUser.setPromptText("請輸入您的會員帳號");
                btnLogin.setText("尊榮登入 / 開始選購");
                lnkRegister.setVisible(true);
                lnkRegister.setManaged(true);
                lblHint.setText("💡 測試環境內建會員：wang / wang123");
            } else {
                btnCust.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; -fx-padding: 11; -fx-cursor: hand;");
                btnStaff.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11; -fx-background-radius: 0 5 5 0; -fx-cursor: hand;");
                lblUser.setText("員工工號 / 帳號");
                tfUser.setPromptText("請輸入您的員工帳號");
                btnLogin.setText("進入工作後台管理中心");
                lnkRegister.setVisible(false);
                lnkRegister.setManaged(false);
                lblHint.setText("💡 測試環境管理員：admin / admin123");
            }
        };

        btnCust.setOnAction(e -> { isStaffMode = false; updateToggleStyle.run(); });
        btnStaff.setOnAction(e -> { isStaffMode = true; updateToggleStyle.run(); });

        btnLogin.setOnAction(e -> {
            String username = tfUser.getText().trim();
            String password = tfPw.getText();

            if (username.isEmpty() || password.isEmpty()) {
                errLabel.setText("❌ 請輸入完整的帳號與密碼");
                return;
            }

            if (!isStaffMode) {
                // ── 嚴格的資料庫密碼登入驗證 ──
                Customer dbCust = customerDAO.login(username, password);
                if (dbCust != null) {
                    if (customerLoginHandler != null) {
                        customerLoginHandler.accept(dbCust); 
                    }
                } else {
                    errLabel.setText("❌ 登入失敗：會員帳號不存在或密碼錯誤");
                }
            } else {
                // ── 員工登入模式 ──
                Employee emp = employeeDAO.login(username, password);
                if (emp != null) {
                    if (employeeLoginHandler != null) {
                        employeeLoginHandler.accept(emp); 
                    }
                } else {
                    errLabel.setText("❌ 權限阻擋：工號未授權或密碼錯誤");
                }
            }
        });

        this.add(leftSection, 0, 0);
        this.add(rightWrapper, 1, 0);
    }

    public void setOnCustomerLogin(Consumer<Customer> handler) {
        this.customerLoginHandler = handler;
    }

    public void setOnEmployeeLogin(Consumer<Employee> handler) {
        this.employeeLoginHandler = handler;
    }

    // 提供給主程式設定註冊點擊後的監聽器方法
    public void setOnRegister(Runnable handler) {
        this.registerHandler = handler;
    }
}