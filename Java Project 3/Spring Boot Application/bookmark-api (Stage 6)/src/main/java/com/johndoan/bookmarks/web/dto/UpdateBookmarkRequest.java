package com.johndoan.bookmarks.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Incoming JSON for "replace an existing bookmark" (full update / PUT).
 */
public record UpdateBookmarkRequest(

        @NotBlank(message = "title is required")
        String title,

        @NotBlank(message = "url is required")
        @URL(message = "url must be a valid URL")
        String url,

        // Each tag is its own row in bookmark_tags, so an open-ended list is an
        // open-ended number of inserts.
        @Size(max = 20, message = "at most 20 tags are allowed")
        List<String> tags,

        String notes
) {
}
