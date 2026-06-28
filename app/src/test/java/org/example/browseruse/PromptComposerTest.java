package org.example.browseruse;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertTrue;

public class PromptComposerTest {
    @Test
    public void includesNumberedElementsAndModalHint() {
        PageSnapshot snapshot = new PageSnapshot(
                new byte[0],
                List.of(new InteractiveElement(1, "button", "dialog", "Close", "", "", "[data-browseruse-id='1']", true, true)),
                true,
                "Settings dialog");

        String prompt = PromptComposer.compose("close the dialog", snapshot);

        assertTrue(prompt.contains("Goal: close the dialog"));
        assertTrue(prompt.contains("A modal or dialog is active"));
        assertTrue(prompt.contains("Settings dialog"));
        assertTrue(prompt.contains("[1] <button> Close"));
    }
}