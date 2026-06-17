package com.global_exception_handler.service;

import com.global_exception_handler.model.User;
import java.util.List;

public interface UserService {
    User createUser(User user);
    User getUserById(String id);
    List<User> getAllUsers();
    User updateUser(String id, User userDetails);
    void deleteUser(String id);
}
