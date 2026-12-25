package com.chris.christianegbo.controller;


import java.security.Principal;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.chris.christianegbo.model.User;
import com.chris.christianegbo.repository.CustomerRepository;
import com.chris.christianegbo.repository.UserRepository;
import com.chris.christianegbo.security.CustomUserDetails;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;


    public AdminController(UserRepository userRepository,  CustomerRepository customerRepository) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;

    }


    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("customers", customerRepository.count());
        model.addAttribute("usercount", userRepository.count());
        return "admin/admin-dashboard";
    }

    @PostMapping("/users/{id}/toggle-role")
    public String toggleUserRole(@PathVariable("id") Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        User targetUser = userRepository.findById(id).orElseThrow();

        // Prevent an admin from accidentally removing their own admin rights
        if (!targetUser.getEmail().equals(currentUser.getUsername())) {
            String newRole = targetUser.getRole().equals("ROLE_ADMIN") ? "ROLE_USER" : "ROLE_ADMIN";
            targetUser.setRole(newRole);
            userRepository.save(targetUser);
        }

        return "redirect:/admin/dashboard?roleUpdated=true";
    }

    // 5. Delete Mapping (Removes user, DB BLOB, and Local Disk File)
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        User targetUser = userRepository.findById(id).orElseThrow();


        // Prevent self-deletion
        if (targetUser.getEmail().equals(currentUser.getUsername())) {
            return "redirect:/admin/userdetails";

        } 
        userRepository.delete(targetUser);
        return "redirect:/admin/dashboard?deleted=true";
     }


    @GetMapping("/userdetails")
    public String adminDashboard(@RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "role", required = false) String role,
            Model model,
            Principal principal) {
        List<User> users = userRepository.searchAndFilterUsers(keyword, role);
        model.addAttribute("users", users);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedRole", role);
        model.addAttribute("currentAdminEmail", principal.getName());
        return "admin/userdetails";
    }

    @PostMapping("/admin/users/toggle-role/{id}")
    public String toggleUserRole(@PathVariable Long id, Principal principal) {
        userRepository.findById(id).ifPresent(user -> {
            // Prevent the logged-in admin from demoting themselves
            if (!user.getEmail().equals(principal.getName())) {
                String newRole = "ROLE_ADMIN".equals(user.getRole()) ? "ROLE_USER" : "ROLE_ADMIN";
                user.setRole(newRole);
                userRepository.save(user);
            }
        });
        return "redirect:/userdetails?roleUpdated";
    }

    @GetMapping("/userprofile")
    public String usersProfile( Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/userprofile";
    }

}
