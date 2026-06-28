package org.example;

import org.example.browseruse.BrowserUseConfig;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class AppTest {
    @Test
    public void appParsesCommandLineArguments() {
        BrowserUseConfig config = BrowserUseConfig.fromArgs(new String[] {
                "https://example.com",
                "click the login button",
                "--steps=2",
                "--headless=true"
        });

        assertNotNull(config);
        assertEquals("https://example.com", config.startUrl());
        assertEquals("click the login button", config.goal());
        assertEquals(2, config.maxSteps());
        assertEquals(true, config.headless());
    }
}
