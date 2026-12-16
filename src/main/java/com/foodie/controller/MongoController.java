package com.foodie.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.foodie.config.NotFoundException;
import com.foodie.model.Customer;
import com.foodie.model.OrderDocument;
import com.foodie.model.Restaurant;
import com.foodie.model.ReviewDocument;
import com.foodie.repository.CustomerRepository;
import com.foodie.repository.OrderMongoRepository;
import com.foodie.repository.RestaurantRepository;
import com.foodie.repository.ReviewMongoRepository;
import com.foodie.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/mongo")
public class MongoController {

    private final OrderMongoRepository orderMongoRepository;
    private final ReviewMongoRepository reviewMongoRepository;
    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final OrderService orderService;
    private final MongoTemplate mongoTemplate;

    public MongoController(
            OrderMongoRepository orderMongoRepository,
            ReviewMongoRepository reviewMongoRepository,
            RestaurantRepository restaurantRepository,
            CustomerRepository customerRepository,
            OrderService orderService,
            MongoTemplate mongoTemplate) {
        this.orderMongoRepository = orderMongoRepository;
        this.reviewMongoRepository = reviewMongoRepository;
        this.restaurantRepository = restaurantRepository;
        this.customerRepository = customerRepository;
        this.orderService = orderService;
        this.mongoTemplate = mongoTemplate;
    }

    // --- Embedded Order Receipts Collection ---

    @GetMapping("/receipts")
    public List<OrderDocument> getAllReceipts() {
        return orderService.getAllMongoReceipts();
    }

    @GetMapping("/receipts/order/{sqlOrderId}")
    public OrderDocument getReceiptBySqlOrderId(@PathVariable Integer sqlOrderId) {
        return orderMongoRepository.findBySqlOrderId(sqlOrderId)
                .orElseThrow(() -> new NotFoundException("MongoDB receipt for SQL Order " + sqlOrderId + " not found"));
    }

    @PostMapping("/receipts/sync")
    public Map<String, Object> syncFromSql() {
        int count = orderService.syncAllExistingSqlOrdersToMongo();
        return Map.of("message", "Synced SQL orders to MongoDB order_receipts", "syncedCount", count);
    }

    // --- Schema-Flexible Restaurant Reviews Collection ---

    @GetMapping("/reviews")
    public List<ReviewDocument> getReviews(@RequestParam(required = false) Integer restaurantId) {
        if (restaurantId != null) {
            return reviewMongoRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);
        }
        return reviewMongoRepository.findAllByOrderByCreatedAtDesc();
    }

    @PostMapping("/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDocument addReview(@Valid @RequestBody ReviewDocument review) {
        Restaurant restaurant = restaurantRepository.findById(review.getRestaurantId())
                .orElseThrow(() -> new NotFoundException("Restaurant " + review.getRestaurantId() + " not found"));
        Customer customer = customerRepository.findById(review.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer " + review.getCustomerId() + " not found"));

        review.setId(null);
        review.setRestaurantName(restaurant.name());
        review.setCustomerName(customer.name());
        review.setCreatedAt(LocalDateTime.now());
        return reviewMongoRepository.save(review);
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable String id) {
        if (!reviewMongoRepository.existsById(id)) {
            throw new NotFoundException("Review " + id + " not found");
        }
        reviewMongoRepository.deleteById(id);
    }

    // --- MongoDB Aggregation Pipeline (Average Rating per Restaurant) ---

    @GetMapping("/analytics/restaurant-ratings")
    public List<Map> getAggregatedRestaurantRatings() {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.group("restaurantId", "restaurantName")
                        .avg("rating").as("averageRating")
                        .count().as("totalReviews"),
                Aggregation.sort(Sort.Direction.DESC, "averageRating")
        );
        AggregationResults<Map> results = mongoTemplate.aggregate(agg, "restaurant_reviews", Map.class);
        return results.getMappedResults();
    }
}
