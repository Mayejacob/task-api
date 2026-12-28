package com.mayeconcept.taskapi.common.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageData<T> (
        List<T> items,
        int page,
        int perPage,
        long totalItems,
        int totalPages
){
    public static <T> PageData<T> from(Page<T> result){
        return new PageData<>(
                result.getContent(),
                result.getNumber() + 1,
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}
