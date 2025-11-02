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

import org.junit.jupiter.api.*;
import org.mockito.InOrder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class TVControllerTest {

    private Tuner tuner;
    private TVController controller;

    @BeforeEach
    void setUp() {
        tuner = mock(Tuner.class);
        controller = new TVController(tuner);
    }

    @Test
    void numericSingleDigitThenOK_setsChannel01() {
        when(tuner.getCurrentCH()).thenReturn("00");
        controller.pressDigit('1');
        controller.pressOK();
        verify(tuner).setCH("01");
    }

    @Test
    void twoDigitsAuto_setsChannel12() {
        when(tuner.getCurrentCH()).thenReturn("00");
        controller.pressDigit('1');
        controller.pressDigit('2');
        verify(tuner).setCH("12");
    }

    @Test
    void continuousDigits_1_2_3_4_results12_then34() {
        when(tuner.getCurrentCH()).thenReturn("00");
        controller.pressDigit('1');
        controller.pressDigit('2');
        controller.pressDigit('3');
        controller.pressDigit('4');
        InOrder inOrder = inOrder(tuner);
        inOrder.verify(tuner).setCH("12");
        inOrder.verify(tuner).setCH("34");
    }

    @Test
    void leadingZero_thenSeven_sets07() {
        when(tuner.getCurrentCH()).thenReturn("00");
        controller.pressDigit('0');
        controller.pressDigit('7');
        verify(tuner).setCH("07");
    }

    @Test
    void upDown_withoutSavedChannels_wraps() {
        when(tuner.getCurrentCH()).thenReturn("06");
        controller.pressUp();
        verify(tuner).setCH("07");

        when(tuner.getCurrentCH()).thenReturn("99");
        controller.pressUp();
        verify(tuner).setCH("00");

        when(tuner.getCurrentCH()).thenReturn("00");
        controller.pressDown();
        verify(tuner).setCH("99");

        when(tuner.getCurrentCH()).thenReturn("06");
        controller.pressDown();
        verify(tuner).setCH("05");
    }

    @Test
    void upDown_withSavedChannels_jumpsAmongSaved() {
        when(tuner.seekCH()).thenReturn("04","06","14","93", null);

        controller.pressSearch();
        List<String> saved = controller.getSavedChannels();
        assertEquals(List.of("04","06","14","93"), saved);

        when(tuner.getCurrentCH()).thenReturn("06");
        controller.pressUp();
        verify(tuner).setCH("14");

        when(tuner.getCurrentCH()).thenReturn("95");
        controller.pressUp();
        verify(tuner).setCH("04");

        when(tuner.getCurrentCH()).thenReturn("00");
        controller.pressDown();
        verify(tuner).setCH("93");
    }

    @Test
    void search_collectsAllChannels() {
        when(tuner.seekCH()).thenReturn("01","05","20", null);
        controller.pressSearch();
        assertEquals(List.of("01","05","20"), controller.getSavedChannels());
    }

    @Test
    void prefer_toggleAndNextPrefer_behavior() {
        when(tuner.getCurrentCH()).thenReturn("12");
        controller.pressPrefer();
        when(tuner.getCurrentCH()).thenReturn("08");
        controller.pressPrefer();
        when(tuner.getCurrentCH()).thenReturn("37");
        controller.pressPrefer();
        when(tuner.getCurrentCH()).thenReturn("08");
        controller.pressPrefer();

        List<String> prefers = controller.getPreferChannels();
        assertEquals(List.of("12","37"), prefers);

        when(tuner.getCurrentCH()).thenReturn("06");
        controller.pressNextPrefer();
        verify(tuner).setCH("12");

        clearInvocations(tuner);
        when(tuner.getCurrentCH()).thenReturn("37");
        controller.pressNextPrefer();
        verify(tuner).setCH("12");
    }

    @Test
    void nextPrefer_emptyDoesNothing() {
        when(tuner.getCurrentCH()).thenReturn("05");
        controller.pressNextPrefer();
        verify(tuner, never()).setCH(anyString());
    }
}
