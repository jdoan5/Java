package com.johndoan.bookmarks.config;

import com.fasterxml.jackson.core.StreamReadConstraints;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
    public Jackson2ObjectMapperBuilderCustomizer jsonBodyLimit() {
        return builder -> builder.postConfigurer(mapper -> mapper.getFactory().setStreamReadConstraints(
                StreamReadConstraints.builder().maxDocumentLength(MAX_JSON_BODY_BYTES).build()));
    }
}
