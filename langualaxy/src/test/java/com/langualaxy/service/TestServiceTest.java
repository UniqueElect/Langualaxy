package com.langualaxy.service;

import com.langualaxy.dto.TestDTO;
import com.langualaxy.exception.ConflictException;
import com.langualaxy.exception.NotFoundException;
import com.langualaxy.mapper.QuestionMapper;
import com.langualaxy.mapper.TestMapper;
import com.langualaxy.mapper.TestOptionMapper;
import com.langualaxy.repository.QuestionRepository;
import com.langualaxy.repository.TestOptionRepository;
import com.langualaxy.repository.TestRepository;
import com.langualaxy.request.TestUpdateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TestServiceTest {
    @Mock
    TestRepository testRepository;
    @Mock
    QuestionRepository questionRepository;
    @Mock
    TestOptionRepository testOptionRepository;
    @InjectMocks
    TestService testService;
    @Spy
    TestOptionMapper optionMapper = new TestOptionMapper();
    @Spy
    QuestionMapper questionMapper = new QuestionMapper(optionMapper);
    @Spy
    TestMapper testMapper = new TestMapper(questionMapper);

    @Test
    void getTestByIdReturnsDTO() {
        com.langualaxy.entity.Test test = createTest(2L, "IQ test");
        when(testRepository.findById(2L)).thenReturn(Optional.of(test));
        TestDTO dto = testService.getTestById(2L);
        assertAll(
                () -> assertEquals(2L, dto.id()),
                () -> assertEquals("IQ test", dto.title())
        );
    }

    @Test
    void getTestByIdThrowsWhenNotFound() {
        when(testRepository.findById(3L)).thenReturn(Optional.empty());
        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> testService.getTestById(3L));
        assertEquals("Test with id 3 not found.", ex.getMessage());
    }

    @Test
    void updateTestCallsSave() {
        com.langualaxy.entity.Test test = createTest(2L, "IQ test");
        test.setVersion(0L);
        when(testRepository.findById(2L)).thenReturn(Optional.of(test));
        TestUpdateRequest request = new TestUpdateRequest("Grammar test", 0L);
        when(testRepository.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
        TestDTO dto = testService.updateTest(2L, request);
        assertEquals("Grammar test", dto.title());
        verify(testRepository).saveAndFlush(any());
    }

    @Test
    void updateTestThrowsConflictException() {
        TestUpdateRequest request = new TestUpdateRequest("Iq test", 1L);
        com.langualaxy.entity.Test test = createTest(2L, "IQ test");
        test.setVersion(2L);
        when(testRepository.findById(2L)).thenReturn(Optional.of(test));
        ConflictException ex = assertThrows(ConflictException.class,
                () -> testService.updateTest(2L, request));
        assertEquals("Your data is outdated", ex.getMessage());
        verify(testRepository, never()).saveAndFlush(   any());
    }

    @Test
    void deleteTestDeletesCorrectTest() {
        testService.deleteTest(2L);
        verify(testRepository).deleteById(2L);
    }

    private com.langualaxy.entity.Test createTest(Long id, String name) {
        com.langualaxy.entity.Test t = new com.langualaxy.entity.Test();
        t.setId(id);
        t.setTitle(name);
        return t;
    }
}
