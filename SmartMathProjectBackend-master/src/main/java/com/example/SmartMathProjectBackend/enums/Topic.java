package com.example.SmartMathProjectBackend.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@Getter
@RequiredArgsConstructor
public enum Topic {
    ADD_SUB(1L),
    MULT_DEV(2L),
    EQ(3L);

    private final Long code;


    public static Topic fromCode(Long code) {
        for (Topic topic : values()) {
            if (Objects.equals(topic.code, code)) {
                return topic;
            }
        }
        return null;
    }

}
