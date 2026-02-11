package com.krish.arms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// MainController.java
// This controller provides routes for the booking selection and weight calculator pages.
// It is used for rendering static user pages in the airline booking system.

@Controller
public class MainController {

    @GetMapping("/booking")
    public String booking() {
        return "User/select";
    }

    @GetMapping("/weight-calculator")
    public String weightCalculator() {
        return "User/weight-calculator";
    }
}