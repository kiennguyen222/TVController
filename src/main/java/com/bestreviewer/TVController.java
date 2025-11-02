/**
 * Copyright 2020 by Samsung Electronics, Inc.,
 *
 * This software is the confidential and proprietary information
 * of Samsung Electronics, Inc. ("Confidential Information").  You
 * shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement
 * you entered into with Samsung.
 */

package com.bestreviewer;

import java.util.*;
import java.util.stream.Collectors;

public class TVController {
    private final Tuner tuner;
    private final StringBuilder numBuffer = new StringBuilder();
    private final NavigableSet<Integer> savedChannels = new TreeSet<>();
    private final NavigableSet<Integer> preferChannels = new TreeSet<>();

    public TVController(Tuner tuner) {
        this.tuner = tuner;
    }

    public void pressDigit(char d) {
        if (d < '0' || d > '9') return;
        numBuffer.append(d);
        while (numBuffer.length() >= 2) {
            String pair = numBuffer.substring(0, 2);
            int ch = parseChannel(pair);
            setChannelInt(ch);
            numBuffer.delete(0, 2);
        }
    }

    public void pressOK() {
        if (numBuffer.length() == 0) return;
        String s = numBuffer.toString();
        int ch = parseChannel(s);
        setChannelInt(ch);
        numBuffer.setLength(0);
    }

    public void pressUp() {
        String cur = tuner.getCurrentCH();
        int curInt = parseChannel(cur);
        if (savedChannels.isEmpty()) {
            int next = (curInt + 1) % 100;
            setChannelInt(next);
        } else {
            Integer next = savedChannels.higher(curInt);
            if (next == null) next = savedChannels.first();
            setChannelInt(next);
        }
    }

    public void pressDown() {
        String cur = tuner.getCurrentCH();
        int curInt = parseChannel(cur);
        if (savedChannels.isEmpty()) {
            int prev = (curInt - 1 + 100) % 100;
            setChannelInt(prev);
        } else {
            Integer prev = savedChannels.lower(curInt);
            if (prev == null) prev = savedChannels.last();
            setChannelInt(prev);
        }
    }

    public void pressSearch() {
        savedChannels.clear();
        String found;
        while ((found = tuner.seekCH()) != null) {
            int ch = parseChannel(found);
            savedChannels.add(ch);
        }
    }

    public List<String> getSavedChannels() {
        return savedChannels.stream()
                .map(this::formatChannel)
                .collect(Collectors.toList());
    }

    public void pressPrefer() {
        String cur = tuner.getCurrentCH();
        int curInt = parseChannel(cur);
        if (preferChannels.contains(curInt)) {
            preferChannels.remove(curInt);
        } else {
            preferChannels.add(curInt);
        }
    }

    public List<String> getPreferChannels() {
        return preferChannels.stream().map(this::formatChannel).collect(Collectors.toList());
    }

    public void pressNextPrefer() {
        if (preferChannels.isEmpty()) return;
        int curInt = parseChannel(tuner.getCurrentCH());
        Integer next = preferChannels.higher(curInt);
        if (next == null) next = preferChannels.first();
        setChannelInt(next);
    }

    private void setChannelInt(int ch) {
        ch = normalizeChannel(ch);
        tuner.setCH(formatChannel(ch));
    }
    private int parseChannel(String s) {
        if (s == null || s.isEmpty()) return 0;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            String digits = s.replaceAll("\\D", "");
            if (digits.isEmpty()) return 0;
            return Integer.parseInt(digits);
        }
    }
    private String formatChannel(int ch) {
        int n = normalizeChannel(ch);
        return String.format("%02d", n);
    }
    private int normalizeChannel(int ch) {
        int n = ch % 100;
        if (n < 0) n += 100;
        return n;
    }
}

