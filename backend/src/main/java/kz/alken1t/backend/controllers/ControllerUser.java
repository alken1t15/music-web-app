package kz.alken1t.backend.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/user")
public class ControllerUser {
    @GetMapping("/id")
    public String testController() {
        return "testController";
    }
}