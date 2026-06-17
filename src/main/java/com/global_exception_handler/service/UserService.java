package com.global_exception_handler.service;

import com.global_exception_handler.dto.UserRequestDto;
import com.global_exception_handler.model.User;
import java.util.List;

public interface UserService {
    User createUser(UserRequestDto userDto);
    User getUserById(String id);
    List<User> getAllUsers();
    User updateUser(String id, UserRequestDto userDetails);
    void deleteUser(String id);
}
