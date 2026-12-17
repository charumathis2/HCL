package com.farmersmarket.marketservice.repository;

import com.farmersmarket.marketservice.entity.CropListing;
import com.farmersmarket.marketservice.entity.CropStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CropListingRepository extends JpaRepository<CropListing, Long> {

    Page<CropListing> findByStatus(CropStatus status, Pageable pageable);

    Page<CropListing> findByCategoryId(Long categoryId, Pageable pageable);

    Page<CropListing> findByFarmerId(Long farmerId, Pageable pageable);

    Page<CropListing> findByCropNameContainingIgnoreCase(
            String cropName, Pageable pageable);
}
