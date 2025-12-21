package org.university.m2info.loggingproject.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.university.m2info.loggingproject.model.UserModel;

public interface UserRepository extends MongoRepository<UserModel, String> {
    UserModel getUserModelById(String id);
}
