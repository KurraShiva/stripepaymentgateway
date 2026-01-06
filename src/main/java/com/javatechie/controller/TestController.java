package com.javatechie.controller;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Balance;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @Value("${stripe.secretKey}")
    private String secretKey;
    
    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
    }
    
    @GetMapping("/stripe")
    public ResponseEntity<String> testStripe() {
        try {
            Balance balance = Balance.retrieve();
            return ResponseEntity.ok("Stripe connection successful! Balance object retrieved.");
        } catch (StripeException e) {
            return ResponseEntity.status(500)
                .body("Stripe connection failed: " + e.getMessage() + 
                      "\nCode: " + e.getCode() + 
                      "\nType: " + (e.getStripeError() != null ? e.getStripeError().getType() : "Unknown"));
        }
    }
    
    @PostMapping("/minimal-checkout")
    public ResponseEntity<?> minimalCheckout() {
        try {
            log.info("Testing minimal Stripe session creation...");
            
            // Create a very simple session
            SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("https://example.com/success")
                .setCancelUrl("https://example.com/cancel")
                .addLineItem(
                    SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(
                            SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("usd")
                                .setUnitAmount(1000L) // $10.00
                                .setProductData(
                                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName("Test Product")
                                        .build())
                                .build())
                        .build())
                .build();
            
            log.info("Creating session with params...");
            Session session = Session.create(params);
            log.info("Session created: {}", session.getId());
            
            return ResponseEntity.ok()
                .body("SUCCESS! Session ID: " + session.getId() + 
                      "\nURL: " + session.getUrl());
                
        } catch (StripeException e) {
            log.error("Stripe Exception: {}", e.getMessage(), e);
            return ResponseEntity.status(500)
                .body("ERROR: " + e.getMessage() + 
                      "\nCode: " + e.getCode() + 
                      "\nType: " + (e.getStripeError() != null ? e.getStripeError().getType() : "null"));
        }
    }
}