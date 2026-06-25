package com.atguigu.java.ai.langchain4j;

import com.atguigu.java.ai.langchain4j.assistant.Assistant;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.spring.AiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class AIServiceTest {
    @Autowired
    private QwenChatModel qwenChatModel;


    @Test
    public void testDashScopeQwen() {
        Assistant assistant = AiServices.create(Assistant.class, qwenChatModel);
        String answer = assistant.ask("你好");
        System.out.println(answer);
    }
    @Autowired
    private Assistant assistant;
    @Test
    public void testSpringBoot() {
        String answer = assistant.ask("你好");
        System.out.println(answer);
    }
}
