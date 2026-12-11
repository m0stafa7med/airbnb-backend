package com.mostafa.airbnbbackend.listing.repository;

import com.mostafa.airbnbbackend.listing.entity.ListingPicture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ListingPictureRepository extends JpaRepository<ListingPicture, Long> {

    @Query("SELECT p.file AS file, p.fileContentType AS fileContentType FROM ListingPicture p WHERE p.id = :id")
    Optional<PictureContent> findContentById(Long id);

    interface PictureContent {
        byte[] getFile();
        String getFileContentType();
    }
}
