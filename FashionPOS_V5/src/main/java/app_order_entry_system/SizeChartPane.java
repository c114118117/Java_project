package app_order_entry_system;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

public class SizeChartPane extends VBox {
    public SizeChartPane() {
        setSpacing(20); setPadding(new Insets(20)); setStyle("-fx-background-color:#fafafa;");
        Label title = new Label("\uD83D\uDCCF  尺寸對照表");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22)); title.setTextFill(Color.web("#c0392b"));
        Label sub = new Label("請依照身體尺寸對照下表選擇適合的尺寸（單位：公分）");
        sub.setStyle("-fx-text-fill:#888; -fx-font-size:13px;");
        getChildren().addAll(title, sub);
        getChildren().add(buildSection("\uD83D\uDC55  上衣 / 洋裝 尺寸表",
            new String[]{"尺寸","胸圍","腰圍","臀圍","肩寬","衣長"},
            new String[][]{{"XS","76-80","60-64","84-88","35-36","58-60"},{"S","81-85","65-69","89-93","37-38","60-62"},{"M","86-90","70-74","94-98","39-40","62-64"},{"L","91-96","75-80","99-104","41-42","64-66"},{"XL","97-102","81-86","105-110","43-44","66-68"},{"XXL","103-110","87-94","111-118","45-46","68-70"}}));
        getChildren().add(buildSection("\uD83D\uDC56  褲子 尺寸表（腰圍尺碼）",
            new String[]{"腰圍(吋)","腰圍(cm)","臀圍(cm)","股長(cm)","褲長(cm)"},
            new String[][]{{"26","66-68","88-90","28-29","96-98"},{"27","69-71","91-93","29-30","97-99"},{"28","72-74","94-96","30-31","98-100"},{"29","75-77","97-99","31-32","99-101"},{"30","78-80","100-102","32-33","100-102"},{"31","81-83","103-105","33-34","101-103"},{"32","84-87","106-109","34-35","102-104"}}));
        getChildren().add(buildSection("\uD83C\uDF92  配件（FREE SIZE）",
            new String[]{"品項","說明"},
            new String[][]{{"皮革托特包","單一尺寸，適合所有人"},{"軟皮肩背包","單一尺寸，適合所有人"},{"漁夫帽","可調節帽圍（54-60 cm）"},{"針織圍巾","長度 170 cm，寬 25 cm"}}));
        VBox tips = new VBox(6); tips.setPadding(new Insets(14));
        tips.setStyle("-fx-background-color:#fff5f5; -fx-border-color:#f5b8b8; -fx-border-radius:8; -fx-background-radius:8;");
        Label tipsTitle = new Label("\uD83D\uDCCC  量身小技巧"); tipsTitle.setStyle("-fx-font-weight:bold; -fx-font-size:13px; -fx-text-fill:#c0392b;");
        tips.getChildren().add(tipsTitle);
        for (String t : new String[]{"• 胸圍：手臂自然下垂，沿胸部最豐滿處水平量一圈","• 腰圍：腰部最細處水平量一圈","• 臀圍：臀部最豐滿處水平量一圈","• 建議：如果測量值介於兩個尺寸之間，偏好合身選小、偏好寬鬆選大"}) {
            Label l = new Label(t); l.setWrapText(true); l.setStyle("-fx-font-size:12px; -fx-text-fill:#555;"); tips.getChildren().add(l);
        }
        getChildren().add(tips);
    }
    private VBox buildSection(String secTitle, String[] headers, String[][] rows) {
        VBox sec = new VBox(8);
        Label lbl = new Label(secTitle); lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15)); sec.getChildren().add(lbl);
        GridPane grid = new GridPane(); grid.setStyle("-fx-border-color:#ddd; -fx-border-radius:6; -fx-background-radius:6;");
        for (int c=0;c<headers.length;c++){
            Label h=new Label(headers[c]); h.setStyle("-fx-background-color:#c0392b; -fx-text-fill:white; -fx-font-weight:bold; -fx-font-size:12px; -fx-padding:8 12;");
            h.setMaxWidth(Double.MAX_VALUE); h.setAlignment(Pos.CENTER); GridPane.setHgrow(h,Priority.ALWAYS); grid.add(h,c,0);
        }
        for (int r=0;r<rows.length;r++){
            String bg = (r%2==0)?"#ffffff":"#fdf7f7";
            for (int c=0;c<rows[r].length;c++){
                Label cell=new Label(rows[r][c]);
                cell.setStyle("-fx-background-color:"+bg+"; -fx-font-size:12px; -fx-padding:7 12; -fx-border-color:#eee; -fx-border-width:0 0 1 0;"+((c==0)?"-fx-font-weight:bold; -fx-text-fill:#c0392b;":"-fx-text-fill:#333;"));
                cell.setMaxWidth(Double.MAX_VALUE); cell.setAlignment(Pos.CENTER); GridPane.setHgrow(cell,Priority.ALWAYS); grid.add(cell,c,r+1);
            }
        }
        sec.getChildren().add(grid); return sec;
    }
}
