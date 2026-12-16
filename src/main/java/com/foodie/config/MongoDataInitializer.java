package com.foodie.config;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.foodie.model.ReviewDocument;
import com.foodie.repository.ReviewMongoRepository;
import com.foodie.service.OrderService;

@Component
public class MongoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(MongoDataInitializer.class);

    private final OrderService orderService;
    private final ReviewMongoRepository reviewMongoRepository;

    public MongoDataInitializer(OrderService orderService, ReviewMongoRepository reviewMongoRepository) {
        this.orderService = orderService;
        this.reviewMongoRepository = reviewMongoRepository;
    }

    @Override
    public void run(String... args) {
        try {
            int synced = orderService.syncAllExistingSqlOrdersToMongo();
            log.info("Polyglot Sync: Synced {} SQL orders into MongoDB 'order_receipts' collection.", synced);

            if (reviewMongoRepository.count() == 0) {
                ReviewDocument r1 = new ReviewDocument();
                r1.setRestaurantId(1);
                r1.setRestaurantName("Spice Garden");
                r1.setCustomerId(1);
                r1.setCustomerName("Aarav Sharma");
                r1.setRating(5);
                r1.setComment("Authentic spices and super fast delivery!");
                r1.setTags(List.of("Fast Delivery", "Spicy", "Value for Money"));
                r1.setCreatedAt(LocalDateTime.now().minusDays(2));

                ReviewDocument r2 = new ReviewDocument();
                r2.setRestaurantId(2);
                r2.setRestaurantName("Pizza Palace");
                r2.setCustomerId(2);
                r2.setCustomerName("Priya Patel");
                r2.setRating(4);
                r2.setComment("Crispy thin crust pizza, arrived hot.");
                r2.setTags(List.of("Hot Food", "Crispy Crust"));
                r2.setCreatedAt(LocalDateTime.now().minusDays(1));

                reviewMongoRepository.saveAll(List.of(r1, r2));
                log.info("Seeded sample reviews into MongoDB 'restaurant_reviews' collection.");
            }
        } catch (Exception ex) {
            log.warn("MongoDB initialization skipped or MongoDB server not running yet: {}", ex.getMessage());
        }
    }
}
