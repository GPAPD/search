package com.pravix.search.controllers;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/product")
@CrossOrigin
public class ProductController {
    @GetMapping("/get")
    public String get(){
        return "Hello Akash";
    }
}
