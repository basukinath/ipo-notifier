package com.ipodigest.notifier.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Hidden
public class SwaggerController {
    
    @GetMapping("/")
    public String redirectToSwagger() {
        return "redirect:/swagger-ui.html";
    }
    
    @GetMapping("/docs")
    public String redirectToDocs() {
        return "redirect:/swagger-ui.html";
    }
}