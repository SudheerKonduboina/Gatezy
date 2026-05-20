package com.gatezy.common.util;

import com.gatezy.common.constants.ValidationConstants;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginationUtil {

    private PaginationUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static Pageable buildPageRequest(int page, int size, String sortBy, String sortDir) {
        int validPage = Math.max(0, page);
        int validSize = Math.min(Math.max(1, size), ValidationConstants.MAX_PAGE_SIZE);
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(validPage, validSize, sort);
    }

    public static Pageable buildPageRequest(int page, int size) {
        return buildPageRequest(page, size, "createdAt", "desc");
    }

    public static Pageable defaultPageRequest() {
        return buildPageRequest(0, ValidationConstants.DEFAULT_PAGE_SIZE);
    }
}
