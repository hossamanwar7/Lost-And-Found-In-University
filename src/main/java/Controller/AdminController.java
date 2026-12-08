package Controller;

import Service.AdminService;
import Service.AdminService.UserSummary;

import  model.Item;
import  model.LostReport;
import model.FoundReport;
import  model.Claim;

import java.util.List;

public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {

        if (adminService == null) {
            throw new IllegalArgumentException(
                    "AdminService cannot be null"
            );
        }

        this.adminService = adminService;
    }


    // USERS MANAGEMENT

    public List<UserSummary> getAllUsers(int adminID) {
        return adminService.getAllUsers(adminID);
    }

    public UserSummary getUserById(
            int adminID,
            int targetUserID
    ) {
        return adminService.getUserById(
                adminID,
                targetUserID
        );
    }

    public void deactivateUser(
            int adminID,
            int targetUserID
    ) {
        adminService.deactivateUser(
                adminID,
                targetUserID
        );
    }

    public void activateUser(
            int adminID,
            int targetUserID
    ) {
        adminService.activateUser(
                adminID,
                targetUserID
        );
    }


    // ITEMS MANAGEMENT

    public List<Item> getAllItems(int adminID) {
        return adminService.getAllItems(adminID);
    }

     // LOST REPORTS MANAGEMENT

    public List<LostReport> getAllLostReports(int adminID) {
        return adminService.getAllLostReports(adminID);
    }


    // FOUND REPORTS MANAGEMENT

    public List<FoundReport> getAllFoundReports(int adminID) {

        return adminService.getAllFoundReports(adminID);
    }


    // CLAIMS MANAGEMENT

    public List<Claim> getAllClaims(int adminID) {
        return adminService.getAllClaims(adminID);
    }
}