package com.chris.christianegbo.controller;


import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.chris.christianegbo.model.FileRecord;
import com.chris.christianegbo.model.User;
import com.chris.christianegbo.repository.FileRecordRepository;
import com.chris.christianegbo.repository.UserRepository;



@Controller
@RequestMapping("/images")
public class ImageUploadController {

    private final FileRecordRepository fileRecordRepository;
    private final UserRepository userRepository;
    private static final List<String> ALLOWED_MIME_TYPES = List.of("image/jpeg", "image/png", "image/webp");
    private static final List<String> ALLOWED_EXTENSIONS = List.of(".jpg", ".jpeg", ".png", ".webp");


    public ImageUploadController(UserRepository userRepository,FileRecordRepository fileRecordRepository) {
        this.userRepository = userRepository;
        this.fileRecordRepository = fileRecordRepository;

    }

    @GetMapping("/upload")
    public String showUploadPage(@RequestParam(required = false) Long userId, Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("selectedUserId", userId);
        return "upload-image";
    }

    @PostMapping("/upload")
    public String handleImageUpload(@RequestParam("userId") Long userId,
                                    @RequestParam("imageFile") MultipartFile file,
                                    Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("selectedUserId", userId);

        // 1. Validate empty file
        if (file.isEmpty()) {
            model.addAttribute("error", "Please select an image file to upload.");
            return "upload-image";
        }

        // 2. Validate MIME type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            model.addAttribute("error", "Invalid file type. Only JPG, PNG, and WebP images are allowed.");
            return "upload-image";
        }

        // 3. Validate file extension
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !hasValidExtension(originalFilename)) {
            model.addAttribute("error", "Invalid file extension. Allowed extensions: .jpg, .jpeg, .png, .webp");
            return "upload-image";
        }
        long filesize = file.getSize();
        if (filesize > 5 * 1024 * 1024) {
            model.addAttribute("error", "The file is too large");
            return "upload-image";
        }

        try {

            // Sanitize and generate unique filename
            String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            String safeFilename = UUID.randomUUID() + extension;


            // Update user and delete previous image if one existed
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + userId));

            FileRecord newProfileImage = new FileRecord(
                    safeFilename,
                    file.getContentType(),
                    null,
                    file.getBytes()
            );

            user.setProfileImage(newProfileImage);
            userRepository.save(user);

            return "redirect:/admin/userdetails";
        } catch (IOException e) {
            model.addAttribute("error", "Failed to upload image: " + e.getMessage());
            return "upload-image";
        }
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<byte[]> serveImage(@PathVariable Long id) {
        FileRecord fileRecord = fileRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid image Id:" + id));

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fileRecord.getContentType()))
                .body(fileRecord.getData());
    }
    private boolean hasValidExtension(String filename) {
        String lower = filename.toLowerCase();
        return ALLOWED_EXTENSIONS.stream().anyMatch(lower::endsWith);
    }


}
