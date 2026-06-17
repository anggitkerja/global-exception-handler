package com.global_exception_handler.service;

import com.global_exception_handler.dto.UserRequestDto;
import com.global_exception_handler.model.User;
import com.global_exception_handler.repository.UserRepository;
import com.global_exception_handler.exception.NotFoundException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User createUser(UserRequestDto userDto) {
        User user = new User();
        BeanUtils.copyProperties(userDto, user);
        user.setId(UUID.randomUUID().toString());
        return userRepository.save(user);
    }

    @Override
    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User updateUser(String id, UserRequestDto userDetails) {
        User existingUser = getUserById(id);
        BeanUtils.copyProperties(userDetails, existingUser);
        return userRepository.save(existingUser);
    }

    @Override
    public void deleteUser(String id) {
        User existingUser = getUserById(id);
        userRepository.delete(existingUser);
    }
}
