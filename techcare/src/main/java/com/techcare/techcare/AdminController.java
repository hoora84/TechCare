
package com.techcare.techcare;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import com.techcare.techcare.entity.Doctor;
import com.techcare.techcare.service.DoctorService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class AdminController {

    private final DoctorService doctorService;

    private final Path uploadDirectory =
            Path.of("uploads", "doctors").toAbsolutePath().normalize();

    public AdminController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // Let the uploaded file be handled separately from the Doctor object.
    @InitBinder("doctor")
    public void initDoctorBinder(WebDataBinder binder) {
        binder.setDisallowedFields("profileImage");
    }

    @GetMapping("/admin/home")
    public String adminHome(
            java.security.Principal principal, Model model) {

        model.addAttribute("adminName", principal.getName());
        return "admin-home";
    }

    @GetMapping("/admin/doctors")
    public String doctorsPage(
            java.security.Principal principal, Model model) {

        model.addAttribute("adminName", principal.getName());
        model.addAttribute("doctors", doctorService.getAllDoctors());

        return "admin-doctors";
    }

    @GetMapping("/admin/doctors/new")
    public String newDoctorPage(
            java.security.Principal principal, Model model) {

        model.addAttribute("adminName", principal.getName());
        return "new-doctor";
    }

    @PostMapping("/admin/doctors/save")
    public String saveDoctor(
            @ModelAttribute Doctor doctor,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            @RequestParam(value = "profileImage", required = false)
                    MultipartFile profileImage,
            java.security.Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        model.addAttribute("adminName", principal.getName());

        if (!password.equals(confirmPassword)) {
            model.addAttribute(
                    "errorMessage",
                    "Password and Confirm Password do not match."
            );
            return "new-doctor";
        }

        String savedImagePath = null;

        try {
            // Save the image only if the admin selected one.
            if (profileImage != null && !profileImage.isEmpty()) {

                if (profileImage.getSize() > 5 * 1024 * 1024) {
                    model.addAttribute(
                            "errorMessage",
                            "Image size must not exceed 5 MB."
                    );
                    return "new-doctor";
                }

                String extension;

                String contentType = profileImage.getContentType();

                if ("image/jpeg".equalsIgnoreCase(contentType)) {
                    extension = ".jpg";
                } else if ("image/png".equalsIgnoreCase(contentType)) {
                    extension = ".png";
                } else if ("image/webp".equalsIgnoreCase(contentType)) {
                    extension = ".webp";
                } else {
                    model.addAttribute(
                            "errorMessage",
                            "Please upload a JPG, PNG or WEBP image."
                    );
                    return "new-doctor";
                }

                Files.createDirectories(uploadDirectory);

                String fileName = UUID.randomUUID() + extension;

                Path destination = uploadDirectory.resolve(fileName)
                        .normalize();

                if (!destination.startsWith(uploadDirectory)) {
                    throw new IOException("Invalid image destination.");
                }

                Files.copy(profileImage.getInputStream(), destination);

                savedImagePath = "/uploads/doctors/" + fileName;

                doctor.setProfileImage(savedImagePath);
            }

            doctorService.saveDoctor(doctor, password);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Doctor registered successfully!"
            );

            return "redirect:/admin/doctors";

        } catch (IllegalArgumentException exception) {

            deleteUploadedImage(savedImagePath);

            model.addAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "new-doctor";

        } catch (IOException exception) {

            deleteUploadedImage(savedImagePath);

            model.addAttribute(
                    "errorMessage",
                    "Unable to upload the profile image. Please try again."
            );

            return "new-doctor";
        }
    }

    private void deleteUploadedImage(String imagePath) {

        if (imagePath == null) {
            return;
        }

        try {
            String fileName = imagePath.substring(
                    imagePath.lastIndexOf('/') + 1
            );

            Path file = uploadDirectory.resolve(fileName).normalize();

            if (file.startsWith(uploadDirectory)) {
                Files.deleteIfExists(file);
            }

        } catch (IOException ignored) {
            // Do not hide the original registration error.
        }
    }

    @GetMapping("/admin/doctors/{id}")
    public String viewDoctor(
            @PathVariable Long id,
            java.security.Principal principal,
            Model model) {

        model.addAttribute("adminName", principal.getName());

        Doctor doctor = doctorService.getDoctorById(id);

        model.addAttribute("doctor", doctor);

        return "doctor-details";
    }
}
