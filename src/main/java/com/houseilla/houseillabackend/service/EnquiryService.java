package com.houseilla.houseillabackend.service;

import com.houseilla.houseillabackend.model.Advertisement;
import com.houseilla.houseillabackend.model.Enquiry;
import com.houseilla.houseillabackend.model.EnquiryBatchRequest;
import com.houseilla.houseillabackend.repository.AdvertisementRepository;
import com.houseilla.houseillabackend.repository.EnquiryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EnquiryService {

    private final EnquiryRepository enquiryRepository;
    private final AdvertisementRepository advertisementRepository;

    @Transactional
    public List<Enquiry> createEnquiries(EnquiryBatchRequest request) {
        List<Long> uniqueAdIds = request.getAdvertisementIds().stream()
                .distinct()
                .toList();

        Map<Long, Advertisement> adsById = advertisementRepository.findAllById(uniqueAdIds).stream()
                .collect(Collectors.toMap(Advertisement::getId, Function.identity()));

        List<Enquiry> recordsToSave = new ArrayList<>();

        for (Long adId : uniqueAdIds) {
            Advertisement ad = adsById.get(adId);
            if (ad == null) {
                throw new IllegalArgumentException("Property advertisement not found for ID: " + adId);
            }

            Enquiry enquiry = new Enquiry();
            enquiry.setName(request.getName().trim());
            enquiry.setEmail(request.getEmail().trim().toLowerCase());
            enquiry.setPhone(request.getPhone().trim());
            enquiry.setPreferredCallTime(request.getPreferredCallTime());
            enquiry.setMessage(request.getMessage() != null ? request.getMessage().trim() : null);
            enquiry.setAdvertisementId(ad.getId());
            enquiry.setAdvertiserId(ad.getAdvertiserId());

            recordsToSave.add(enquiry);
        }

        log.info("Saving {} property enquiry record(s) from {}", recordsToSave.size(), request.getEmail());
        return enquiryRepository.saveAll(recordsToSave);
    }
}
