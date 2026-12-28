package com.langualaxy.service;

import com.langualaxy.dto.PageResponse;
import com.langualaxy.dto.QuestionDTO;
import com.langualaxy.dto.TestDTO;
import com.langualaxy.dto.TestResult;
import com.langualaxy.entity.Test;
import com.langualaxy.entity.TestOption;
import com.langualaxy.exception.ConflictException;
import com.langualaxy.exception.NotFoundException;
import com.langualaxy.mapper.TestMapper;
import com.langualaxy.repository.TestOptionRepository;
import com.langualaxy.repository.TestRepository;
import com.langualaxy.request.TestCreationRequest;
import com.langualaxy.request.TestSubmitRequest;
import com.langualaxy.request.TestUpdateRequest;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TestService {
    private final TestRepository testRepository;

    private final TestOptionRepository testOptionRepository;
    private final TestMapper testMapper;
    private final TestQuestionsProvider testQuestionsProvider;

    public TestService(TestRepository testRepository,
                       TestOptionRepository testOptionRepository
            , TestMapper testMapper, TestQuestionsProvider testQuestionsProvider) {
        this.testRepository = testRepository;
        this.testOptionRepository = testOptionRepository;
        this.testMapper = testMapper;
        this.testQuestionsProvider = testQuestionsProvider;
    }

    @Transactional
    public TestDTO createTest(TestCreationRequest request) {
        return testMapper.toDto(testRepository.save(testMapper.toTest(request)));
    }

    public PageResponse<TestDTO> getAllTests(Pageable pageable) {
        return PageResponse.toResponse(testRepository.findAll(pageable).map(testMapper::toDto));
    }

    public TestDTO getTestById(Long testId) {
        return testRepository.findById(testId).map(testMapper::toDto)
                .orElseThrow(() -> new NotFoundException("Test", testId));
    }

    @Transactional
    public TestDTO updateTest(Long testId, TestUpdateRequest request) {
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new NotFoundException("Test", testId));
        if (!test.getVersion().equals(request.version())) {
            throw new ConflictException("Your data is outdated");
        }
        test.setTitle(request.title());
        return testMapper.toDto(testRepository.saveAndFlush(test));
    }

    @Transactional
    @CacheEvict(cacheNames = "testQuestions", key = "#testId")
    public void deleteTest(Long testId) {
        testRepository.deleteById(testId);
    }


    private List<QuestionDTO> selectRandomQuestions(List<QuestionDTO> questions, int numQuestions) {
        var copy = new ArrayList<>(questions);
        Collections.shuffle(copy);
        return copy.subList(0, Math.min(copy.size(), numQuestions));
    }

    public List<QuestionDTO> startTest(Long testId, int numQuestions) {

        List<QuestionDTO> allQuestionsForTest = testQuestionsProvider.getQuestions(testId);
        if (allQuestionsForTest.isEmpty()) {
            return Collections.emptyList();
        }
        return selectRandomQuestions(allQuestionsForTest, numQuestions);
    }

    public TestResult submitTest(Long testId, TestSubmitRequest answers) {
        if (!testRepository.existsById(testId)) {
            throw new NotFoundException("Test", testId);
        }
        Map<Long, Set<Long>> correctByQuestion = testOptionRepository.findByQuestionTestIdAndCorrectTrue(testId)
                .stream().collect(Collectors.groupingBy(o -> o.getQuestion().getId(),
                        Collectors.mapping(TestOption::getId, Collectors.toSet())));
        Set<Long> correctQuestionIds = new HashSet<>();
        for (Map.Entry<Long, Set<Long>> entry : answers.getAnswers().entrySet()) {
            Set<Long> correct = correctByQuestion.get(entry.getKey());
            if (correct != null && correct.equals(entry.getValue())) {
                correctQuestionIds.add(entry.getKey());
            }
        }
        return new TestResult(correctQuestionIds);
    }
}

