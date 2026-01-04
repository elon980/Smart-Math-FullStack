package com.example.SmartMathProjectBackend.entities;


import com.example.SmartMathProjectBackend.entities.superClasses.BaseEntity;
import com.example.SmartMathProjectBackend.enums.Difficulty;
import com.example.SmartMathProjectBackend.enums.Topic;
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


public class Question extends BaseEntity {


    @Column(nullable = false)
    private Difficulty difficulty;

    @Column(nullable = false)
    private String context;

    @Column(nullable = false)
    private Topic topic;

    @JsonIgnore
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserHistory> userHistories = new ArrayList<>();


    public Question(Difficulty difficulty, String context, Topic topic) {
        this.difficulty = difficulty;
        this.context = context;
        this.topic = topic;
    }


}
