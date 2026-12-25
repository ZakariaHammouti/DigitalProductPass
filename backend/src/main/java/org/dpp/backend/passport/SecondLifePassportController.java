package org.dpp.backend.passport;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/second-life/passports")
public class SecondLifePassportController {
    private final PassportService passportService;

    public SecondLifePassportController(PassportService passportService) {
        this.passportService = passportService;
    }

    @PostMapping("/{passportId}/follow-up")
    public Passport createFollowUpPassport(@RequestBody
                                           @Valid
                                           CreateFollowUpPassportRequestDto dto,
                                           @PathVariable
                                           String passportId,
                                           Authentication authentication
    ) {
        return passportService.createFollowUpPassport
                (dto, passportId, authentication.getName());
    }
}
