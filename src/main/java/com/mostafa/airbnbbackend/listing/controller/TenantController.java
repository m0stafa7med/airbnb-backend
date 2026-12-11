package com.mostafa.airbnbbackend.listing.controller;


import com.mostafa.airbnbbackend.listing.dto.DisplayCardListingDTO;
import com.mostafa.airbnbbackend.listing.dto.DisplayListingDTO;
import com.mostafa.airbnbbackend.listing.dto.SearchDTO;
import com.mostafa.airbnbbackend.listing.enums.BookingCategory;
import com.mostafa.airbnbbackend.listing.service.PictureService;
import com.mostafa.airbnbbackend.listing.service.TenantService;
import com.mostafa.airbnbbackend.shared.dto.State;
import com.mostafa.airbnbbackend.shared.dto.StatusNotification;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenant-listing")
public class TenantController {

    private final TenantService tenantService;
    private final PictureService pictureService;

    public TenantController(TenantService tenantService, PictureService pictureService) {
        this.tenantService = tenantService;
        this.pictureService = pictureService;
    }

    @GetMapping("/get-all-by-category")
    public ResponseEntity<Page<DisplayCardListingDTO>> findAllByBookingCategory(Pageable pageable,
                                                                                @RequestParam BookingCategory category) {
        return ResponseEntity.ok(tenantService.getAllByCategory(pageable, category));
    }

    @GetMapping("/get-one")
    public ResponseEntity<DisplayListingDTO> getOne(@RequestParam UUID publicId) {
        State<DisplayListingDTO, String> displayListingState = tenantService.getOne(publicId);
        if (displayListingState.getStatus().equals( StatusNotification.OK)) {
            return ResponseEntity.ok(displayListingState.getValue());
        } else {
            ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, displayListingState.getError());
            return ResponseEntity.of(problemDetail).build();
        }
    }

    /**
     * Serves a listing picture as a plain image. Pictures never change after
     * upload, so browsers and proxies may cache them for a year.
     */
    @GetMapping("/picture/{id}")
    public ResponseEntity<byte[]> getPicture(@PathVariable Long id) {
        return pictureService.getContent(id)
                .map(picture -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(picture.getFileContentType() != null
                                ? picture.getFileContentType() : MediaType.IMAGE_JPEG_VALUE))
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                        .body(picture.getFile()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/search")
    public ResponseEntity<Page<DisplayCardListingDTO>> search(Pageable pageable,
                                                              @Valid @RequestBody SearchDTO searchDTO) {
        return ResponseEntity.ok(tenantService.search(pageable, searchDTO));
    }
}
