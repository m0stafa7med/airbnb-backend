package com.mostafa.airbnbbackend.listing.dto.sub;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

/**
 * Inbound (listing creation): carries the uploaded bytes in {@code file}.
 * Outbound: {@code file} is null and {@code url} points at the picture
 * endpoint, so the browser downloads and caches images separately instead
 * of receiving them base64-encoded inside the JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PictureDTO(
        byte[] file,
        @NotNull String fileContentType,
        @NotNull boolean isCover,
        String url
) {
    public static final String URL_PREFIX = "/api/tenant-listing/picture/";

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PictureDTO that = (PictureDTO) o;
        return isCover == that.isCover && Objects.equals(fileContentType, that.fileContentType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileContentType, isCover);
    }

    @Override
    public String toString() {
        return "PictureDTO{" +
                "fileContentType='" + fileContentType + '\'' +
                ", isCover=" + isCover +
                '}';
    }
}