package com.houseilla.houseillabackend.repository;

import com.houseilla.houseillabackend.model.Enquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {
    List<Enquiry> findByAdvertiserIdOrderByCreatedAtDesc(Long advertiserId);
    List<Enquiry> findByAdvertisementIdOrderByCreatedAtDesc(Long advertisementId);
}
