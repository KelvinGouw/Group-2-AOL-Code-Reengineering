package com.binus.legacystore;

import java.util.List;

final class CustomerReport extends ReportTemplate<Customer> {
    CustomerReport() {
        super("            CUSTOMER REPORT                         ");
    }

    @Override
    protected void appendBody(StringBuilder sb, List<Customer> customers) {
        int totalCustomers = customers.size();
        int activeCustomers = 0;
        int regularCount = 0;
        int memberCount = 0;
        int vipCount = 0;
        int corporateCount = 0;

        for (Customer c : customers) {
            if (c.isActive) activeCustomers++;
            if (c.policy() == CustomerPolicy.REGULAR) regularCount++;
            else if (c.policy() == CustomerPolicy.MEMBER) memberCount++;
            else if (c.policy() == CustomerPolicy.VIP) vipCount++;
            else if (c.policy() == CustomerPolicy.CORPORATE) corporateCount++;
        }

        sb.append("Total Customers: ").append(totalCustomers).append("\n");
        sb.append("Active Customers: ").append(activeCustomers).append("\n");
        sb.append("  Regular: ").append(regularCount).append("\n");
        sb.append("  Member: ").append(memberCount).append("\n");
        sb.append("  VIP: ").append(vipCount).append("\n");
        sb.append("  Corporate: ").append(corporateCount).append("\n\n");

        sb.append("Customer List:\n");
        sb.append("----------------------------------------------------\n");
        for (Customer c : customers) {
            sb.append(c.id).append(" - ").append(c.name);
            sb.append(" (").append(c.getCustomerTypeLabel()).append(")");
            sb.append(" - Spent: Rp ").append(c.getTotalSpent());
            sb.append("\n");
        }
    }
}
