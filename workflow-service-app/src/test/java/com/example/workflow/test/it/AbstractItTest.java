package com.example.workflow.test.it;

import com.example.workflow.constant.SysInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import javax.annotation.Resource;

@SpringBootTest
@AutoConfigureMockMvc
@WebAppConfiguration
public abstract class AbstractItTest {

    @Resource
    protected MockMvc mockMvc;

    protected TestInfo testInfo;

    @BeforeAll
    static void setUp() {
        System.setProperty(SysInfo.MODULE_ID_KEY, "1613556");
    }

    @BeforeEach
    void beforeEach(TestInfo testInfo) {
        this.testInfo = testInfo;
    }
}
