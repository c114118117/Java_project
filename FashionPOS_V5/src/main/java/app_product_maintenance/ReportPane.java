package app_product_maintenance;

import data_type.SaleOrder;
import db.OrderDAO;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import java.util.List;

/**
 * 營業報表後台：展示總營業額、銷售統計、熱銷排行榜與商品營業額佔比（前三名極致放大突顯版）與所有訂單清單
 */
public class ReportPane extends VBox {
    private final OrderDAO orderDAO = new OrderDAO();
    
    // 宣告內部動態更新元件
    private HBox summaryCardRow;
    private BarChart<String, Number> bestSellingChart; // 長條圖元件
    private PieChart revenuePieChart;                  // 圓餅圖元件
    private CategoryAxis xAxis; // X 軸：商品名稱
    private NumberAxis yAxis;   // Y 軸：銷售數量
    private TableView<SaleOrder> allOrdersTable;
    private final Label statusLabel = new Label("狀態：報表數據已就緒");

    public ReportPane() {
        setSpacing(14); 
        setPadding(new Insets(16)); 
        setStyle("-fx-background-color:#f9f9f9; -fx-font-family: 'Microsoft JhengHei';");
        
        // 頂部大標題與工具列
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label("📊  營業報表管理系統");
        title.setFont(Font.font("Microsoft JhengHei", FontWeight.BOLD, 22)); 
        title.setTextFill(Color.web("#c0392b"));
        
        // 🔄 重新整理按鈕
        Button btnRefresh = new Button("🔄 重新整理報表數據");
        styleBtn(btnRefresh, "#27ae60");
        btnRefresh.setOnAction(e -> refreshAllReportData());
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.getChildren().addAll(title, spacer, btnRefresh);
        
        // 初始化各數據區塊
        summaryCardRow = buildSummaryCard();
        VBox graphChartsSection = buildBestSellingSection(); 
        VBox allOrdersBox = buildAllOrdersSection();
        
        // 依序塞入主面板
        getChildren().addAll(topBar, summaryCardRow, graphChartsSection, allOrdersBox, statusLabel);
        VBox.setVgrow(allOrdersBox, Priority.ALWAYS);
    }

    /**
     * 動態重新整理方法：直接更新圖表與表格數據，不變動 UI 階層
     */
    private void refreshAllReportData() {
        // 1. 重新整理頂部數據卡片
        summaryCardRow.getChildren().clear();
        double revenue = orderDAO.getTotalRevenue();
        int orderCount = orderDAO.getOrderCount();
        summaryCardRow.getChildren().addAll(
            summaryCard("💵 總營業額", String.format("$%,.0f", revenue), "#27ae60"),
            summaryCard("📋 訂單總數", String.valueOf(orderCount), "#3498db"),
            summaryCard("📊 平均客單價", orderCount > 0 ? String.format("$%,.0f", revenue / orderCount) : "$0", "#e67e22")
        );

        // 2. 重新整理熱銷商品 BarChart 數據與 PieChart 數據
        List<Object[]> bestData = orderDAO.getBestSellingProducts(5);
        
        if (bestSellingChart != null) {
            bestSellingChart.getData().clear(); // 清除舊長條圖數據
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("銷售數量");
            
            for (Object[] row : bestData) {
                String productName = (String) row[0];
                int qty = (Integer) row[1];
                series.getData().add(new XYChart.Data<>(productName, qty));
            }
            bestSellingChart.getData().add(series);
        }

        if (revenuePieChart != null) {
            revenuePieChart.getData().clear(); // 清除舊圓餅圖數據
            
            // 重新載入數據並對前三名進行誇張化放大處理
            for (int i = 0; i < bestData.size(); i++) {
                Object[] row = bestData.get(i);
                String productName = (String) row[0];
                int qty = (Integer) row[1];
                
                PieChart.Data slice = new PieChart.Data(productName, qty);
                revenuePieChart.getData().add(slice);
                
                final int index = i;
                javafx.application.Platform.runLater(() -> {
                    if (slice.getNode() != null) {
                        if (index < 3) {
                            // 🔥 前三名極致放大 18%，並加入明顯的高級質感外陰影
                            slice.getNode().setScaleX(1.18); 
                            slice.getNode().setScaleY(1.18);
                            slice.getNode().setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 12, 0, 0, 0);");
                        } else {
                            // 📉 四、五名微幅縮小至 90%，襯托前三名的宏偉感
                            slice.getNode().setScaleX(0.90);
                            slice.getNode().setScaleY(0.90);
                        }
                    }
                });
            }
        }

        // 3. 重新整理下方所有訂單 TableView
        if (allOrdersTable != null) {
            allOrdersTable.setItems(FXCollections.observableArrayList(orderDAO.getAllOrders()));
        }
        
        statusLabel.setText("狀態：營業報表數據已動態同步完成！");
    }

    private HBox buildSummaryCard() {
        double revenue = orderDAO.getTotalRevenue();
        int orderCount = orderDAO.getOrderCount();
        HBox row = new HBox(16); 
        row.setPadding(new Insets(0, 0, 4, 0));
        row.getChildren().addAll(
            summaryCard("💵 總營業額", String.format("$%,.0f", revenue), "#27ae60"),
            summaryCard("📋 訂單總數", String.valueOf(orderCount), "#3498db"),
            summaryCard("📊 平均客單價", orderCount > 0 ? String.format("$%,.0f", revenue / orderCount) : "$0", "#e67e22")
        );
        return row;
    }

    private VBox summaryCard(String label, String value, String color) {
        VBox card = new VBox(4); 
        card.setAlignment(Pos.CENTER); 
        card.setPrefWidth(200); 
        card.setPrefHeight(85);
        card.setStyle("-fx-background-color:white; -fx-background-radius:10; -fx-effect:dropshadow(three-pass-box,rgba(0,0,0,0.05),10,0,0,3); -fx-border-color:#eee; -fx-border-radius:10;");
        
        Label lbl = new Label(label); 
        lbl.setStyle("-fx-font-size:12px; -fx-text-fill:#888; -fx-font-family: 'Microsoft JhengHei';");
        Label val = new Label(value); 
        val.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22)); 
        val.setTextFill(Color.web(color));
        
        card.getChildren().addAll(lbl, val); 
        return card;
    }

    /**
     * 建立熱銷商品與圓餅圖（前三名極致視覺衝擊對比版）
     */
    private VBox buildBestSellingSection() {
        VBox sec = new VBox(8);
        
        HBox chartsContainer = new HBox(30); 
        chartsContainer.setAlignment(Pos.CENTER);
        chartsContainer.setPadding(new Insets(0, 10, 0, 10));
        
        // 📊 ---- 【左側：原熱銷商品長條圖】 ----
        xAxis = new CategoryAxis();
        xAxis.setLabel("商品名稱");
        yAxis = new NumberAxis();
        yAxis.setLabel("銷售數量 (件)");
        
        bestSellingChart = new BarChart<>(xAxis, yAxis);
        bestSellingChart.setPrefHeight(240);
        bestSellingChart.setPrefWidth(450); 
        bestSellingChart.setLegendVisible(false); 
        bestSellingChart.setAnimated(false);      
        
        // 載入長條圖初始數據
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        var best = orderDAO.getBestSellingProducts(5);
        for (Object[] row : best) {
            String productName = (String) row[0];
            int qty = (Integer) row[1];
            series.getData().add(new XYChart.Data<>(productName, qty));
        }
        bestSellingChart.getData().add(series);
        
        // 🍕 ---- 【右側：全面放大的商品營業額比例圓餅圖】 ----
        revenuePieChart = new PieChart();
        revenuePieChart.setTitle("🍕 所有商品營業額比例");
        revenuePieChart.setPrefHeight(250);
        revenuePieChart.setPrefWidth(550);      
        revenuePieChart.setLegendVisible(false); // 保持關閉圖例，騰出完美腹地
        revenuePieChart.setAnimated(false);
        
        // 載入圓餅圖數據
        for (int i = 0; i < best.size(); i++) {
            Object[] row = best.get(i);
            String productName = (String) row[0];
            int qty = (Integer) row[1];
            
            PieChart.Data slice = new PieChart.Data(productName, qty);
            revenuePieChart.getData().add(slice);
            
            final int index = i;
            // 套用震撼對比縮放特效
            javafx.application.Platform.runLater(() -> {
                if (slice.getNode() != null) {
                    if (index < 3) {
                        // 🔥 前三名超級大放大！
                        slice.getNode().setScaleX(1.18); 
                        slice.getNode().setScaleY(1.18);
                        slice.getNode().setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 12, 0, 0, 0);");
                    } else {
                        // 📉 四、五名配合縮小襯托
                        slice.getNode().setScaleX(0.90);
                        slice.getNode().setScaleY(0.90);
                    }
                }
            });
        }

        chartsContainer.getChildren().addAll(bestSellingChart, revenuePieChart);
        HBox.setHgrow(bestSellingChart, Priority.ALWAYS);
        HBox.setHgrow(revenuePieChart, Priority.ALWAYS);

        sec.getChildren().add(chartsContainer); 
        return sec;
    }

    /**
     * 建立所有訂單紀錄區塊 (完全保留)
     */
    @SuppressWarnings("unchecked")
    private VBox buildAllOrdersSection() {
        VBox sec = new VBox(8);
        Label title = new Label("📋 所有歷史訂單紀錄"); 
        title.setFont(Font.font("Microsoft JhengHei", FontWeight.BOLD, 15)); 
        sec.getChildren().add(title);
        
        allOrdersTable = new TableView<>(); 
        
        allOrdersTable.setMaxHeight(250); 
        allOrdersTable.setPrefHeight(250); 
        VBox.setVgrow(allOrdersTable, Priority.ALWAYS); 
        
        allOrdersTable.setPlaceholder(new Label("（目前無訂單紀錄）"));
        
        TableColumn<SaleOrder, String> c1 = new TableColumn<>("訂單編號"); 
        c1.setPrefWidth(180); 
        c1.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("orderId"));
        
        TableColumn<SaleOrder, String> c2 = new TableColumn<>("日期時間"); 
        c2.setPrefWidth(160); 
        c2.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getOrderDate().toString().replace("T", " ")));
        
        TableColumn<SaleOrder, String> c3 = new TableColumn<>("金額"); 
        c3.setPrefWidth(90); 
        c3.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.format("$%,.0f", d.getValue().getTotalAmount())));
        
        TableColumn<SaleOrder, String> c4 = new TableColumn<>("會員ID"); 
        c4.setPrefWidth(120); 
        c4.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("customerId"));
        
        TableColumn<SaleOrder, String> c5 = new TableColumn<>("狀態"); 
        c5.setPrefWidth(100); 
        c5.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("status"));
        
        c5.setCellFactory(column -> new TableCell<SaleOrder, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.contains("已完成")) {
                        setTextFill(Color.GREEN);
                        setStyle("-fx-font-weight: bold;");
                    } else if (item.contains("已取消")) {
                        setTextFill(Color.RED);
                        setStyle("-fx-font-weight: bold;");
                    } else {
                        setTextFill(Color.ORANGE);
                        setStyle("-fx-font-weight: bold;");
                    }
                }
            }
        });

        allOrdersTable.getColumns().addAll(c1, c2, c3, c4, c5); 
        allOrdersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        allOrdersTable.setItems(FXCollections.observableArrayList(orderDAO.getAllOrders()));
        
        sec.getChildren().add(allOrdersTable); 
        return sec;
    }

    private void styleBtn(Button b, String bg) { 
        b.setStyle("-fx-background-color:" + bg + "; -fx-text-fill:white; -fx-font-size:13px; -fx-padding:6 14; -fx-background-radius:5; -fx-cursor:hand; -fx-font-weight:bold;"); 
    }
}