package com.eshop.catalog.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Port of AccountController. Credential checks, sign-in and sign-out are handled by Spring Security
 * (see SecurityConfiguration); this controller only renders the views.
 */
@Controller
@RequestMapping("/Account")
public class AccountController {

    @GetMapping("/Login")
    public String login(@RequestParam(required = false) String error, Model model) {
        model.addAttribute("title", "Log in");
        model.addAttribute("loginError", error != null);
        return "account/login";
    }

    @GetMapping("/AccessDenied")
    public String accessDenied(Model model) {
        model.addAttribute("title", "Access denied");
        return "account/access-denied";
    }
}
