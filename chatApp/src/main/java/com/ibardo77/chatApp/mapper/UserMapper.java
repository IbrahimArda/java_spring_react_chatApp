package com.ibardo77.chatApp.mapper;

import com.ibardo77.chatApp.dto.UserDto;
import com.ibardo77.chatApp.dto.UserDto1;
import com.ibardo77.chatApp.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {


    public static UserDto toDto (User user){
        if (user == null){
            return null;
        }

        UserDto userDto = new UserDto();
        userDto.setUsername(user.getUsername());
        userDto.setPassword(user.getPassword());
        userDto.setEmail(user.getEmail());


        return userDto;

    }

    public static UserDto1 toDto1 (User user){
        if (user == null){
            return null;
        }
        UserDto1 userDto1 = new UserDto1();
        userDto1.setId(user.getId());
        userDto1.setUsername(user.getUsername());
        userDto1.setPassword(user.getPassword());
        userDto1.setEmail(user.getEmail());

        return userDto1;
    }

    public static User toEntity(UserDto userDto){
        if (userDto == null){
            return null;
        }

        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(userDto.getPassword());
        user.setEmail(userDto.getEmail());

        return user;
    }

    public static User toEntity1(UserDto1 userDto1){
        if (userDto1 == null){
            return null;
        }
        User user = new User();
        user.setUsername(userDto1.getUsername());
        user.setPassword(userDto1.getPassword());
        user.setEmail(userDto1.getEmail());

        return user;
    }

}
