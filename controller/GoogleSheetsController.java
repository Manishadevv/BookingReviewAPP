package com.example.Booking.review.page.controller;

import com.example.Booking.review.page.service.GoogleSheetsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sheets")
public class GoogleSheetsController {

    @Autowired
    private GoogleSheetsService sheetsService;

    // Endpoint to append a review
    @PostMapping("/write")
    public String writeReview(@RequestBody List<Object> review) throws Exception {
        sheetsService.appendReview(review);
        return "Review submitted successfully!";
    }

    // Endpoint to fetch all reviews (optional)
    @GetMapping("/read")
    public List<List<Object>> readReviews() throws Exception {
        return sheetsService.getAllReviews();
    }
}
