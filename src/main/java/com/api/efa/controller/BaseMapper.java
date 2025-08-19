package com.api.efa.controller;

public interface BaseMapper<T, DTO> {

    T toEntity(DTO dto);

    DTO toDto(T entity);

    void updateEntityFromDto(DTO dto, T entity);
}
