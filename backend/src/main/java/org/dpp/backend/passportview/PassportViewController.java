package org.dpp.backend.passportview;

import org.dpp.backend.productmodel.ModelImage;
import org.dpp.backend.template.Visibility;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/view/passports")
public class PassportViewController {

    private final PassportViewService passportViewService;

    public PassportViewController(PassportViewService passportViewService) {
        this.passportViewService = passportViewService;
    }

    @GetMapping("/{passportId}")
    public PassportViewDto getPassportView(@PathVariable String passportId,
                                           Authentication authentication) {
        return passportViewService.getPassportView(passportId, visibilityOf(authentication));
    }

    private Visibility visibilityOf(Authentication authentication) {
        if (authentication == null) {
            return Visibility.PUBLIC;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_RECYCLER".equals(authority.getAuthority())
                    || "ROLE_SECOND_LIFE".equals(authority.getAuthority())) {
                return Visibility.RECYCLER;
            }
            if ("ROLE_AUTHORITY".equals(authority.getAuthority())) {
                return Visibility.AUTHORITY;
            }
        }
        return Visibility.PUBLIC;
    }

    @GetMapping("/{passportId}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable String passportId) {
        ModelImage image = passportViewService.getImage(passportId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .body(image.content().getData());
    }
}
