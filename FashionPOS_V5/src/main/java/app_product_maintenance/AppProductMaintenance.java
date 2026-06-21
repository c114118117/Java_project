package app_product_maintenance;

import java.util.List;
import data_type.Product;
import db.ProductDAO;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;
import javafx.scene.layout.*;
import javafx.util.converter.IntegerStringConverter;

/**
 * 商品管理後台：提供搜尋、新增、刪除及更新功能
 */
public class AppProductMaintenance extends VBox {
    private final ProductDAO productDao = new ProductDAO();
    private final ObservableList<Product> productList = FXCollections.observableArrayList(productDao.getAllProducts());
    private final Label statusLabel = new Label("狀態：就緒");
    private TableView<Product> table;

    // 用於新增商品的輸入欄位元件
    private TextField tfNewId, tfNewCat, tfNewName, tfNewPrice, tfNewImg, tfNewColors, tfNewSizes, tfNewDesc;

    public AppProductMaintenance() {
        setSpacing(12); 
        setPadding(new Insets(16));
        setStyle("-fx-background-color:#f9f9f9; -fx-font-family: 'Microsoft JhengHei';");
        
        table = initTable();
        
        // 依序疊加：查詢面板、快速新增與操作工具面板、表格、狀態列
        getChildren().addAll(createSearchPane(), createToolbar(), table, statusLabel);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private void showProducts(List<Product> list, String msg) {
        if (list != null) {
            productList.setAll(list);
            statusLabel.setText(msg + "，共 " + list.size() + " 筆");
        } else {
            statusLabel.setText(msg + "：查無資料");
        }
    }

    /**
     * 商品搜尋面板
     */
    private HBox createSearchPane() {
        HBox pane = new HBox(8); pane.setAlignment(Pos.CENTER_LEFT); pane.setPadding(new Insets(0,0,4,0));
        
        Label lblId=new Label("ID:"); TextField tfId=new TextField(); tfId.setPrefWidth(100); tfId.setPromptText("商品ID");
        Button btnId=new Button("查詢ID"); styleBtn(btnId,"primary");
        btnId.setOnAction(e -> showProducts(productDao.getProductsById(tfId.getText().trim()), "查詢ID: "+tfId.getText()));

        Label lblCat=new Label("類別:"); TextField tfCat=new TextField(); tfCat.setPrefWidth(80); tfCat.setPromptText("類別");
        Button btnCat=new Button("查詢類別"); styleBtn(btnCat,"primary");
        btnCat.setOnAction(e -> showProducts(productDao.getProductsByCategory(tfCat.getText().trim()), "類別: "+tfCat.getText()));

        Label lblName=new Label("名稱:"); TextField tfName=new TextField(); tfName.setPrefWidth(110); tfName.setPromptText("名稱關鍵字");
        Button btnName=new Button("搜尋名稱"); styleBtn(btnName,"primary");
        btnName.setOnAction(e -> showProducts(productDao.getProductsByName(tfName.getText().trim()), "搜尋: "+tfName.getText()));

        Button btnAll=new Button("全部商品"); styleBtn(btnAll,"primary");
        btnAll.setOnAction(e -> showProducts(productDao.getAllProducts(), "全部商品"));

        pane.getChildren().addAll(lblId,tfId,btnId,lblCat,tfCat,btnCat,lblName,tfName,btnName,btnAll);
        return pane;
    }

    /**
     * 🔥 核心修正：功能重新調整為「更新、新增、刪除」工具面板
     */
    private VBox createToolbar() {
        VBox mainToolbarBox = new VBox(10);
        mainToolbarBox.setStyle("-fx-background-color: #f0f0f0; -fx-padding: 12; -fx-background-radius: 6; -fx-border-color: #ddd; -fx-border-radius: 6;");

        // ── 1. 快速新增商品的文字輸入欄位區 ──
        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(8); inputGrid.setVgap(6);
        
        tfNewId = new TextField(); tfNewId.setPromptText("商品ID (必填)"); tfNewId.setPrefWidth(100);
        tfNewCat = new TextField(); tfNewCat.setPromptText("類別 (如:上衣/褲子)"); tfNewCat.setPrefWidth(120);
        tfNewName = new TextField(); tfNewName.setPromptText("商品名稱"); tfNewName.setPrefWidth(140);
        tfNewPrice = new TextField(); tfNewPrice.setPromptText("價格"); tfNewPrice.setPrefWidth(70);
        tfNewImg = new TextField(); tfNewImg.setPromptText("圖片檔名"); tfNewImg.setPrefWidth(110);
        tfNewColors = new TextField(); tfNewColors.setPromptText("顏色(逗號分開)"); tfNewColors.setPrefWidth(110);
        tfNewSizes = new TextField(); tfNewSizes.setPromptText("尺寸(逗號分開)"); tfNewSizes.setPrefWidth(90);
        tfNewDesc = new TextField(); tfNewDesc.setPromptText("商品描述"); tfNewDesc.setPrefWidth(140);

        inputGrid.add(new Label("新商品ID:"), 0, 0); inputGrid.add(tfNewId, 1, 0);
        inputGrid.add(new Label("類別:"), 2, 0); inputGrid.add(tfNewCat, 3, 0);
        inputGrid.add(new Label("名稱:"), 4, 0); inputGrid.add(tfNewName, 5, 0);
        inputGrid.add(new Label("價格:"), 6, 0); inputGrid.add(tfNewPrice, 7, 0);
        
        inputGrid.add(new Label("圖片路徑:"), 0, 1); inputGrid.add(tfNewImg, 1, 1);
        inputGrid.add(new Label("可選顏色:"), 2, 1); inputGrid.add(tfNewColors, 3, 1);
        inputGrid.add(new Label("可選尺寸:"), 4, 1); inputGrid.add(tfNewSizes, 5, 1);
        inputGrid.add(new Label("商品描述:"), 6, 1); inputGrid.add(tfNewDesc, 7, 1);

        // ── 2. 三大核心動作按鈕 ──
        HBox actionBtnBox = new HBox(12);
        actionBtnBox.setAlignment(Pos.CENTER_LEFT);

        Button btnSave = new Button("➕ 新增商品資料"); styleBtn(btnSave, "success");
        Button btnUpdate = new Button("\u200B🔄 更新選定商品"); styleBtn(btnUpdate, "primary");
        Button btnDelete = new Button("❌ 刪除選定商品"); styleBtn(btnDelete, "danger");

        // 按鈕事件：1. 新增功能
        btnSave.setOnAction(e -> {
            String id = tfNewId.getText().trim();
            String name = tfNewName.getText().trim();
            String cat = tfNewCat.getText().trim();
            if (id.isEmpty() || name.isEmpty() || cat.isEmpty()) {
                statusLabel.setText("錯誤：請填寫商品ID、名稱與類別！");
                return;
            }
            int price = 0;
            try { price = Integer.parseInt(tfNewPrice.getText().trim()); } catch(Exception ex){ price = 0; }

            // 建立商品物件並寫入資料庫
            Product newProduct = new Product(id, cat, name, price, tfNewImg.getText().trim(), tfNewDesc.getText().trim());
            newProduct.setColors(tfNewColors.getText().trim());
            newProduct.setSizes(tfNewSizes.getText().trim());

            boolean ok = productDao.insert(newProduct);
            if (ok) {
                productList.add(newProduct);
                statusLabel.setText("成功新增商品: " + name);
                clearInputFields();
            } else {
                statusLabel.setText("新增失敗（原因：商品 ID 重複或資料庫異常）");
            }
        });

        // 按鈕事件：2. 更新功能 (保存目前 TableView 選定資料的變更)
        btnUpdate.setOnAction(e -> {
            Product p = table.getSelectionModel().getSelectedItem();
            if (p != null) {
                boolean ok = productDao.update(p); 
                statusLabel.setText(ok ? "已成功同步更新至資料庫: " + p.getName() : "資料庫更新失敗: " + p.getName());
                table.refresh();
            } else {
                statusLabel.setText("請先從下方表格點選一件商品，再進行更新！");
            }
        });

        // 按鈕事件：3. 刪除功能
        btnDelete.setOnAction(e -> {
            Product p = table.getSelectionModel().getSelectedItem();
            if (p != null) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("刪除確認提示"); 
                alert.setHeaderText("確定要下架並刪除商品: " + p.getName() + " 嗎？"); 
                alert.setContentText("注意：此操作將會永久自系統庫存移除，無法還原。");
                alert.showAndWait().ifPresent(r -> {
                    if (r == ButtonType.OK) { 
                        boolean ok = productDao.delete(p); 
                        if(ok) {
                            productList.remove(p); 
                            statusLabel.setText("已刪除商品: " + p.getName());
                        } else {
                            statusLabel.setText("刪除失敗");
                        } 
                    }
                });
            } else {
                statusLabel.setText("請先從下方表格點選欲刪除的商品！");
            }
        });

        actionBtnBox.getChildren().addAll(btnSave, btnUpdate, btnDelete);
        mainToolbarBox.getChildren().addAll(inputGrid, actionBtnBox);
        return mainToolbarBox;
    }

    private void clearInputFields() {
        tfNewId.clear(); tfNewCat.clear(); tfNewName.clear(); tfNewPrice.clear();
        tfNewImg.clear(); tfNewColors.clear(); tfNewSizes.clear(); tfNewDesc.clear();
    }

    @SuppressWarnings("unchecked")
    private TableView<Product> initTable() {
        TableView<Product> t = new TableView<>(); t.setEditable(true);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Product,String> colId = makeCol("Product ID","productId"); colId.setPrefWidth(120);
        TableColumn<Product,String> colCat = makeCol("類別","category"); colCat.setPrefWidth(70);
        TableColumn<Product,String> colName = makeCol("名稱","name"); colName.setPrefWidth(160);
        
        TableColumn<Product,Integer> colPrice = new TableColumn<>("價格"); colPrice.setPrefWidth(70);
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colPrice.setOnEditCommit(ev -> { ev.getRowValue().setPrice(ev.getNewValue()); });
        
        TableColumn<Product,String> colImg = makeCol("圖片路徑","imgUrl"); colImg.setPrefWidth(180);
        TableColumn<Product,String> colColors = makeCol("顏色","colors"); colColors.setPrefWidth(160);
        TableColumn<Product,String> colSizes = makeCol("尺寸","sizes"); colSizes.setPrefWidth(130);
        TableColumn<Product,String> colDesc = makeCol("描述","description"); colDesc.setPrefWidth(220);

        setEditHandler(colId,"productId"); setEditHandler(colCat,"category"); setEditHandler(colName,"name");
        setEditHandler(colImg,"imgUrl"); setEditHandler(colColors,"colors"); setEditHandler(colSizes,"sizes"); setEditHandler(colDesc,"description");

        t.getColumns().addAll(colId,colCat,colName,colPrice,colImg,colColors,colSizes,colDesc);
        t.setItems(productList); return t;
    }

    private TableColumn<Product,String> makeCol(String title, String prop) {
        TableColumn<Product,String> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        col.setCellFactory(TextFieldTableCell.forTableColumn()); return col;
    }
    
    private void setEditHandler(TableColumn<Product,String> col, String prop) {
        col.setOnEditCommit(ev -> {
            Product p = ev.getRowValue(); String v = ev.getNewValue();
            switch(prop){
                case "productId": p.setProductId(v); break;
                case "category": p.setCategory(v); break;
                case "name": p.setName(v); break;
                case "imgUrl": p.setImgUrl(v); break;
                case "colors": p.setColors(v); break;
                case "sizes": p.setSizes(v); break;
                case "description": p.setDescription(v); break;
            }
        });
    }
    
    private void styleBtn(Button btn, String type) {
        String bg = switch(type){case "primary" -> "#3498db"; case "success" -> "#27ae60"; case "danger" -> "#e74c3c"; default -> "#95a5a6";};
        btn.setStyle("-fx-background-color:"+bg+"; -fx-text-fill:white; -fx-font-size:13px; -fx-padding:7 16; -fx-background-radius:5; -fx-cursor:hand; -fx-font-weight:bold;");
    }
}