package com.emobile.springtodo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@Entity
@Table(name = "todo")
public class ToDo {
    @Id
    @GeneratedValue
    private UUID id;
    @Column(nullable = false)
    private String description;
    @Column(name = "expiration_date")
    private LocalDateTime expirationDate;
    @Column(name = "is_done")
    private boolean done;
}