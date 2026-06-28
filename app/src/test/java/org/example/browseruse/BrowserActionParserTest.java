package org.example.browseruse;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BrowserActionParserTest {
    @Test
    public void parsesActionJson() {
        BrowserAction action = BrowserActionParser.parse("{\"action\":\"SELECT\",\"target\":3,\"value\":\"Japan\",\"note\":\"country\"}");

        assertEquals(BrowserActionType.SELECT, action.type());
        assertEquals(3, action.target());
        assertEquals("Japan", action.value());
        assertEquals("country", action.note());
    }

    @Test
    public void parsesFirstActionFromJsonArrayWithSelectorTarget() {
        String json = """
                [
                    {
                        "action": "TYPE",
                        "target": "[data-browseruse-id=\\\"9\\\"]",
                        "value": "管理人Kのひとりごと",
                        "note": "Type the search query into the search box."
                    },
                    {
                        "action": "PRESS",
                        "target": "[data-browseruse-id=\\\"13\\\"]",
                        "value": "",
                        "note": "Press the Google search button."
                    }
                ]
                """;

        BrowserAction action = BrowserActionParser.parse(json);

        assertEquals(BrowserActionType.TYPE, action.type());
        assertEquals(9, action.target());
        assertEquals("管理人Kのひとりごと", action.value());
    }
}