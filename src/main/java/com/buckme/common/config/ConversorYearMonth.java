package com.buckme.common.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.YearMonth;

/**
 * Conversor JPA para persistir {@link YearMonth} no formato ISO (AAAA-MM).
 */
@Converter(autoApply = true)
public class ConversorYearMonth implements AttributeConverter<YearMonth, String> {

    @Override
    public String convertToDatabaseColumn(YearMonth atributo) {
        return atributo != null ? atributo.toString() : null;
    }

    @Override
    public YearMonth convertToEntityAttribute(String valorBanco) {
        return valorBanco != null ? YearMonth.parse(valorBanco) : null;
    }
}
