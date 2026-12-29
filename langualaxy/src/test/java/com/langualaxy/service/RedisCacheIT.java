package com.langualaxy.service;

import com.langualaxy.AbstractIntegrationTest;
import com.langualaxy.dto.QuestionDTO;
import com.langualaxy.dto.TestDTO;
import com.langualaxy.repository.QuestionRepository;
import com.langualaxy.repository.TestRepository;
import com.langualaxy.request.OptionRequest;
import com.langualaxy.request.QuestionRequest;
import com.langualaxy.request.QuestionUpdateRequest;
import com.langualaxy.request.TestCreationRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.GenericContainer;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.cache.type=redis")
public class RedisCacheIT extends AbstractIntegrationTest {
    @ServiceConnection(name = "redis")
    static final GenericContainer<?> REDIS =
            new GenericContainer<>("redis:7").withExposedPorts(6379);
    static {
        REDIS.start();
    }
    @SpyBean
    QuestionRepository questionRepository;
    @Autowired
    TestService testService;
    @Autowired
    QuestionService questionService;
    @Autowired
    TestRepository testRepository;
    @Autowired
    CacheManager cacheManager;

    @AfterEach
    void clearCache() {
        cacheManager.getCache("testQuestions").clear();
        testRepository.deleteAll();
    }

    @Test
    void startTestUsesCacheUntilQuestionChanges() {
        TestDTO test = testService.createTest(getTestCreationRequest());
        List<QuestionDTO> questionDTOS = testService.startTest(test.id(), 10);
        testService.startTest(test.id(), 10);
        verify(questionRepository, times(1)).findByTestId(test.id());
        QuestionUpdateRequest questionUpdateRequest = new QuestionUpdateRequest("1 + 1?");
        questionService.updateQuestion(questionDTOS.get(0).id(), questionUpdateRequest);
        testService.startTest(test.id(), 10);
        verify(questionRepository, times(2)).findByTestId(test.id());
    }

    private TestCreationRequest getTestCreationRequest() {
        TestCreationRequest testCreationRequest = new TestCreationRequest();
        testCreationRequest.setName("IQ test");
        List<QuestionRequest> questions = new ArrayList<>();
        QuestionRequest question1 = new QuestionRequest();
        question1.setText("What is 1+1?");
        List<OptionRequest> options1 = new ArrayList<>();
        OptionRequest option1 = new OptionRequest();
        OptionRequest option2 = new OptionRequest();
        option1.setCorrect(true);
        option1.setText("2");
        option2.setCorrect(false);
        option2.setText("4");
        QuestionRequest question2 = new QuestionRequest();
        question2.setText("What is 2+1?");
        List<OptionRequest> options2 = new ArrayList<>();
        OptionRequest option3 = new OptionRequest();
        OptionRequest option4 = new OptionRequest();
        option3.setCorrect(true);
        option3.setText("3");
        option4.setCorrect(false);
        option4.setText("4");
        options1.add(option1);
        options1.add(option2);
        options2.add(option3);
        options2.add(option4);
        question1.setOptions(options1);
        question2.setOptions(options2);
        questions.add(question1);
        questions.add(question2);
        testCreationRequest.setQuestions(questions);
        return testCreationRequest;
    }
}
