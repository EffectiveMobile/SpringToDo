package com.emobile.springtodo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Ответ со списком элементов с поддержкой пагинации")
public class PageResponse<T> {

    @Schema(description = "Элементы текущей страницы")
    private List<T> items;

    @Schema(description = "Максимальное количество элементов на странице")
    private int limit;

    @Schema(description = "Смещение относительно начала списка")
    private int offset;

    @Schema(description = "Количество элементов")
    private long totalCount;
}
