package org.dpp.backend.passport;

import jakarta.validation.Valid;
import org.dpp.backend.exceptions.InvalidCsvException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/passports")
public class PassportController {

    private final PassportService passportService;

    public PassportController(PassportService passportService) {
        this.passportService = passportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Passport createPassport(@Valid
                                   @RequestBody
                                   CreatePassportRequestDto requestDto,
                                   Authentication authentication
    ) {
        return passportService.createPassport
                (requestDto, authentication.getName());
    }

    @GetMapping()
    public List<PassportOverviewDto> getOwnProductPassports(Authentication authentication) {
        return passportService.getOwnProductPassports(authentication.getName());
    }

    @GetMapping("/{passportId}")
    public Passport getOwnProductPassport(@PathVariable
                                          String passportId,
                                          Authentication authentication) {
        return passportService.getOwnProductPassport(passportId, authentication.getName());
    }

    @PutMapping("/{passportId}")
    public void updatePassport(@PathVariable String passportId,
                               @Valid
                               @RequestBody
                               UpdatePassportRequestDto dto,
                               Authentication authentication) {
        passportService.updatePassport(passportId, dto, authentication.getName());
    }

    @DeleteMapping("/{passportId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePassport(@PathVariable
                               String passportId,
                               Authentication authentication) {
        passportService.deletePassport(passportId, authentication.getName());
    }

    @GetMapping("/{passportId}/validation")
    public Map<String, List<String>> validatePassport(@PathVariable
                                                      String passportId,
                                                      Authentication authentication) {
        return passportService.validatePassport(passportId,
                authentication.getName());
    }

    @PostMapping("/{passportId}/publish")
    public Passport publishPassport(@PathVariable String passportId,
                                    Authentication authentication) {
        return passportService.publishPassport(passportId, authentication.getName());
    }

    @GetMapping(value = "/{passportId}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] getQrCode(@PathVariable String passportId, Authentication authentication) {
        return passportService.getQrCode(passportId, authentication.getName());
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    public int importPassports(@RequestParam("file") MultipartFile file,
                               @RequestParam String modelId,
                               Authentication authentication) {
        try {
            return passportService.importPassports(
                    file.getBytes(),
                    modelId,
                    authentication.getName());
        } catch (IOException e) {
            throw new InvalidCsvException();
        }
    }
}
