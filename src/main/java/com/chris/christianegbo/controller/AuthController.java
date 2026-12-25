package com.chris.christianegbo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.chris.christianegbo.dto.ProfileUpdateDto;
import com.chris.christianegbo.model.User;
import com.chris.christianegbo.model.UserRegistrationDto;
import com.chris.christianegbo.repository.UserRepository;
import com.chris.christianegbo.security.CustomUserDetails;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "register";
    }


    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto dto,
            BindingResult result,
            Model model) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            result.rejectValue("email", "error.user", "An account with this email already exists.");
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.user", "Passwords do not match.");
        }

        if (result.hasErrors()) {
            return "register";
        }

        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole("ROLE_USER"); // Assign default role

        userRepository.save(user);
        return "redirect:/login?registered=true";
    }


    @GetMapping("/profile")
    public String editProfilePage(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        ProfileUpdateDto dto = new ProfileUpdateDto();
        dto.setFirstName(currentUser.getFirstName());
        dto.setLastName(currentUser.getLastName());

        model.addAttribute("profile", dto);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profile") ProfileUpdateDto dto,
            BindingResult result,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (result.hasErrors()) {
            return "profile";
        }

        // 1. Update database record
        User user = userRepository.findByEmail(currentUser.getUsername()).orElseThrow();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        userRepository.save(user);

        // 2. Update active security session principal
        currentUser.updateNames(dto.getFirstName(), dto.getLastName());

        return "redirect:/profile?updated=true";
    }


}
