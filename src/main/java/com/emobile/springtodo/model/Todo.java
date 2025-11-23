package com.emobile.springtodo.model;


import lombok.*;

import java.io.Serializable;

@Data
public class Todo implements Serializable {

    private Long id;
    private String toDoTitle;
    private String description;
    private TodoPriority toDoPriority;
    private TodoStatus toDoStatus;
    private String comment;
}