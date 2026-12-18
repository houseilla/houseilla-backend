package com.houseilla.houseillabackend.repository;

import com.houseilla.houseillabackend.model.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<WishlistItem, Long> {

    List<WishlistItem> findByUserEmailOrderByCreatedAtDesc(String userEmail);

    @Query("SELECT w.advertisementId FROM WishlistItem w WHERE w.userEmail = :userEmail ORDER BY w.createdAt DESC")
    List<Long> findAdvertisementIdsByUserEmail(@Param("userEmail") String userEmail);

    Optional<WishlistItem> findByUserEmailAndAdvertisementId(String userEmail, Long advertisementId);

    boolean existsByUserEmailAndAdvertisementId(String userEmail, Long advertisementId);

    void deleteByUserEmailAndAdvertisementId(String userEmail, Long advertisementId);

    void deleteByAdvertisementId(Long advertisementId);
}
