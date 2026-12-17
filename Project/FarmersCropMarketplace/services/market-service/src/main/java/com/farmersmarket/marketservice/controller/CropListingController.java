
package com.farmersmarket.marketservice.controller;

import com.farmersmarket.marketservice.dto.CropCreateRequest;
import com.farmersmarket.marketservice.dto.CropResponse;
import com.farmersmarket.marketservice.dto.CropUpdateRequest;
import com.farmersmarket.marketservice.service.CropListingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/crops")
public class CropListingController {

    private final CropListingService cropService;

    public CropListingController(CropListingService cropService) {
        this.cropService = cropService;
    }

    @PostMapping
    public CropResponse createCrop(
            @Valid @RequestBody CropCreateRequest request,
            @RequestParam Long farmerId) {
        return cropService.createCrop(request, farmerId);
    }

    @GetMapping
    public Page<CropResponse> getAllCrops(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination values");
        }

        return cropService.getAllCrops(PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public CropResponse getCropById(@PathVariable Long id) {
        return cropService.getCropById(id);
    }

    @PutMapping("/{id}")
    public CropResponse updateCrop(
            @PathVariable Long id,
            @RequestParam Long farmerId,
            @Valid @RequestBody CropUpdateRequest request) {
        return cropService.updateCrop(id, request, farmerId);
    }

    @DeleteMapping("/{id}")
    public void deleteCrop(
            @PathVariable Long id,
            @RequestParam Long farmerId) {
        cropService.deleteCrop(id, farmerId);
    }
}
