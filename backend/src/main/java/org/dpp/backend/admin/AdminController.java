package org.dpp.backend.admin;

import org.dpp.backend.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/applications")
    public List<ApplicationResponseDto> getApplications() {
        return adminService.getPendingApplications();
    }

    @PutMapping("/applications/{id}/approve")
    public void approve(@PathVariable String id) {
        adminService.approve(id);
    }

    @PutMapping("/applications/{id}/reject")
    public void reject(@PathVariable String id) {
        adminService.reject(id);
    }
}
