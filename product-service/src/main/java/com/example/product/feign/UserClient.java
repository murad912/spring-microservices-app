package com.example.product.feign;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "user-service", url = "${user-service.url}") // Uses property for URL
public interface UserClient {

    // Example of calling a public endpoint on User Service
    // In a real app, you might pass the JWT token to authenticate the call
    // @RequestHeader("Authorization") String authorizationHeader
    @GetMapping("/all")
    String getPublicContentFromUserService();

    // Example of calling a protected endpoint, requiring JWT token to be forwarded
    @GetMapping("/user")
    String getUserContentFromUserService(@RequestHeader("Authorization") String authorizationHeader);

    @GetMapping("/admin")
    String getAdminContentFromUserService(@RequestHeader("Authorization") String authorizationHeader);
}