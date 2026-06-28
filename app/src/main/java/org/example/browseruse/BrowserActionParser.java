package org.example.browseruse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LLM の JSON 応答を操作オブジェクトへ変換します。
 */
public final class BrowserActionParser {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Pattern TARGET_SELECTOR_PATTERN = Pattern.compile("\\[data-browseruse-id=\\\"?(\\d+)\\\"?\\]");

    private BrowserActionParser() {
    }

    /**
     * 指定された JSON 文字列を解析して BrowserAction オブジェクトを生成します。
     *
     * @param json JSON 文字列
     * @return 解析結果の BrowserAction オブジェクト
     */
    public static BrowserAction parse(String json) {
        try {
            String normalized = normalizeJson(json);
            JsonNode root = MAPPER.readTree(normalized);
            JsonNode node = resolveFirstAction(root);
            String action = node.path("action").asText("DONE");
            BrowserActionType type = BrowserActionType.valueOf(action.toUpperCase());
            int target = resolveTarget(node.path("target"));
            String value = node.path("value").asText("");
            String note = node.path("note").asText("");
            return new BrowserAction(type, target, value, note);
        } catch (IllegalArgumentException | IOException ex) {
            return BrowserAction.done("Failed to parse planner output: " + ex.getMessage());
        }
    }

    /**
     * 指定された JSON 文字列を正規化します。コードブロックや余分なテキストを除去し、最初の有効な JSON オブジェクトまたは配列を抽出します。
     * 
     * @param json JSON 文字列
     * @return 正規化された JSON 文字列
     */
    private static String normalizeJson(String json) {
        if (json == null || json.isBlank()) {
            return "{}";
        }
        String trimmed = json.trim();
        if (trimmed.startsWith("```") && trimmed.endsWith("```")) {
            trimmed = trimmed.substring(trimmed.indexOf('\n') + 1, trimmed.lastIndexOf("```"));
        }
        try {
            MAPPER.readTree(trimmed);
            return trimmed;
        } catch (IOException ex) {
            int start = findFirstJsonStart(trimmed);
            if (start < 0) {
                return "{}";
            }
            int end = findMatchingDelimiter(trimmed, start);
            if (end <= start) {
                return "{}";
            }
            return trimmed.substring(start, end + 1);
        }
    }

    /**
     * 指定された文字列内で最初の有効な JSON オブジェクトまたは配列の開始位置を検索します。
     * 
     * @param text 対象文字列
     * @return 最初の有効な JSON オブジェクトまたは配列の開始位置、見つからない場合は -1
     */
    private static int findFirstJsonStart(String text) {
        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            if (current == '{' || current == '[') {
                return i;
            }
        }
        return -1;
    }

    /**
     * 指定された文字列内で、開始位置に対応する閉じ括弧の位置を検索します。
     * 
     * @param text       対象文字列
     * @param startIndex 開始位置
     * @return 対応する閉じ括弧の位置、見つからない場合は -1
     */
    private static int findMatchingDelimiter(String text, int startIndex) {
        char open = text.charAt(startIndex);
        char close = open == '{' ? '}' : ']';
        int depth = 0;
        boolean inString = false;
        boolean escaping = false;
        for (int i = startIndex; i < text.length(); i++) {
            char current = text.charAt(i);
            if (inString) {
                if (escaping) {
                    escaping = false;
                } else if (current == '\\') {
                    escaping = true;
                } else if (current == '"') {
                    inString = false;
                }
                continue;
            }
            if (current == '"') {
                inString = true;
            } else if (current == open) {
                depth++;
            } else if (current == close) {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }

    /**
     * 指定された JSON ノードから最初のアクションノードを解決します。配列の場合は最初の要素を返し、オブジェクトの場合はそのまま返します。
     * 
     * @param root ルート JSON ノード
     * @return 最初のアクションノード
     */
    private static JsonNode resolveFirstAction(JsonNode root) {
        if (root.isArray() && root.size() > 0) {
            return root.get(0);
        }
        return root;
    }

    /**
     * 指定された JSON ノードからターゲット番号を解決します。ノードが null、欠落、または空の場合は -1
     * を返します。ノードが数値の場合はその値を返し、文字列の場合は正規表現で番号を抽出します。
     * 
     * @param targetNode ターゲット番号を含む JSON ノード
     * @return 解決されたターゲット番号、または -1
     */
    private static int resolveTarget(JsonNode targetNode) {
        if (targetNode == null || targetNode.isNull() || targetNode.isMissingNode()) {
            return -1;
        }
        if (targetNode.isNumber()) {
            return targetNode.intValue();
        }
        String raw = targetNode.asText("");
        if (raw.isBlank()) {
            return -1;
        }
        Matcher matcher = TARGET_SELECTOR_PATTERN.matcher(raw);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return -1;
    }
}