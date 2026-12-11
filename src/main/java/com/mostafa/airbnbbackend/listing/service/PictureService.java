package com.mostafa.airbnbbackend.listing.service;


import com.mostafa.airbnbbackend.listing.dto.sub.PictureDTO;
import com.mostafa.airbnbbackend.listing.entity.Listing;
import com.mostafa.airbnbbackend.listing.entity.ListingPicture;
import com.mostafa.airbnbbackend.listing.mapper.ListingPictureMapper;
import com.mostafa.airbnbbackend.listing.repository.ListingPictureRepository;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PictureService {

    private final ListingPictureRepository listingPictureRepository;
    private final ListingPictureMapper listingPictureMapper;

    public PictureService(ListingPictureRepository listingPictureRepository, ListingPictureMapper listingPictureMapper) {
        this.listingPictureRepository = listingPictureRepository;
        this.listingPictureMapper = listingPictureMapper;
    }

    @Transactional(readOnly = true)
    public Optional<ListingPictureRepository.PictureContent> getContent(Long pictureId) {
        return listingPictureRepository.findContentById(pictureId);
    }

    public List<PictureDTO> saveAll(List<PictureDTO> pictures, Listing listing) {
        // Keep the upload order: the first picture the landlord picked is the cover.
        List<ListingPicture> listingPictures = listingPictureMapper.pictureDTOsToListingPictures(pictures);

        boolean isFirst = true;

        for (ListingPicture listingPicture : listingPictures) {
            listingPicture.setCover(isFirst);
            listingPicture.setListing(listing);
            isFirst = false;
        }

        listingPictureRepository.saveAll(listingPictures);
        return listingPictureMapper.listingPictureToPictureDTO(listingPictures);
    }
}
