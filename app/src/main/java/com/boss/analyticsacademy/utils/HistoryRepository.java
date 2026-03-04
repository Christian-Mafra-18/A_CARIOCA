package com.boss.analyticsacademy.utils;

import com.boss.analyticsacademy.model.HistoryItem;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class HistoryRepository {

    private static final int LIMIT = 10;
    private final ArrayDeque<HistoryItem> history = new ArrayDeque<>();

    public void add(HistoryItem item) {
        if (history.size() == LIMIT) {
            history.removeFirst();
        }
        history.addLast(item);
    }

    public List<HistoryItem> getAll() {
        return new ArrayList<>(history);
    }

    public void clear() {
        history.clear();
    }
}
