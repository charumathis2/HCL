
package com.farmersmarket.marketservice.service;

import com.farmersmarket.marketservice.dto.CropCreateRequest;
import com.farmersmarket.marketservice.dto.CropResponse;
import com.farmersmarket.marketservice.dto.CropUpdateRequest;
import com.farmersmarket.marketservice.entity.*;
import com.farmersmarket.marketservice.repository.CategoryRepository;
import com.farmersmarket.marketservice.repository.CropListingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CropListingService {

    private final CropListingRepository cropRepository;
    private final CategoryRepository categoryRepository;

    public CropListingService(
            CropListingRepository cropRepository,
            CategoryRepository categoryRepository) {
        this.cropRepository = cropRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CropResponse createCrop(CropCreateRequest request, Long farmerId) {

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        CropListing crop = new CropListing();
        crop.setFarmerId(farmerId);
        crop.setCategory(category);
        crop.setCropName(request.cropName());
        crop.setPricePerKg(request.pricePerKg());
        crop.setQuantityKg(request.quantityKg());
        crop.setDescription(request.description());
        crop.setStatus(CropStatus.AVAILABLE);

        return toResponse(cropRepository.save(crop));
    }

    @Transactional(readOnly = true)
    public Page<CropResponse> getAllCrops(Pageable pageable) {
        return cropRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public CropResponse getCropById(Long id) {
        CropListing crop = cropRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Crop not found"));
        return toResponse(crop);
    }

    @Transactional
    public CropResponse updateCrop(Long id, CropUpdateRequest request, Long farmerId) {

        CropListing crop = cropRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Crop not found"));

        if (!crop.getFarmerId().equals(farmerId)) {
            throw new IllegalArgumentException("You cannot update another farmer's crop");
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        crop.setCropName(request.cropName());
        crop.setCategory(category);
        crop.setPricePerKg(request.pricePerKg());
        crop.setQuantityKg(request.quantityKg());
        crop.setDescription(request.description());

        return toResponse(cropRepository.save(crop));
    }

    @Transactional
    public void deleteCrop(Long id, Long farmerId) {

        CropListing crop = cropRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Crop not found"));

        if (!crop.getFarmerId().equals(farmerId)) {
            throw new IllegalArgumentException("You cannot delete another farmer's crop");
        }

        cropRepository.delete(crop);
    }

    private CropResponse toResponse(CropListing crop) {

        return new CropResponse(
                crop.getId(),
                crop.getFarmerId(),
                crop.getCropName(),
                crop.getCategory().getName(),
                crop.getPricePerKg(),
                crop.getQuantityKg(),
                crop.getDescription(),
                crop.getStatus(),
                crop.getImages().stream()
                        .map(CropImage::getImageUrl)
                        .toList(),
                crop.getCreatedAt()
        );
    }
}
