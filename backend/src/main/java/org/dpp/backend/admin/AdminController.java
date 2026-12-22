package org.dpp.backend.admin;

import jakarta.validation.Valid;
import org.dpp.backend.adminlogs.AdminAction;
import org.dpp.backend.adminlogs.AdminActionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AdminActionService adminActionService;

    public AdminController(AdminService adminService,
                           AdminActionService adminActionService) {
        this.adminService = adminService;
        this.adminActionService = adminActionService;
    }

    @GetMapping("/applications")
    public List<ApplicationResponseDto> getApplications() {
        return adminService.getPendingApplications();
    }

    @PutMapping("/applications/{id}/reject")
    public void reject(@PathVariable String id) {
        adminService.reject(id);
    }

    @GetMapping("/users")
    public List<UserResponseDto> getAllUsers() {
        return adminService.getAllUsers();
    }

    //Sperren
    @PutMapping("/users/{id}/lock")
    public void lockUser(@PathVariable String id) {
        adminService.lockUser(id);
    }

    //Entsperren
    @PutMapping("/users/{id}/unlock")
    public void unlockUser(@PathVariable String id) {
        adminService.unlockUser(id);
    }

    @PostMapping("/authorities")
    @ResponseStatus(HttpStatus.CREATED)
    public void createAuthority(@Valid
                                @RequestBody
                                CreateAuthorityRequestDto authorityRequestDto) {
        adminService.createAuthority(authorityRequestDto);
    }

    @PostMapping("/applications/{id}/activation-code")
    public ActivationCodeResponseDto createActivationCode(@PathVariable String id) {
        return new ActivationCodeResponseDto(adminService.createActivationCode(id));
    }

    @GetMapping("/applications/{id}/vat-check")
    public VatCheckResponseDto checkVatId(@PathVariable String id) {
        return new VatCheckResponseDto(adminService.checkVatId(id));
    }

    @GetMapping("/actions")
    public List<AdminAction> getActions() {
        return adminActionService.getActions();
    }

}
