package com.emobile.springtodo.model;

import com.emobile.springtodo.enums.Status;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class Todo {

    private long id;
    private String title;
    private String description;
    private Set<User> users;
    private Status status;

}
