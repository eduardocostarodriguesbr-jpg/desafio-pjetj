package br.com.desafio.pjerj.usuarios.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class BooleanToNumberConverter
        implements AttributeConverter<Boolean, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Boolean atributo) {

        if (atributo == null) {
            return null;
        }

        return atributo ? 1 : 0;
    }

    @Override
    public Boolean convertToEntityAttribute(Integer valorBanco) {

        if (valorBanco == null) {
            return null;
        }

        return valorBanco == 1;
    }
}