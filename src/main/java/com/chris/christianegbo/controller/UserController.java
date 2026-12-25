package com.chris.christianegbo.controller;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.chris.christianegbo.model.User;
import com.chris.christianegbo.repository.CustomerRepository;
import com.chris.christianegbo.repository.UserRepository;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public UserController(UserRepository userRepository, CustomerRepository customerRepository) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }


    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User currentUser = userRepository.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("customers", customerRepository.findAll());
         model.addAttribute("customer", customerRepository.count());
        return "user/user-dashboard";
    }
    // 2. User View Page (Single profile view)
   // @GetMapping("/{id}")
    //public String viewUser(@PathVariable Long id, Model model) {
       // User user = userRepository.findById(id).orElseThrow();
       // model.addAttribute("user", user);
        //return "upload-image";
    //}

}
