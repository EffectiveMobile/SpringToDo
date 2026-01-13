package com.emobile.springtodo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@Schema(description = "Ответ с пагинацией и информацией о страницах")
public class PageResponse<T> {
    private List<T> content;
    private int total;
    private int limit;
    private int offset;
    private int totalPages;
    private int currentPage;
    private boolean hasNext;
    private boolean hasPrevious;
}
