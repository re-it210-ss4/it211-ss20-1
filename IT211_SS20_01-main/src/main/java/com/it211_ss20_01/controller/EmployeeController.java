package com.it211_ss20_01.controller;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @GetMapping
    public List<String> employees() {

        return List.of(
                "Nguyen Van A",
                "Tran Van B",
                "Le Thi C"
        );
    }
}