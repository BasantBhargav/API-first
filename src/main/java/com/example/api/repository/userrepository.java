package com.example.api.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.api.models.usermodel;

public interface userrepository extends MongoRepository<usermodel, String> {
}
