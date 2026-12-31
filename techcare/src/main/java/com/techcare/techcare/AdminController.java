
package com.techcare.techcare;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @GetMapping("/admin/home")
    public String adminHome(Principal principal, Model model) {

        model.addAttribute("adminName", principal.getName());

        return "admin-home";
    }

    @GetMapping("/admin/doctors")
    public String doctorsPage(Principal principal, Model model) {

        model.addAttribute("adminName", principal.getName());

        return "admin-doctors";
    }

    @GetMapping("/admin/doctors/new")
    public String newDoctorPage(Principal principal, Model model) {

        model.addAttribute("adminName", principal.getName());

        return "new-doctor";
    }

}
