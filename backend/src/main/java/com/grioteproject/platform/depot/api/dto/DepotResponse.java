package com.grioteproject.platform.depot.api.dto;

import com.grioteproject.platform.depot.application.DepotView;
import com.grioteproject.platform.depot.domain.model.AcademicDetails;
import com.grioteproject.platform.depot.domain.model.Depot;
import com.grioteproject.platform.shared.publication.ReviewStatus;
import com.grioteproject.platform.storage.domain.StoredFiles;
import com.grioteproject.platform.taxonomy.domain.model.Category;
import com.grioteproject.platform.taxonomy.domain.model.Tag;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/**
 * A depot in the snake_case shape of the frontend. The preview image is given under both names the
 * interface has used ({@code preview_image}, {@code cover_image_url}).
 */
public record DepotResponse(
        @JsonProperty("depot_id") Long depotId,
        @JsonProperty("owner_id") Long ownerId,
        @JsonProperty("category_id") Long categoryId,
        String title,
        String slug,
        String description,
        @JsonProperty("preview_image") String previewImage,
        @JsonProperty("cover_image_url") String coverImageUrl,
        String status,
        @JsonProperty("rejection_reason") String rejectionReason,
        String level,
        @JsonProperty("institution_type") String institutionType,
        String institution,
        String discipline,
        @JsonProperty("defense_year") Integer defenseYear,
        String language,
        String supervisor,
        @JsonProperty("missing_for_review") List<String> missingForReview,
        @JsonProperty("view_count") long viewCount,
        @JsonProperty("download_count") long downloadCount,
        @JsonProperty("total_size") long totalSize,
        @JsonProperty("published_at") Instant publishedAt,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt,
        CategoryRef category,
        List<TagRef> tags,
        List<DocumentResponse> documents) {

    public record CategoryRef(@JsonProperty("category_id") Long categoryId, String name, String slug) {
    }

    public record TagRef(@JsonProperty("tag_id") Long tagId, String name, String slug) {
    }

    public static DepotResponse of(DepotView view) {
        Depot depot = view.depot();
        AcademicDetails details = depot.getDetails();
        Category category = view.category();
        String cover = StoredFiles.publicPath(depot.getCoverImage());
        return new DepotResponse(depot.getId(), depot.getOwnerId(), depot.getCategoryId(), depot.getTitle(), depot.getSlug(),
                depot.getDescription(), cover, cover, depot.getReview().status().name(), depot.getReview().rejectionReason(),
                label(details.level()), label(details.institutionType()), details.institution(), details.discipline(),
                details.defenseYear(), details.language(), details.supervisor(),
                awaitsAuthor(depot) ? depot.missingForReview() : List.of(),
                depot.getViewCount(), depot.getDownloadCount(), depot.totalSize(), depot.getReview().publishedAt(),
                depot.getCreatedAt(), depot.getUpdatedAt(),
                category == null ? null : new CategoryRef(category.getId(), category.getName(), category.getSlug()),
                view.tags().stream().map(DepotResponse::tag).toList(),
                depot.getDocuments().stream().map(document -> DocumentResponse.of(document, depot.isPublished())).toList());
    }

    private static TagRef tag(Tag tag) {
        return new TagRef(tag.getId(), tag.getName(), tag.getSlug());
    }

    private static String label(Enum<?> value) {
        return value == null ? null : value.name();
    }

    /** What is still missing only matters while the author can act: a draft, or a thesis sent back. */
    private static boolean awaitsAuthor(Depot depot) {
        ReviewStatus status = depot.getReview().status();
        return status == ReviewStatus.DRAFT || status == ReviewStatus.REJECTED;
    }
}
