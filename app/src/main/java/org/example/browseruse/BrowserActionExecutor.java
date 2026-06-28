package org.example.browseruse;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;

/**
 * 番号付き要素を実際に操作します。
 */
public final class BrowserActionExecutor {
    public void execute(Page page, PageSnapshot snapshot, BrowserAction action) {
        if (action == null || action.type() == null || action.type() == BrowserActionType.DONE) {
            return;
        }

        Locator locator = resolveLocator(page, snapshot, action);

        switch (action.type()) {
            case CLICK -> {
                if (locator != null) {
                    locator.click();
                }
            }
            case TYPE -> {
                if (locator != null) {
                    locator.fill(action.value() == null ? "" : action.value());
                } else {
                    fallbackType(page, action.value());
                }
            }
            case SELECT -> {
                if (locator != null) {
                    locator.selectOption(new SelectOption().setLabel(action.value()));
                }
            }
            case PRESS -> {
                String key = action.value() == null || action.value().isBlank() ? "Enter" : action.value();
                if (locator != null) {
                    locator.press(key);
                } else {
                    page.keyboard().press(key);
                }
            }
            case DONE -> {
                return;
            }
        }
    }

    private Locator resolveLocator(Page page, PageSnapshot snapshot, BrowserAction action) {
        if (action.target() > 0) {
            return snapshot.findElement(action.target())
                    .map(element -> page.locator(element.selector()).first())
                    .orElse(null);
        }
        return null;
    }

    private void fallbackType(Page page, String value) {
        Locator focused = page.locator("input:focus, textarea:focus, [contenteditable='true']:focus").first();
        if (focused.count() > 0) {
            focused.fill(value == null ? "" : value);
        } else {
            page.keyboard().type(value == null ? "" : value);
        }
    }
}