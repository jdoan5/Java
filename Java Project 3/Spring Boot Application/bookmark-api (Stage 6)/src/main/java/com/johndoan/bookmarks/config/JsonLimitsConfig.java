package com.johndoan.bookmarks.config;

import org.springframework.boot.jackson.autoconfigure.JsonFactoryBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.StreamReadConstraints;

/**
 * Caps the size of a JSON request body.
 *
 * Tomcat's own size limits cover form posts and file uploads, not JSON, so by
 * default a JSON body can be any length. Jackson counts as it reads and stops
 * once the limit is passed, which also covers requests that never declare a
 * Content-Length.
 */
@Configuration
public class JsonLimitsConfig {

    /** Room for a full batch of 100 bookmarks with long notes and tags. */
    static final long MAX_JSON_BODY_BYTES = 512 * 1024;

    @Bean
    public JsonFactoryBuilderCustomizer jsonBodyLimit() {
        return builder -> builder.streamReadConstraints(
                StreamReadConstraints.builder().maxDocumentLength(MAX_JSON_BODY_BYTES).build());
    }
}
