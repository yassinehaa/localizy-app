package org.localyzi.api.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {

    private Long id;

    private String name;

    private String email;

    private String phoneNumber;

    private List<String> services;

    private String resauxLink;

    private int experience;

    private String about;

    private String location;

    private String profileImage;

    private String password;

    private LocalDateTime createdAt;
}
