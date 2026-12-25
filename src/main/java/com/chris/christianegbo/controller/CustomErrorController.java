package com.chris.christianegbo.controller;


import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;


@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        String errorTitle = "Unexpected Error";
        String errorMessage = "Something went wrong on our end. Please try again later.";
        int statusCode = 500;

        if (status != null) {
            statusCode = Integer.parseInt(status.toString());

            switch (statusCode) {
                case 404 -> {
                    errorTitle = "Page Not Found";
                    errorMessage = "The page you are looking for might have been removed, had its name changed, or is temporarily unavailable.";
                }
                case 403 -> {
                    errorTitle = "Access Denied";
                    errorMessage = "You do not have permission to view this resource.";
                }
                case 500 -> {
                    errorTitle = "Internal Server Error";
                    errorMessage = "The server encountered an internal error or misconfiguration and was unable to complete your request.";
                }
                default -> { }
            }
        }

        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorTitle", errorTitle);
        model.addAttribute("errorMessage", errorMessage);

        return "error";
    }
}
