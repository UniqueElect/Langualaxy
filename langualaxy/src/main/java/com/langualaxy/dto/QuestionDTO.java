package com.langualaxy.dto;


import java.io.Serializable;
import java.util.List;

public record QuestionDTO(Long id, String text, List<TestOptionDTO> options) implements Serializable {
}
