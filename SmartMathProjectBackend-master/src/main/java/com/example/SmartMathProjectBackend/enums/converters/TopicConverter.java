package com.example.SmartMathProjectBackend.enums.converters;

import com.example.SmartMathProjectBackend.enums.Topic;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TopicConverter implements AttributeConverter<Topic, Long> {
    @Override
    public Long convertToDatabaseColumn(Topic topic) {
        if (topic == null) {
            return null;
        }
        return topic.getCode();
    }

    @Override
    public Topic convertToEntityAttribute(Long aLong) {
        if (aLong == null) {
            return null;
        }
        return Topic.fromCode(aLong);

    }
}
