package Controller;

import Service.LostReportService;
import Service.FoundReportService;

import Service.LostReportRequest;
import Service.FoundReportRequest;

import  model.LostReport;
import  model.FoundReport;

import java.util.List;

public class ReportController {

    private final LostReportService lostReportService;
    private final FoundReportService foundReportService;

    public ReportController(
            LostReportService lostReportService,
            FoundReportService foundReportService
    ) {
        this.lostReportService = lostReportService;
        this.foundReportService = foundReportService;
    }


    // LOST REPORTS

    // Create Lost Report
    public LostReport createLostReport(LostReportRequest request) {

        return lostReportService.createReport(request);
    }

    // Get Lost Report By ID
    public LostReport getLostReportById(int reportId) {

        return lostReportService.getById(reportId);
    }

    // Get All Lost Reports
    public List<LostReport> getAllLostReports() {

        return lostReportService.getAll();
    }

    // Get My Lost Reports
    public List<LostReport> getMyLostReports(int userId) {

        return lostReportService.getMyReports(userId);
    }

    // Update Lost Report
    public void updateLostReport(int reportId, LostReportRequest request) {
        lostReportService.updateReport(reportId, request);
    }



    // FOUND REPORTS

    // Create Found Report
    public FoundReport createFoundReport(FoundReportRequest request) {
        return foundReportService.createReport(request);
    }

    // Get Found Report By ID
    public FoundReport getFoundReportById(int reportId) {

        return foundReportService.getById(reportId);
    }

    // Get All Found Reports
    public List<FoundReport> getAllFoundReports() {

        return foundReportService.getAll();
    }

    // Get My Found Reports
    public List<FoundReport> getMyFoundReports(int userId) {

        return foundReportService.getMyReports(userId);
    }

    // Update Found Report
    public void updateFoundReport(int reportId, FoundReportRequest request) {
        foundReportService.updateReport(reportId, request);
    }

    // Mark Found Item As Handed To Admin
    public void markHandedToAdmin(int reportId, int userId) {

        foundReportService.markHandedToAdmin(reportId, userId);
    }
}