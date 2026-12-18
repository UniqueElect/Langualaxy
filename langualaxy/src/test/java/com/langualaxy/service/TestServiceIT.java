package com.langualaxy.service;

import com.langualaxy.AbstractIntegrationTest;
import com.langualaxy.dto.TestDTO;
import com.langualaxy.repository.TestRepository;
import com.langualaxy.request.OptionRequest;
import com.langualaxy.request.QuestionRequest;
import com.langualaxy.request.TestCreationRequest;
import com.langualaxy.request.TestUpdateRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class TestServiceIT extends AbstractIntegrationTest {
    @Autowired
    TestService testService;
    @Autowired
    TestRepository testRepository;

    @AfterEach
    void clear() {
        testRepository.deleteAll();
    }

    @Test
    void createAndRead() {
        TestDTO created = createTest();
        assertThat(testService.getTestById(created.id()).title()).isEqualTo("IQ test");
    }

    @Test
    void createAndUpdateTest() {
        TestDTO created = createTest();
        TestUpdateRequest request = new TestUpdateRequest("Icq test", created.version());
        TestDTO updated = testService.updateTest(created.id(), request);
        TestUpdateRequest request2 = new TestUpdateRequest("ICQ test", updated.version());
        testService.updateTest(updated.id(), request2);
        assertThat(testService.getTestById(updated.id()).title()).isEqualTo("ICQ test");
    }

    TestDTO createTest() {
        OptionRequest option1 = new OptionRequest();
        option1.setText("4");
        option1.setCorrect(true);

        OptionRequest option2 = new OptionRequest();
        option2.setText("5");
        option2.setCorrect(false);

        QuestionRequest question = new QuestionRequest();
        question.setText("2 + 2 = ?");
        question.setOptions(List.of(option1, option2));

        TestCreationRequest request = new TestCreationRequest();
        request.setName("IQ test");
        request.setQuestions(List.of(question));
        return testService.createTest(request);
    }
}
