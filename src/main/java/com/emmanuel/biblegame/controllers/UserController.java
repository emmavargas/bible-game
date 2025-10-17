package com.emmanuel.biblegame.controllers;

import com.emmanuel.biblegame.dtos.RegisterRequest;
import com.emmanuel.biblegame.dtos.profile.PasswordUpdateRequestDto;
import com.emmanuel.biblegame.dtos.profile.ProfileData;
import com.emmanuel.biblegame.dtos.profile.ProfileUpdateRequestDto;
import com.emmanuel.biblegame.entities.User;
import com.emmanuel.biblegame.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/api")
public class  UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        User user = userService.saveUser(registerRequest);
        Map<String, Object> response = Map.of("message", user);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/profile-data")
    public ResponseEntity<?> getProfileData(){
        ProfileData profileData = userService.getProfileData();
        return ResponseEntity.ok().body(profileData);
    }

    @PostMapping("/update-profile")
    public ResponseEntity<?> updateProfile(@RequestBody ProfileUpdateRequestDto profileUpdateRequestDto) {
        ProfileData profileData = userService.updateProfileData(profileUpdateRequestDto);
        return ResponseEntity.ok().body(profileData);

    }

    @PostMapping("/update-password")
    public ResponseEntity<?> updatePassword(@RequestBody PasswordUpdateRequestDto passwordUpdateRequestDto) {
        userService.updatePassword(passwordUpdateRequestDto);
        Map<String, String> response = Map.of("message", "Password updated successfully");
        return ResponseEntity.ok().body(response);
    }

}
