package org.dpp.backend.passport;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/passports")
public class PassportController {

    private final PassportService passportService;

    public PassportController(PassportService passportService) {
        this.passportService = passportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createPassport(@Valid
                               @RequestBody
                               CreatePassportRequestDto requestDto,
                               Authentication authentication
    ) {

        passportService.createPassport
                (requestDto, authentication.getName());
    }
}
