
package com.hcl.spring_demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ProductController {

    @GetMapping("/products")

    @ResponseBody
    public String getProducts() {

        return "Welcome to BC... shopping mall";

    }
}