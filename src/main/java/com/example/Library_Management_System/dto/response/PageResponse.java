package com.example.Library_Management_System.dto.response;

import lombok.*;
import org.springframework.data.domain.Page;
import java.util.List;

@Data
@Builder
public class PageResponse<T>{
    private final List<T> items;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    public static <T> PageResponse<T> from(Page<T> pageData, int page, int size){
        return PageResponse.<T>builder()
                .items(pageData.getContent())
                .page(page)
                .size(size)
                .totalPages(pageData.getTotalPages())
                .totalElements(pageData.getTotalElements())
                .build();
    }

//    page: số thứ tự trang muốn lấy. Với code của bạn, page bắt đầu từ 1 (vì service đã trừ 1: PageRequest.of(page - 1, size, ...)).
//    size: số phần tử tối đa trong mỗi trang.
}
