package org.dpp.backend.passport;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recycler/passports")
public class RecyclerPassportController {
    private final PassportService passportService;

    public RecyclerPassportController(PassportService passportService) {
        this.passportService = passportService;
    }

    @PostMapping("/{passportId}/waste")
    public Passport reportWaste(@PathVariable
                                String passportId,
                                Authentication authentication
    ) {
        return passportService.reportWaste
                (passportId, authentication.getName());
    }
}
