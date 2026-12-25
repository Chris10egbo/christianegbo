package com.chris.christianegbo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebPagesController {

    @GetMapping({"/","/home"})
    public String homePage() {
        return "index";
    }

    @GetMapping("/about")
    public String aboutPage() {
        return "about";
    }

    @GetMapping("/contact")
    public String contactPage() {
        return "contact";
    }

    @GetMapping("/send-email")
    public String sendEmailPage() {
        return "send-email";
    }


    @GetMapping("/certification")
    public String certificationPage() {
        return "certification";
    }
    @GetMapping("/skills")
    public String skillsPage() {
        return "skills";
    }
    @GetMapping("/service")
    public String servicePage() {
        return "service";
    }

    @GetMapping("/viewmycv")
    public String mycvPage() {
        return "viewcv";
    }

    @GetMapping("/error")
    public String errorPage() {
        return "error";
    }
}
