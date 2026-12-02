package com.langualaxy.dto;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PageResponseTest {
    @Test
    void toResponse_middlePage_copiesAllFields() {
        List<String> content = List.of("a", "b");
        Page<String> page = new PageImpl<>(content, PageRequest.of(1, 2), 6);
        PageResponse<String> response = PageResponse.toResponse(page);
        assertAll(
                () -> assertEquals(content, response.content()),
                () -> assertEquals(1, response.page()),
                () -> assertEquals(2, response.size()),
                () -> assertEquals(6, response.totalElements()),
                () -> assertEquals(3, response.totalPages())
        );
    }
}
