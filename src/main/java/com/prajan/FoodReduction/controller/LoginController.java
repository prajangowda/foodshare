package com.prajan.FoodReduction.controller;

import com.prajan.FoodReduction.DTO.LoginRequest;
import com.prajan.FoodReduction.DTO.LoginResponse;
import com.prajan.FoodReduction.DTO.SingupRequest;
import com.prajan.FoodReduction.authService.AuthService;
import com.prajan.FoodReduction.enums.Role;
import com.prajan.FoodReduction.model.UserIn;
import com.prajan.FoodReduction.repository.UserInRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
@Slf4j
public class LoginController {

    @Autowired
    private UserInRepository userrepo;

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest dto) {
        log.info("logging in");
        LoginResponse response = authService.login(dto);
        return ResponseEntity.ok(response);
    }

    //signUp
    @PostMapping("/signup")
    public String signUpDonor(@RequestBody SingupRequest signupdto) {
        log.info("Singing in");
        return  authService.signup(signupdto);
    }


    @GetMapping("/t1")
    public String get()
    {
        return "active";
    }

}
