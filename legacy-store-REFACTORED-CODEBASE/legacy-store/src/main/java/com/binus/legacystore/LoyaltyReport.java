package com.binus.legacystore;

import java.util.List;

final class LoyaltyReport extends ReportTemplate<Customer> {
    LoyaltyReport() {
        super("              LOYALTY REPORT                        ");
    }

    @Override
    protected void appendBody(StringBuilder sb, List<Customer> customers) {
        for (Customer customer : customers) {
            if (!customer.isActive) continue;
            sb.append(customer.id).append(" - ").append(customer.name)
                    .append(" - Balance: ").append(customer.getLoyaltyPoints())
                    .append(" - Lifetime earned: ").append(customer.getLifetimeEarned())
                    .append(" - Lifetime redeemed: ").append(customer.getLifetimeRedeemed()).append("\n");
        }
    }
}
