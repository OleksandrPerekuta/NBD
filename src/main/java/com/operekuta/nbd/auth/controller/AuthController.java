package com.operekuta.nbd.auth.controller;

import com.operekuta.nbd.auth.dto.RegistrationRequest;
import com.operekuta.nbd.auth.exception.DuplicateUsernameException;
import com.operekuta.nbd.auth.service.AuthService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
@RequestMapping
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    @Operation(summary = "Open the login page")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    @Operation(summary = "Open the registration page")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registrationRequest")) {
            model.addAttribute("registrationRequest", new RegistrationRequest());
        }
        return "register";
    }

    @PostMapping("/register")
    @Operation(summary = "Register a user")
    public String register(
            @Valid @ModelAttribute("registrationRequest") RegistrationRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            authService.register(request.getUsername(), request.getPassword());
        } catch (DuplicateUsernameException exception) {
            bindingResult.rejectValue("username", "duplicate", "This username is already registered.");
            return "register";
        }

        return "redirect:/login?registered";
    }

}
