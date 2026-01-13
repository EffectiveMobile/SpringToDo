package com.emobile.springtodo.mapper;

import com.emobile.springtodo.dto.UserDto;
import com.emobile.springtodo.model.User;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(User user);

}
