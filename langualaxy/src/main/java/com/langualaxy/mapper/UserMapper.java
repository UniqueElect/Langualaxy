package com.langualaxy.mapper;

import com.langualaxy.dto.UserDTO;
import com.langualaxy.entity.AppUser;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDTO toDto(AppUser user){
        return new UserDTO(user.getId(), user.getUsername(), user.getEmail());
    }
}
