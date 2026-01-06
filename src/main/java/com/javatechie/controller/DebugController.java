package com.javatechie.controller;

import com.javatechie.dto.ProductRequest;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/debug")
@Slf4j
public class DebugController {
    
    @Value("${stripe.secretKey}")
    private String secretKey;
    
    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
        log.info("Stripe API Key first 10 chars: {}", 
            secretKey != null && secretKey.length() > 10 ? 
            secretKey.substring(0, 10) + "..." : "null or too short");
    }
    
    @PostMapping("/test-session")
    public String testSessionCreation(@RequestBody ProductRequest request) {
        try {
            log.info("Testing session creation with: {}", request);
            
            SessionCreateParams.LineItem.PriceData.ProductData productData = 
                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                    .setName(request.getName())
                    .build();
            
            SessionCreateParams.LineItem.PriceData priceData = 
                SessionCreateParams.LineItem.PriceData.builder()
                    .setCurrency("usd")
                    .setUnitAmount(request.getAmount())
                    .setProductData(productData)
                    .build();
            
            SessionCreateParams.LineItem lineItem = 
                SessionCreateParams.LineItem.builder()
                    .setQuantity(request.getQuantity())
                    .setPriceData(priceData)
                    .build();
            
            SessionCreateParams params = 
                SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl("http://localhost:8080/success")
                    .setCancelUrl("http://localhost:8080/cancel")
                    .addLineItem(lineItem)
                    .build();
            
            log.info("Attempting to create Stripe session...");
            Session session = Session.create(params);
            log.info("Session created: {}", session != null ? session.getId() : "NULL");
            
            if (session != null) {
                return "Success! Session ID: " + session.getId();
            } else {
                return "Failed! Session is null";
            }
            
        } catch (Exception e) {
            log.error("Debug error: {}", e.getMessage(), e);
            return "Error: " + e.getMessage() + "\n" + 
                   "Class: " + e.getClass().getName() + "\n" +
                   "Stack Trace: " + e.getStackTrace()[0];
        }
    }
}