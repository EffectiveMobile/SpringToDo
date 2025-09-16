package com.emobile.springtodo.model;

import com.emobile.springtodo.enums.Role;
import lombok.Builder;
import lombok.Data;


import java.util.List;
import java.util.Set;

@Data
@Builder
public class User {

    private long id;
    private String username;
    private Set<Todo> todos;
    private String password;
    private List<Role> roles;

}
