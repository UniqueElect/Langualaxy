package com.langualaxy.mapper;

import com.langualaxy.dto.TestDTO;
import com.langualaxy.entity.Question;
import com.langualaxy.request.OptionRequest;
import com.langualaxy.request.QuestionRequest;
import com.langualaxy.request.TestCreationRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

    class TestMapperTest {
    private final TestMapper testMapper = new TestMapper(new QuestionMapper(new TestOptionMapper()));
    @Test
    void toDtoTest(){
        com.langualaxy.entity.Test test = new com.langualaxy.entity.Test("IQ test");
        test.setId(5L);
        TestDTO testDto = testMapper.toDto(test);
        assertAll(
                () -> assertEquals(5, testDto.id()),
                () -> assertEquals("IQ test", testDto.title())
        );
    }
    @Test
    void toTestTest(){
        TestCreationRequest request = new TestCreationRequest();
        request.setQuestions(List.of(
                question("What's 2+2?", option("4", true), option("10", false)),
                question("What's the square root of 225?", option("15", true), option("~4", false))
        ));
        request.setName("IQ test");
        com.langualaxy.entity.Test test = testMapper.toTest(request);
        Question first = test.getQuestions().get(0);
        Question second = test.getQuestions().get(1);
        assertEquals("IQ test", test.getTitle());
        assertAll(
                () -> assertEquals("What's 2+2?", first.getText()),
                () -> assertEquals(2, first.getOptions().size()),
                () -> assertEquals("4", first.getOptions().get(0).getText()),
                () -> assertTrue(first.getOptions().get(0).isCorrect()),
                () -> assertSame(test, first.getTest())
        );
        assertAll(
                () -> assertEquals("What's the square root of 225?", second.getText()),
                () -> assertEquals(2, second.getOptions().size()),
                () -> assertEquals("15", second.getOptions().get(0).getText()),
                () -> assertTrue(second.getOptions().get(0).isCorrect()),
                () -> assertSame(test, second.getTest())
        );
    }
    private static OptionRequest option(String text, boolean correct) {
        OptionRequest o = new OptionRequest();
        o.setText(text);
        o.setCorrect(correct);
        return o;
    }

    private static QuestionRequest question(String text, OptionRequest... options) {
        QuestionRequest q = new QuestionRequest();
        q.setText(text);
        q.setOptions(List.of(options));
        return q;
    }
}
