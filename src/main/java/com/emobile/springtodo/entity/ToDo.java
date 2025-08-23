package com.emobile.springtodo.entity;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class ToDo {
    private UUID id;
    private String description;
    private LocalDateTime expirationDate;
    private boolean done;
}
