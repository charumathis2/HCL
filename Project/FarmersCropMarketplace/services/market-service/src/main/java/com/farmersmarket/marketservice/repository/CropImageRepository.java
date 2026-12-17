package com.farmersmarket.marketservice.repository;

import com.farmersmarket.marketservice.entity.CropImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CropImageRepository extends JpaRepository<CropImage, Long> {

    List<CropImage> findByCropListingId(Long cropListingId);
}