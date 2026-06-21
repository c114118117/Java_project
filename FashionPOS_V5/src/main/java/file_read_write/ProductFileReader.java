package file_read_write;
import data_type.Product;
import java.io.*;
import java.util.*;

/** 保留舊版 CSV 讀取（相容性用，新版使用 db.ProductDAO） */
public class ProductFileReader {
    private static final String FILE_PATH = "mydatasets/products.csv";
    public static Map<String, Product> readProduct() {
        Map<String, Product> map = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim(); if (line.isEmpty()) continue;
                String[] parts = line.split(",", 8); if (parts.length < 5) continue;
                Product p = new Product(parts[0].trim(), parts[1].trim(), parts[2].trim(),
                    Integer.parseInt(parts[3].trim()), parts[4].trim(), parts.length>=6?parts[5].trim():"");
                p.setColors(parts.length>=7?parts[6].trim().replace("|",","):"");
                p.setSizes(parts.length>=8?parts[7].trim().replace("|",","):"");
                map.put(p.getProductId(), p);
            }
        } catch (IOException e) { System.err.println("ProductFileReader error: " + e.getMessage()); }
        return map;
    }
    public static String[] readCategories() {
        LinkedHashSet<String> cats = new LinkedHashSet<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 3); if (parts.length >= 2) cats.add(parts[1].trim());
            }
        } catch (IOException e) { System.err.println("ProductFileReader error: " + e.getMessage()); }
        return cats.toArray(new String[0]);
    }
}
