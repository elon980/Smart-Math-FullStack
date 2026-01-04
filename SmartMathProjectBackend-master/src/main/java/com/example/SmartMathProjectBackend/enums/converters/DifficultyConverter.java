package com.example.SmartMathProjectBackend.enums.converters;

import com.example.SmartMathProjectBackend.enums.Difficulty;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DifficultyConverter implements AttributeConverter<Difficulty, Long> {
    @Override
    public Long convertToDatabaseColumn(Difficulty difficulty) {
        if (difficulty == null) {
            return null;
        }
        return difficulty.getCode();
    }

    @Override
    public Difficulty convertToEntityAttribute(Long aLong) {
        if (aLong == null) {
            return null;
        }
        return Difficulty.fromCode(aLong);

    }
}
