package com.binus.legacystore;

import java.util.List;

final class InventoryReport extends ReportTemplate<Product> {
    InventoryReport() {
        super("            INVENTORY REPORT                        ");
    }

    @Override
    protected void appendBody(StringBuilder sb, List<Product> products) {
        int totalProducts = products.size();
        int outOfStockCount = 0;
        int lowStockCount = 0;
        double totalInventoryValue = 0;

        for (Product p : products) {
            if (p.getStockQuantity() == 0) outOfStockCount++;
            else if (p.getStockQuantity() < 10) lowStockCount++;
            totalInventoryValue += p.price * p.getStockQuantity();
        }

        sb.append("Total Products: ").append(totalProducts).append("\n");
        sb.append("Out of Stock: ").append(outOfStockCount).append("\n");
        sb.append("Low Stock (<10): ").append(lowStockCount).append("\n");
        sb.append("Total Inventory Value: Rp ").append(totalInventoryValue).append("\n\n");

        sb.append("Product List:\n");
        sb.append("----------------------------------------------------\n");
        for (Product p : products) {
            sb.append(p.productId).append(" - ").append(p.name);
            sb.append(" (").append(p.getCategoryLabel()).append(")");
            sb.append(" - Stock: ").append(p.getStockQuantity());
            sb.append(" - Price: Rp ").append(p.price);
            sb.append("\n");
        }
    }
}
