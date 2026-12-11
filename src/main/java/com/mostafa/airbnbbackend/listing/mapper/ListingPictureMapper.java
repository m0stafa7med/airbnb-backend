package com.mostafa.airbnbbackend.listing.mapper;


import com.mostafa.airbnbbackend.listing.dto.sub.PictureDTO;
import com.mostafa.airbnbbackend.listing.entity.ListingPicture;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface ListingPictureMapper {



    List<ListingPicture> pictureDTOsToListingPictures(List<PictureDTO> pictureDTOs);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "listing", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    @Mapping(target = "cover", source = "isCover")
    ListingPicture pictureDTOToListingPicture(PictureDTO pictureDTO);

    List<PictureDTO> listingPictureToPictureDTO(List<ListingPicture> listingPictures);

    default PictureDTO convertToPictureDTO(ListingPicture listingPicture) {
        if (listingPicture == null) return null;
        return new PictureDTO(null, listingPicture.getFileContentType(), listingPicture.isCover(),
                PictureDTO.URL_PREFIX + listingPicture.getId());
    }

    @Named("extract-cover")
    default PictureDTO extractCover(Set<ListingPicture> pictures) {
        return pictures.stream()
                .filter(ListingPicture::isCover)
                .findFirst()
                .or(() -> pictures.stream().findFirst())
                .map(this::convertToPictureDTO)
                .orElseThrow();
    }

}
