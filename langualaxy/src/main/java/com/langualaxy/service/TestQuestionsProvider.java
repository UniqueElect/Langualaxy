package com.langualaxy.service;

import com.langualaxy.dto.QuestionDTO;
import com.langualaxy.entity.Question;
import com.langualaxy.entity.TestOption;
import com.langualaxy.exception.NotFoundException;
import com.langualaxy.mapper.QuestionMapper;
import com.langualaxy.repository.QuestionRepository;
import com.langualaxy.repository.TestOptionRepository;
import com.langualaxy.repository.TestRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TestQuestionsProvider {
    private final TestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final TestOptionRepository testOptionRepository;
    private final QuestionMapper questionMapper;

    public TestQuestionsProvider(TestRepository testRepository, QuestionRepository questionRepository,
                                 QuestionMapper questionMapper, TestOptionRepository testOptionRepository) {
        this.testRepository = testRepository;
        this.questionRepository = questionRepository;
        this.questionMapper = questionMapper;
        this.testOptionRepository = testOptionRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "testQuestions", key = "#testId")
    public List<QuestionDTO> getQuestions(Long testId) {
        if (!testRepository.existsById(testId)) {
            throw new NotFoundException("Test", testId);
        }
        List<Question> questions = questionRepository.findByTestId(testId);
        if (questions.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, List<TestOption>> optionsByQuestionId = testOptionRepository.
                findByQuestionIdIn(questions.stream().map(Question::getId).toList()).stream().
                collect(Collectors.groupingBy(o -> o.getQuestion().getId()));
        return questions.stream().
                map(q -> questionMapper.toDTO(q, optionsByQuestionId.get(q.getId()))).toList();
    }
}
