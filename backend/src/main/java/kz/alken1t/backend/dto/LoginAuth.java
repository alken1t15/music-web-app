package kz.alken1t.backend.dto;

import lombok.*;

import java.time.LocalDate;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class LoginAuth {
    private String login;
    private String password;
    private LocalDate date;

}