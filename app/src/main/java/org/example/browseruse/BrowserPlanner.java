package org.example.browseruse;

/**
 * ページ状態から次の 1 手を決めるプランナーです。
 */
public interface BrowserPlanner {
    BrowserAction decide(String goal, PageSnapshot snapshot);
}