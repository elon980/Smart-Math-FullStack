package com.example.SmartMathProjectBackend.entities;


import com.example.SmartMathProjectBackend.entities.superClasses.BaseEntity;
import com.example.SmartMathProjectBackend.enums.Difficulty;
import com.example.SmartMathProjectBackend.enums.Topic;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "progress")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Progress extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question currentQuestion;

    @Column
    private Difficulty currentDifficulty;

    @Column
    private Topic currentTopic;

    @Column
    private Integer correctAnswers;

    @Column
    private Integer totalAnswers;

    @Column
    private Integer streakCorrectAnswers;


    public void setCorrectAnswers() {
        this.correctAnswers += 1;
    }

    public void setTotalAnswers() {
        this.totalAnswers += 1;
    }

    public void resetStreak() {
        this.streakCorrectAnswers = 0;
    }

    public void setStreakCorrectAnswers() {
        this.streakCorrectAnswers += 1;
    }

    private void resetProgress() {
        this.setCorrectAnswers(0);
        this.setTotalAnswers(0);
        this.resetStreak();
    }

    public void levelDown() {
        if (this.currentDifficulty == Difficulty.HARD) {
            this.setCurrentDifficulty(Difficulty.MEDIUM);
        } else if (this.currentDifficulty == Difficulty.MEDIUM) {
            this.setCurrentDifficulty(Difficulty.EASY);
        }
        resetProgress();
    }

    public void levelUp() {
        if (this.currentDifficulty == Difficulty.EASY) {
            this.setCurrentDifficulty(Difficulty.MEDIUM);
        } else if (this.currentDifficulty == Difficulty.MEDIUM) {
            this.setCurrentDifficulty(Difficulty.HARD);
        } else {
            if (this.currentTopic == Topic.ADD_SUB) {
                this.setCurrentTopic(Topic.MULT_DEV);
            } else if (this.currentTopic == Topic.MULT_DEV) {
                this.setCurrentTopic(Topic.EQ);
            }
            this.setCurrentDifficulty(Difficulty.EASY);
        }
        resetProgress();
    }
}