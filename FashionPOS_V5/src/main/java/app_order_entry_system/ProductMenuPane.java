package app_order_entry_system;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import data_type.Product;
import db.ProductDAO; // 💡 引入你原有的 ProductDAO
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.*;

class ProductMenuPane extends VBox {

    private OrderPane orderPane;
    
    // 💡 1. 宣告並實作你的 ProductDAO
    private final ProductDAO productDAO = new ProductDAO();

    // 💡 2. 拔掉 ProductFileReader，直接透過 productDAO 取得分類
    private final String[] categories = productDAO.getCategories();
    private final Map<String, TilePane> menus = new LinkedHashMap<>();
    private final StackPane menuContainerPane = new StackPane();

    public ProductMenuPane() {
        setSpacing(8);
        setPadding(new Insets(0));

        // 預先建立每個分類的商品 tile
        for (String category : categories) {
            menus.put(category, buildCategoryTile(category));
        }

        // ── 分類按鈕列 ──
        HBox categoryBar = new HBox(8);
        categoryBar.setPadding(new Insets(0, 0, 4, 0));

        ToggleGroup catGroup = new ToggleGroup();

        for (String category : categories) {
            ToggleButton btn = new ToggleButton(category);
            btn.setToggleGroup(catGroup);
            btn.setStyle(
                "-fx-background-color: #f0f0f0; -fx-text-fill: #333333; " +
                "-fx-font-size: 14px; -fx-padding: 7 20 7 20; -fx-background-radius: 5; " +
                "-fx-border-radius: 5; -fx-cursor: hand;"
            );
            btn.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    btn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 7 20 7 20; -fx-background-radius: 5; " +
                        "-fx-border-radius: 5; -fx-cursor: hand;");
                    
                    // 💡 3. 當點擊分類按鈕時，即時去資料庫撈取最新資料，徹底解決快取未同步問題
                    TilePane freshTile = buildCategoryTile(category);
                    menus.put(category, freshTile);
                    menuContainerPane.getChildren().setAll(freshTile);
                } else {
                    btn.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #333333; " +
                        "-fx-font-size: 14px; -fx-padding: 7 20 7 20; -fx-background-radius: 5; " +
                        "-fx-border-radius: 5; -fx-cursor: hand;");
                }
            });
            categoryBar.getChildren().add(btn);
        }

        // 圖片來源聲明（靠右對齊）
        Label disclaimer = new Label("⚠ 本系統商品圖片均來自網路，僅供展示參考，不作任何商業用途。");
        disclaimer.setStyle("-fx-font-size: 15px; -fx-text-fill: #bbbbbb;");

        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(categoryBar, Priority.ALWAYS);
        topBar.getChildren().addAll(categoryBar, disclaimer);

        // 預設選第一個分類
        if (!categories.equals(new String[0]) && !categoryBar.getChildren().isEmpty()) {
            ((ToggleButton) categoryBar.getChildren().get(0)).setSelected(true);
        }

        // 商品區：可橫向捲動
        ScrollPane scrollPane = new ScrollPane(menuContainerPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        getChildren().addAll(topBar, scrollPane);
    }

    public void setOrderPane(OrderPane orderPane) {
        this.orderPane = orderPane;
    }

    private TilePane buildCategoryTile(String category) {
        // 💡 4. 直接呼叫 ProductDAO 從 SQLite 撈出最新該分類的商品清單
        List<Product> products = productDAO.getProductsByCategory(category);

        TilePane tile = new TilePane();
        tile.setVgap(12);
        tile.setHgap(12);
        tile.setPadding(new Insets(8, 4, 8, 4));
        tile.setPrefTileWidth(200);
        tile.setPrefTileHeight(200);

        // 💡 5. 改用 List 跑迴圈，將商品加入 UI
        for (Product product : products) {
            tile.getChildren().add(buildProductCard(product));
        }
        return tile;
    }

    private VBox buildProductCard(Product product) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(160);
        card.setPrefHeight(200);
        card.setPadding(new Insets(8));
        card.setStyle(
            "-fx-background-color: #ffffff; -fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;"
        );

        // hover 效果
        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: #fef5f5; -fx-border-color: #c0392b; " +
            "-fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: #ffffff; -fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;"
        ));
        card.setOnMouseClicked(e -> showProductDialog(product));

        // 圖片
        ImageView imgView = new ImageView();
        imgView.setFitWidth(120);
        imgView.setFitHeight(120);
        imgView.setPreserveRatio(true);
        try {
            // 💡 防呆：如果圖片路徑是 null，直接主動拋出例外走無圖片流程
            if (product.getImgUrl() == null || product.getImgUrl().isBlank()) {
                throw new Exception("圖片路徑為空");
            }
            
            java.io.File file = new java.io.File(product.getImgUrl());
            if (!file.exists()) throw new Exception("找不到圖片檔案");
            Image img = new Image(file.toURI().toString());
            if (img.isError()) throw new Exception("圖片載入失敗");
            imgView.setImage(img);
        } catch (Exception ex) {
            // 無圖片時顯示灰色背景
            VBox placeholder = new VBox();
            placeholder.setPrefSize(120, 120);
            placeholder.setStyle("-fx-background-color: #f5f5f5; -fx-border-radius: 6; -fx-background-radius: 6;");
            placeholder.setAlignment(Pos.CENTER);
            Label noImg = new Label("無圖片");
            noImg.setStyle("-fx-text-fill: #bbb; -fx-font-size: 12px;");
            placeholder.getChildren().add(noImg);
            card.getChildren().add(placeholder);
            addCardLabels(card, product);
            return card;
        }

        // 「圖片僅供參考」小字
        Label imgNote = new Label("圖片僅供參考");
        imgNote.setStyle("-fx-font-size: 9px; -fx-text-fill: #bbbbbb;");

        // 商品名稱
        Label nameLabel = new Label(product.getName());
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(148);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setTextAlignment(TextAlignment.CENTER);
        nameLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #222222; -fx-font-weight: bold;");

        // 價格
        Label priceLabel = new Label("$" + product.getPrice());
        priceLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #c0392b; -fx-font-weight: bold;");

        card.getChildren().addAll(imgView, imgNote, nameLabel, priceLabel);
        return card;
    }

    private void addCardLabels(VBox card, Product product) {
        Label nameLabel = new Label(product.getName());
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(148);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setTextAlignment(TextAlignment.CENTER);
        nameLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #222222; -fx-font-weight: bold;");
        Label priceLabel = new Label("$" + product.getPrice());
        priceLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #c0392b; -fx-font-weight: bold;");
        card.getChildren().addAll(nameLabel, priceLabel);
    }

    // ── 規格選擇對話框 ──
    private void showProductDialog(Product product) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("選擇規格");
        dialog.setHeaderText(product.getName() + "  —  $" + product.getPrice());

        try {
            if (product.getImgUrl() != null && !product.getImgUrl().isBlank()) {
                java.io.File file = new java.io.File(product.getImgUrl());
                if (file.exists()) {
                    ImageView iv = new ImageView(new Image(file.toURI().toString()));
                    iv.setFitWidth(110);
                    iv.setFitHeight(110);
                    iv.setPreserveRatio(true);
                    dialog.setGraphic(iv);
                }
            }
        } catch (Exception ignored) {}

        VBox content = new VBox(12);
        content.setPadding(new Insets(10));

        if (product.getDescription() != null && !product.getDescription().isEmpty()) {
            Label desc = new Label(product.getDescription());
            desc.setWrapText(true);
            desc.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
            content.getChildren().add(desc);
        }

        // 顏色
        final ToggleGroup colorGroup = new ToggleGroup();
        String[] colors = product.getColorArray();
        if (colors != null && colors.length > 0) {
            Label colorLabel = new Label("顏 色：");
            colorLabel.setStyle("-fx-font-weight: bold;");
            FlowPane colorPane = new FlowPane(6, 6);
            for (String c : colors) {
                ToggleButton tb = new ToggleButton(c);
                tb.setToggleGroup(colorGroup);
                styleToggle(tb, false);
                tb.selectedProperty().addListener((obs, o, sel) -> styleToggle(tb, sel));
                colorPane.getChildren().add(tb);
            }
            content.getChildren().addAll(colorLabel, colorPane);
        }

        // 尺寸
        final ToggleGroup sizeGroup = new ToggleGroup();
        String[] sizes = product.getSizeArray();
        if (sizes != null && sizes.length > 0) {
            Label sizeLabel = new Label("尺 寸：");
            sizeLabel.setStyle("-fx-font-weight: bold;");
            FlowPane sizePane = new FlowPane(6, 6);
            for (String s : sizes) {
                ToggleButton tb = new ToggleButton(s);
                tb.setToggleGroup(sizeGroup);
                tb.setPrefWidth(52);
                styleToggle(tb, false);
                tb.selectedProperty().addListener((obs, o, sel) -> styleToggle(tb, sel));
                sizePane.getChildren().add(tb);
            }
            content.getChildren().addAll(sizeLabel, sizePane);
        }

        Label srcNote = new Label("📷 商品圖片來源自網路，僅供參考，實際商品以店內現貨為準。");
        srcNote.setWrapText(true);
        srcNote.setStyle("-fx-text-fill: #aaa; -fx-font-size: 10px; -fx-padding: 6 0 0 0;");
        content.getChildren().add(srcNote);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText("加入購物車");
        okBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 6 16;");
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("取 消");

        dialog.showAndWait().ifPresent(result -> {
            if (result != ButtonType.OK) return;

            String selectedColor = colorGroup.getSelectedToggle() != null
                ? ((ToggleButton) colorGroup.getSelectedToggle()).getText() : "";
            String selectedSize = sizeGroup.getSelectedToggle() != null
                ? ((ToggleButton) sizeGroup.getSelectedToggle()).getText() : "";

            boolean needColor = colors != null && colors.length > 0 && selectedColor.isEmpty();
            boolean needSize  = sizes != null && sizes.length > 0  && selectedSize.isEmpty();
            if (needColor || needSize) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("請選擇規格");
                alert.setHeaderText(null);
                alert.setContentText((needColor ? "請選擇顏色\n" : "") + (needSize ? "請選擇尺寸" : ""));
                alert.showAndWait();
                return;
            }
            orderPane.addToCart(product, selectedColor, selectedSize);
        });
    }

    private void styleToggle(ToggleButton tb, boolean selected) {
        if (selected) {
            tb.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; " +
                "-fx-border-color: #c0392b; -fx-border-radius: 4; -fx-background-radius: 4; " +
                "-fx-font-size: 12px; -fx-padding: 4 10;");
        } else {
            tb.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #ccc; " +
                "-fx-border-radius: 4; -fx-background-radius: 4; " +
                "-fx-font-size: 12px; -fx-padding: 4 10;");
        }
    }
}