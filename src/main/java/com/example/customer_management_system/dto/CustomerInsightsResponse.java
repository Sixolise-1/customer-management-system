package com.example.customer_management_system.dto;

import java.util.List;
import java.util.Map;

public record CustomerInsightsResponse(
        long totalCustomers,
        Map<String, Long> byStatus,
        long newCustomersLast30Days,
        List<CompanyCount> topCompanies
) {
    public record CompanyCount(String company, long count) {}
}