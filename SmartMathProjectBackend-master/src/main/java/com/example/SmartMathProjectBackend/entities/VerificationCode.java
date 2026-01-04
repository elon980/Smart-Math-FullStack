package com.example.SmartMathProjectBackend.entities;

import com.example.SmartMathProjectBackend.entities.superClasses.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Table(name = "verification_codes")
public class VerificationCode extends BaseEntity {


    private String email;
    private String code;
    private LocalDateTime expirationTime;

    @PrePersist
    protected void onCreate() {
        expirationTime = LocalDateTime.now().plusMinutes(10);
    }
}