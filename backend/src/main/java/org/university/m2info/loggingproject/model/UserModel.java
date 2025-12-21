package org.university.m2info.loggingproject.model;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
@Data
@Builder
public class UserModel {
    @Id
    private String id;
    private String name;
    private int age;
    private String email;
    private String password;
}
