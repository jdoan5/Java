package com.johndoan.bookmarks.web;

/** Thrown when a bulk create carries more bookmarks than allowed. Mapped to a 400. */
public class BatchTooLargeException extends RuntimeException {

    public BatchTooLargeException(int actual, int max) {
        super("A batch can contain at most " + max + " bookmarks, but this one has " + actual);
    }
}
