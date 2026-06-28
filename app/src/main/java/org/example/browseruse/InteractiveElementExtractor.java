package org.example.browseruse;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.Page;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Playwright の現在ページから、操作対象要素だけを抽出します。
 */
public final class InteractiveElementExtractor {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String EXTRACTION_SCRIPT = """
            () => {
              const selectors = [
                'a[href]',
                'button',
                'input',
                'select',
                'textarea',
                'summary',
                '[role="button"]',
                '[role="menuitem"]',
                '[role="option"]',
                '[contenteditable="true"]',
                '[tabindex]:not([tabindex="-1"])',
                '[onclick]'
              ].join(',');

              function isVisible(element) {
                if (!element || !element.isConnected) {
                  return false;
                }
                const style = window.getComputedStyle(element);
                if (!style || style.display === 'none' || style.visibility === 'hidden' || style.opacity === '0') {
                  return false;
                }
                const rect = element.getBoundingClientRect();
                return rect.width > 4 && rect.height > 4;
              }

              function cleanText(value) {
                return (value || '').replace(/\s+/g, ' ').trim();
              }

              function activeModalRoot() {
                const modalCandidates = Array.from(document.querySelectorAll('[aria-modal="true"], [role="dialog"], dialog[open]'))
                  .filter(isVisible)
                  .sort((left, right) => {
                    const leftRect = left.getBoundingClientRect();
                    const rightRect = right.getBoundingClientRect();
                    return rightRect.width * rightRect.height - leftRect.width * leftRect.height;
                  });
                return modalCandidates.length > 0 ? modalCandidates[0] : null;
              }

              // 全ページの要素に一度だけ ID を振る（モーダル検出前）
              const allCandidates = Array.from(document.querySelectorAll(selectors));
              let globalIndex = 1;
              for (const candidate of allCandidates) {
                if (!candidate.hasAttribute('data-browseruse-id')) {
                  candidate.setAttribute('data-browseruse-id', String(globalIndex++));
                }
              }

              // モーダルを検出
              const modalRoot = activeModalRoot();
              const scope = modalRoot || document;
              
              // スコープ内の要素のみ抽出・フィルタリング
              const rawElements = Array.from(scope.querySelectorAll(selectors));
              const elements = [];

              for (const element of rawElements) {
                if (!isVisible(element)) {
                  continue;
                }
                if (element.matches(':disabled')) {
                  continue;
                }

                const tagName = element.tagName.toLowerCase();
                const role = element.getAttribute('role') || '';
                const placeholder = element.getAttribute('placeholder') || '';
                const value = 'value' in element ? String(element.value || '') : '';
                const text = cleanText(element.innerText || element.getAttribute('aria-label') || element.getAttribute('title') || value || placeholder);
                if (!text && tagName !== 'input' && tagName !== 'select' && tagName !== 'textarea') {
                  continue;
                }

                // 既に振られた ID を使用（新しく振り直さない）
                const agentId = element.getAttribute('data-browseruse-id');
                elements.push({
                  index: Number(agentId),
                  tagName,
                  role,
                  text,
                  placeholder,
                  value,
                  selector: `[data-browseruse-id="${agentId}"]`,
                  enabled: !element.matches(':disabled'),
                  visible: true
                });
              }

              return JSON.stringify({
                modalOpen: modalRoot !== null,
                modalDescription: modalRoot ? cleanText(modalRoot.getAttribute('aria-label') || modalRoot.innerText || '') : '',
                elements
              });
            }
            """;

    public PageSnapshot capture(Page page) {
        try {
            String json = String.valueOf(page.evaluate(EXTRACTION_SCRIPT));
            Map<String, Object> payload = MAPPER.readValue(json, new TypeReference<>() {
            });
            boolean modalOpen = Boolean.TRUE.equals(payload.get("modalOpen"));
            String modalDescription = String.valueOf(payload.getOrDefault("modalDescription", ""));
            List<InteractiveElement> elements = readElements(payload.get("elements"));
            byte[] screenshot = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
            return new PageSnapshot(screenshot, elements, modalOpen, modalDescription);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to extract page state.", ex);
        }
    }

    @SuppressWarnings("unchecked")
    private List<InteractiveElement> readElements(Object rawElements) {
        if (!(rawElements instanceof List<?> list)) {
            return List.of();
        }
        List<InteractiveElement> elements = new ArrayList<>();
        for (Object entry : list) {
            if (!(entry instanceof Map<?, ?> map)) {
                continue;
            }
            int index = asInt(map.get("index"));
            String tagName = asString(map.get("tagName"));
            String role = asString(map.get("role"));
            String text = asString(map.get("text"));
            String placeholder = asString(map.get("placeholder"));
            String value = asString(map.get("value"));
            String selector = asString(map.get("selector"));
            boolean enabled = asBoolean(map.get("enabled"));
            boolean visible = asBoolean(map.get("visible"));
            elements.add(new InteractiveElement(index, tagName, role, text, placeholder, value, selector, enabled, visible));
        }
        return List.copyOf(elements);
    }

    private static int asInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private static String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static boolean asBoolean(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }
}