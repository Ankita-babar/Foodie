package com.foodie.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.foodie.model.ReviewDocument;

@Repository
public interface ReviewMongoRepository extends MongoRepository<ReviewDocument, String> {
    List<ReviewDocument> findByRestaurantIdOrderByCreatedAtDesc(Integer restaurantId);
    List<ReviewDocument> findAllByOrderByCreatedAtDesc();
}
