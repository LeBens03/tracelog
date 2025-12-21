package org.university.m2info.loggingproject.cli;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.university.m2info.loggingproject.model.UserModel;
import org.university.m2info.loggingproject.service.UserService;
import picocli.CommandLine.*;

@Component
@Command(
        name = "user",
        description = "User management commands",
        mixinStandardHelpOptions = true
)
@RequiredArgsConstructor
public class UserCLI implements Runnable {

    private final UserService userService;

    @Option(names = "--create", description = "Create a new user")
    boolean create;

    @Option(names = "--id") String id;
    @Option(names = "--name") String name;
    @Option(names = "--age") Integer age;
    @Option(names = "--email") String email;
    @Option(names = "--password") String password;

    @Override
    public void run() {
        if (create) {
            UserModel user = UserModel.builder()
                    .id(id)
                    .name(name)
                    .age(age)
                    .email(email)
                    .password(password)
                    .build();

            userService.addUser(user);
            System.out.println("User created successfully!");
        } else {
            System.out.println("No action provided. Use --help");
        }
    }
}