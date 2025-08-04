package kz.alken1t.backend.controllers;

import com.fasterxml.jackson.annotation.JsonFormat;
import kz.alken1t.backend.dto.UserDTO;
import kz.alken1t.backend.service.ServiceUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@AllArgsConstructor
public class ControllerUser {
    private ServiceUser serviceUser;

    @GetMapping("/{id}")
    public ResponseEntity<?> profile(@PathVariable Long id) {
        UserDTO userDTO = serviceUser.findById(id);
        if (userDTO == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(userDTO);
    }
}