package org.university.m2info.loggingproject.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.university.m2info.loggingproject.model.UserModel;
import org.university.m2info.loggingproject.repository.UserRepository;

@Service
@AllArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public UserModel addUser(UserModel user) {
        return userRepository.save(user);
    }

    public UserModel getUserById(String id) {
        return userRepository.getUserModelById(id);
    }

    public UserModel createOrGetUser(String id, String name, int age, String email, String password) {
        UserModel user = userRepository.getUserModelById(id);
        if (user == null) {
            user = UserModel.builder()
                    .id(id)
                    .name(name)
                    .age(age)
                    .email(email)
                    .password(password)
                    .build();
            userRepository.save(user);
        }
        return user;
    }

}
