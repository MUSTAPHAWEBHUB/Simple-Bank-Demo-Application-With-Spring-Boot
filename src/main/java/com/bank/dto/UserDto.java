package com.bank.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)

public class UserDto {
    private String firstname;
    private String lastname;
    private String username;

    private Integer age;
    private LocalDate dob;
    private String tel;

    private String password;
    private String gender;
    private String tag;
    private List<String> roles;
}
