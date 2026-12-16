// MongoDB Shell (mongosh) Queries & Aggregations for Foodie DBMS Project
// Run: mongosh foodie_nosql mongodb/queries.js

use("foodie_nosql");

// 1. Inspect all embedded order receipts (Denormalized alternative to 4-table SQL JOIN)
db.order_receipts.find().pretty();

// 2. Find receipts for a specific customer
db.order_receipts.find({ customerId: 1 }).pretty();

// 3. Find orders with totalAmount > 500
db.order_receipts.find({ totalAmount: { $gt: 500 } }).pretty();

// 4. Aggregation Pipeline: Revenue & order count by payment method (excluding CANCELLED)
db.order_receipts.aggregate([
  { $match: { orderStatus: { $ne: "CANCELLED" } } },
  { $group: {
      _id: "$paymentMethod",
      totalOrders: { $sum: 1 },
      totalRevenue: { $sum: "$totalAmount" }
  }},
  { $sort: { totalRevenue: -1 } }
]);

// 5. Aggregation Pipeline: Top ordered food items from embedded receipt arrays ($unwind)
db.order_receipts.aggregate([
  { $match: { orderStatus: { $ne: "CANCELLED" } } },
  { $unwind: "$items" },
  { $group: {
      _id: "$items.foodName",
      totalQuantitySold: { $sum: "$items.quantity" },
      revenueGenerated: { $sum: "$items.subtotal" }
  }},
  { $sort: { totalQuantitySold: -1 } }
]);

// 6. Query restaurant reviews with tag filtering (Schema-flexible array field)
db.restaurant_reviews.find({ tags: "Fast Delivery" }).pretty();

// 7. Aggregation Pipeline: Average rating per restaurant
db.restaurant_reviews.aggregate([
  { $group: {
      _id: { restaurantId: "$restaurantId", restaurantName: "$restaurantName" },
      averageRating: { $avg: "$rating" },
      reviewCount: { $sum: 1 }
  }},
  { $sort: { averageRating: -1 } }
]);
