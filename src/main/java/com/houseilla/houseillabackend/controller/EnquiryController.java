package com.houseilla.houseillabackend.controller;

import com.houseilla.houseillabackend.model.Enquiry;
import com.houseilla.houseillabackend.model.EnquiryBatchRequest;
import com.houseilla.houseillabackend.service.EnquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/enquiries")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequiredArgsConstructor
public class EnquiryController {

    private final EnquiryService enquiryService;

    @PostMapping
    public ResponseEntity<?> submitBatchEnquiry(@RequestBody EnquiryBatchRequest request) {
        if (request.getName() == null || request.getName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getPhone() == null || request.getPhone().isBlank()
                || request.getAdvertisementIds() == null || request.getAdvertisementIds().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Name, email, phone, and at least one property ID are required."
            ));
        }

        try {
            List<Enquiry> saved = enquiryService.createEnquiries(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Enquiry submitted successfully.",
                    "count", saved.size()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
