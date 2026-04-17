package com.example.backend.controller;

import com.example.backend.dto.response.ProfileResponse;
import com.example.backend.service.ProfileService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;

@RestController 
@RequestMapping("/api/profile") 
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;
    private final UserRepository userRepository;

    //xem profile + lịch sử hoạt động
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile(Authentication authentication) {
        String username = authentication.getName();
        ProfileResponse response = profileService.getProfileByUserName(username);
        return ResponseEntity.ok(response);
    }
}