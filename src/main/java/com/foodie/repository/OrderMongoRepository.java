package com.foodie.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.foodie.model.OrderDocument;

@Repository
public interface OrderMongoRepository extends MongoRepository<OrderDocument, String> {
    Optional<OrderDocument> findBySqlOrderId(Integer sqlOrderId);
    List<OrderDocument> findByCustomerIdOrderByOrderDateDesc(Integer customerId);
    List<OrderDocument> findAllByOrderByOrderDateDesc();
    void deleteBySqlOrderId(Integer sqlOrderId);
}
