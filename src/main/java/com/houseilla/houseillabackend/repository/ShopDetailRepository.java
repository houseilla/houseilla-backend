package com.houseilla.houseillabackend.repository;

import com.houseilla.houseillabackend.model.ShopDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShopDetailRepository extends JpaRepository<ShopDetail, Long> {
    Optional<ShopDetail> findByAdvertisementId(Long advertisementId);

    @Transactional
    void deleteByAdvertisementId(Long advertisementId);

    List<ShopDetail> findByAdvertisementIdIn(List<Long> advertisementIds);

}
