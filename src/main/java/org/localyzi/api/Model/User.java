package org.localyzi.api.Model;



import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;

import lombok.Getter;

import lombok.NoArgsConstructor;

import lombok.Setter;



import java.time.LocalDateTime;

import java.util.List;



@Setter

@Getter

@Entity

@Table(name = "users")

@AllArgsConstructor

@NoArgsConstructor

public class User {

    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;


    private String name;

    private String email;

    private String phoneNumber;

    @ElementCollection(fetch = FetchType.LAZY)

    @CollectionTable(name = "user_services", joinColumns = @JoinColumn(name = "user_id"))

    private List<String> services;

    private String resauxLink;

    private int experience;

    private String about;

    private String location;

    private String profileImage;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)

    private Role role;

    private String keycloakUserId;



    @OneToMany(mappedBy = "clientUser", cascade = CascadeType.ALL, orphanRemoval = true)

    @JsonManagedReference("client-ratings")

    private List<Rating> ratings;


}
