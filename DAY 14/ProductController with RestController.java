
package com.hcl.spring_demo.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class ProductController {

    @GetMapping("/products")
    public String getProducts() {

        return "Welcome to HCL shopping mall";
    }
}
