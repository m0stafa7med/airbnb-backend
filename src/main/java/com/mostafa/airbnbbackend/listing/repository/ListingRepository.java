package com.mostafa.airbnbbackend.listing.repository;

import com.mostafa.airbnbbackend.listing.entity.Listing;
import com.mostafa.airbnbbackend.listing.enums.BookingCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    @Query("SELECT listing FROM Listing listing LEFT JOIN FETCH listing.pictures picture" +
            " WHERE listing.landlordPublicId = :landlordPublicId AND picture.isCover = true")
    List<Listing> findAllByLandlordPublicIdFetchCoverPicture(UUID landlordPublicId);

    long deleteByPublicIdAndLandlordPublicId(UUID publicId, UUID landlordPublicId);

    @Query("SELECT listing from Listing listing LEFT JOIN FETCH listing.pictures picture" +
            " WHERE picture.isCover = true AND listing.bookingCategory = :bookingCategory")
    Page<Listing> findAllByBookingCategoryWithCoverOnly(Pageable pageable, BookingCategory bookingCategory);

    @Query("SELECT listing from Listing listing LEFT JOIN FETCH listing.pictures picture" +
            " WHERE picture.isCover = true")
    Page<Listing> findAllWithCoverOnly(Pageable pageable);

    Optional<Listing> findByPublicId(UUID publicId);

    List<Listing> findAllByPublicIdIn(List<UUID> allListingPublicIDs);

    Optional<Listing> findOneByPublicIdAndLandlordPublicId(UUID listingPublicId, UUID landlordPublicId);

    @Query(value = "SELECT listing FROM Listing listing WHERE listing.location = :location" +
            " AND listing.bathrooms = :bathrooms AND listing.bedrooms = :bedrooms" +
            " AND listing.guests = :guests AND listing.beds = :beds" +
            " AND NOT EXISTS (SELECT booking FROM Booking booking WHERE booking.fkListing = listing.publicId" +
            " AND NOT (booking.endDate <= :startDate OR booking.startDate >= :endDate))")
    Page<Listing> searchAvailable(Pageable pageable, String location, int bathrooms, int bedrooms,
                                  int guests, int beds, OffsetDateTime startDate, OffsetDateTime endDate);
}
