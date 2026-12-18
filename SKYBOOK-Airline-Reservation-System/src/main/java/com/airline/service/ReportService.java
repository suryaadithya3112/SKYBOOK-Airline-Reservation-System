package com.airline.service;

import com.airline.dao.ReportDAO;
import com.airline.model.RevenueReport;

import java.sql.SQLException;

/**
 * Service for revenue reporting and booking analytics.
 */
public class ReportService {

    private final ReportDAO reportDAO;

    public ReportService() {
        this.reportDAO = new ReportDAO();
    }

    public ReportService(ReportDAO reportDAO) {
        this.reportDAO = reportDAO;
    }

    public RevenueReport generateReport() throws SQLException {
        return reportDAO.getRevenueReport();
    }
}
