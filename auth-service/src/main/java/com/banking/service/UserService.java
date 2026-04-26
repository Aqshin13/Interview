package com.banking.service;


import com.banking.dao.UserRepository;
import com.banking.dto.Customer;
import com.banking.dto.UserLoginRequest;
import com.banking.dto.UserSignupRequest;
import com.banking.dto.response.LoginResponse;
import com.banking.entity.User;
import com.banking.exception.AuthException;
import com.banking.exception.CustomerNotFound;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    @Qualifier("customerClient")
    private final RestClient customerClient;
    private final JwtTokenService jwtTokenService;

    public UserService(UserRepository userRepository, RestClient customerClient, JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.customerClient = customerClient;
        this.jwtTokenService = jwtTokenService;
    }

    public void save(UserSignupRequest userSignupRequest){
        Customer response = customerClient.get()
                .uri("/api/v1/customer/gsm/{gsm}", userSignupRequest.gsm())
                .retrieve()
                .body(Customer.class);
        if(response==null){
            throw new CustomerNotFound("Customer is not found");
        }
        userRepository.save(User.builder()
                        .gsm(userSignupRequest.gsm())
                        .password(userSignupRequest.password())
                        .customerId(response.id())
                .build());

    }


    public LoginResponse login(UserLoginRequest request) {
       Optional<User> user= userRepository.findByGsm(request.gsm());
       if (user.isEmpty()){
          throw new AuthException("Unauthorized");
       }
       if (!user.get().getPassword().equals(request.password())){
           throw new AuthException("Unauthorized");
       }
       return   new LoginResponse(jwtTokenService.createToken(user.get()));

    }
}
