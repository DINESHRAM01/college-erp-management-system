package com.college.erp.util;

import com.college.erp.exception.BusinessValidationException;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class SecurePageable {

    private static final int MAX_PAGE_SIZE = 50;

    private static final int MAX_PAGE_NUMBER = 10000;

    private SecurePageable() {
    }

    public static Pageable sanitize(
            Pageable pageable,
            Set<String> allowedSortFields) {

        if (pageable == null || pageable.isUnpaged()) {

            return PageRequest.of(
                    0,
                    10,
                    Sort.by("id").ascending()
            );
        }

        int page = pageable.getPageNumber();

        if (page > MAX_PAGE_NUMBER) {

            throw new BusinessValidationException(
                    "Page number exceeds the allowed limit"
            );
        }

        int size = Math.min(
                pageable.getPageSize(),
                MAX_PAGE_SIZE
        );

        Sort sort = pageable.getSort();

        for (Sort.Order order : sort) {

            if (!allowedSortFields.contains(
                    order.getProperty())) {

                throw new BusinessValidationException(
                        "Sorting is not allowed for field: "
                                + order.getProperty()
                );
            }
        }

        if (sort.isUnsorted()) {

            sort = Sort.by("id").ascending();

        } else if (sort.getOrderFor("id") == null) {

            sort = sort.and(
                    Sort.by("id").ascending()
            );
        }

        return PageRequest.of(
                page,
                size,
                sort
        );
    }
}