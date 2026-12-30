package com.dev.codearenaapi.services.implementation;

import com.dev.codearenacommon.exceptions.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;


final class PaginationUtils {
    static final int MAX_PAGE_SIZE = 50;
    private PaginationUtils() {}

    static Pageable pageRequest(Integer page, Integer size) {
        if (page == null || page < 0)
            throw new InvalidRequestException("Page must be >= 0");
        if (size == null || size < 1 || size > MAX_PAGE_SIZE)
            throw new InvalidRequestException("Size must be between 1 and " + MAX_PAGE_SIZE);
        return PageRequest.of(page, size);
    }
}
