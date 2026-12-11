package org.dpp.backend.passportview;

import org.dpp.backend.template.Visibility;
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
            if (authority.getAuthority().equals("ROLE_RECYCLER")) {
                return Visibility.RECYCLER;
            }
            if (authority.getAuthority().equals("ROLE_AUTHORITY")) {
                return Visibility.AUTHORITY;
            }
        }
        return Visibility.PUBLIC;
    }
}
