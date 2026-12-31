package com.techcare.techcare;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/departments")
    public String departments() {
        return "departments";
    }

    @GetMapping("/medical")
    public String medical() {
        return "medical";
    }

    @GetMapping("/surgical")
    public String surgical() {
        return "surgical";
    }

    @GetMapping("/womens-childrens")
    public String womensChildrens() {
        return "womens-childrens";
    }

    @GetMapping("/diagnostic")
    public String diagnostic() {
        return "diagnostic";
    }

    @GetMapping("/emergency-critical-care")
    public String emergencyCriticalCare() {
        return "emergency-critical-care";
    }

    @GetMapping("/other-specialists")
    public String otherSpecialists() {
        return "other-specialists";
    }

    @GetMapping("/staff/login")
    public String staffLogin() {
        return "staff-login";
    }

}