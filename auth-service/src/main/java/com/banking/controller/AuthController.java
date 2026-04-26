package com.banking.controller;

import com.banking.dto.UserLoginRequest;
import com.banking.dto.UserSignupRequest;
import com.banking.dto.response.LoginResponse;
import com.banking.dto.response.ResponseMessage;
import com.banking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {


    private final UserService userService;


    @PostMapping("/signup")
    public ResponseEntity<ResponseMessage> save(@RequestBody UserSignupRequest userSignupRequest){
        userService.save(userSignupRequest);
        return ResponseEntity.ok(new ResponseMessage("User is created"));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> save(@RequestBody UserLoginRequest request){
       LoginResponse token= userService.login(request);
        return ResponseEntity.ok(token);
    }




}
