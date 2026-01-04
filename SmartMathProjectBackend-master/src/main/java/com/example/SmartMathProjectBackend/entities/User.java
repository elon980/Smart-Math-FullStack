package com.example.SmartMathProjectBackend.entities;

import com.example.SmartMathProjectBackend.entities.superClasses.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User extends BaseEntity {


    @Column
    private String email;
    @Column
    private String token;
    @Column
    private String firstName;
    @Column
    private String lastName;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private Boolean isAdmin;

    @JsonIgnore
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Progress progress;

    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserHistory> userHistories = new ArrayList<>();


}
