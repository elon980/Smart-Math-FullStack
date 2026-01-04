package com.example.SmartMathProjectBackend.entities;

import com.example.SmartMathProjectBackend.entities.superClasses.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;


@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor

public class UserHistory extends BaseEntity {


    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(nullable = false)
    private boolean isCorrect;

    @Column
    private LocalDateTime sendTime;

    @Column
    private LocalDateTime answerTime;

    public UserHistory(User user,Question question, LocalDateTime sendTime){
        this.user =user;
        this.question = question;
        this.sendTime = sendTime;
    }



}
