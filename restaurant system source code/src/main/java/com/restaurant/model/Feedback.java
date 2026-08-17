package com.restaurant.model;

public class Feedback {
    private int feedbackId;
    private int orderId;
    private int rating; // 1 to 5
    private String comments;
    private String username; // Helper field for admin report view

    public Feedback() {}

    public Feedback(int feedbackId, int orderId, int rating, String comments) {
        this.feedbackId = feedbackId;
        this.orderId = orderId;
        this.rating = rating;
        this.comments = comments;
    }

    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
