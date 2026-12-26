package org.dpp.backend.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    // React-Routen beim direkten Aufruf/Neuladen an index.html weitergeben,
    // damit React Router die Seite anzeigt statt 404 vom Backend
    @GetMapping({
            "/about", "/login", "/register", "/profil",
            "/recycler", "/authority",
            "/admin/**", "/manufacturer/**", "/p/**",
            "/change-password", "forgot-password", "/second-life"
    })
    public String forwardToFrontend() {
        return "forward:/index.html";
    }
}
