package com.langualaxy.controller;

import com.langualaxy.config.TestProperties;
import com.langualaxy.dto.PageResponse;
import com.langualaxy.dto.QuestionDTO;
import com.langualaxy.dto.TestDTO;
import com.langualaxy.dto.TestResult;
import com.langualaxy.request.TestCreationRequest;
import com.langualaxy.request.TestSubmitRequest;
import com.langualaxy.request.TestUpdateRequest;
import com.langualaxy.service.TestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tests")
public class TestController {

    private final TestService testService;
    private final TestProperties testProperties;

    public TestController(TestService testService, TestProperties testProperties) {
        this.testService = testService;
        this.testProperties = testProperties;
    }

    @PostMapping("")
    public ResponseEntity<TestDTO> createTest(@Valid @RequestBody TestCreationRequest testCreationRequest) {
        TestDTO createdTest = testService.createTest(testCreationRequest);
        return new ResponseEntity<>(createdTest, HttpStatus.CREATED);
    }

    @GetMapping("all")
    public ResponseEntity<PageResponse<TestDTO>> getAllTests(@PageableDefault(size = 10, sort = "title") Pageable pageable) {
        PageResponse<TestDTO> tests = testService.getAllTests(pageable);
        return new ResponseEntity<>(tests, HttpStatus.OK);
    }

    @GetMapping("get/{testId}")
    public ResponseEntity<TestDTO> getTestById(@PathVariable Long testId) {
        TestDTO test = testService.getTestById(testId);
        return new ResponseEntity<>(test, HttpStatus.OK);
    }

    @PostMapping("edit/{testId}")
    public ResponseEntity<TestDTO> updateTest(@PathVariable Long testId, @Valid @RequestBody TestUpdateRequest request) {
        TestDTO test = testService.updateTest(testId, request);
        return new ResponseEntity<>(test, HttpStatus.OK);

    }

    @PostMapping("delete/{testId}")
    public ResponseEntity<Void> deleteTest(@PathVariable Long testId) {
        testService.deleteTest(testId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{testId}/start")
    public ResponseEntity<List<QuestionDTO>> startTest(@PathVariable Long testId) {
        List<QuestionDTO> selectedQuestions = testService.startTest(testId, testProperties.questionsPerAttempt());
        return new ResponseEntity<>(selectedQuestions, HttpStatus.OK);
    }

    @PostMapping("/{testId}/submit")
    public ResponseEntity<TestResult> submitTest(@PathVariable Long testId, @Valid @RequestBody TestSubmitRequest answers) {
        TestResult testResult = testService.submitTest(testId, answers);
        return new ResponseEntity<>(testResult, HttpStatus.OK);
    }
}
