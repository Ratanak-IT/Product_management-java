package util;

import model.Product;
import model.Sale;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.Table;

import java.util.List;

public class DisplayUtil {
    public static void displayTable(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        Table table = new Table(8, BorderStyle.UNICODE_ROUND_BOX_WIDE);
        table.addCell("ID");
        table.addCell("CODE");
        table.addCell("NAME");
        table.addCell("CATEGORY");
        table.addCell("PRICE");
        table.addCell("COST");
        table.addCell("QTY");
        table.addCell("STATUS");
        for (Product p : products) {
            table.addCell(p.getProductId().toString());
            table.addCell(p.getProductCode());
            table.addCell(p.getProductName());
            table.addCell(p.getCategory());
            table.addCell("$" + p.getPrice().toString());
            table.addCell("$" + p.getCostPrice().toString());
            table.addCell(p.getQuantity().toString());
            table.addCell(p.isStatus() ? "Active" : "Inactive");
        }
        System.out.println(table.render());
    }
}