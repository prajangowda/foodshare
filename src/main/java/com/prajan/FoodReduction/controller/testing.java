package com.prajan.FoodReduction.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class testing {

    @GetMapping("/test/t1")
    public String get()
    {
        return "active";
    }
}
