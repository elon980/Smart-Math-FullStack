package com.example.SmartMathProjectBackend.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@Getter
@RequiredArgsConstructor
public enum Difficulty {
    EASY(1L),
    MEDIUM(2L),
    HARD(3L);


    private final Long code;

    public static Difficulty fromCode(Long code) {
        for (Difficulty diff : Difficulty.values()) {
            if (Objects.equals(diff.code, code)) {
                return diff;
            }
        }
        return null;
    }

}
