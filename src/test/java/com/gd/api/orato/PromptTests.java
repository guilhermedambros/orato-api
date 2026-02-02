package com.gd.api.orato;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import com.gd.api.orato.domain.scenario.ScenarioPrompts;

@SpringBootTest
public class PromptTests {
    
    @Test
    void getPromptTest() {
        String prompt = ScenarioPrompts.getSystemPrompt("interview", null, "software developer position");    
        //prompt não pode ser null
        assertNotNull(prompt);
    
    }

    
}
