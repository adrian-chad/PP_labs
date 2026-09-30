package org.example;

import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StringProcessorTest {

    @Test
    void testTokenizeMultipleDelimiters() {
        String text = "слово1;; 12.5,, 01:01:20; ; слово2";
        String delimiters = ";, ";

        List<String> tokens = StringProcessor.tokenize(text, delimiters);

        assertEquals(List.of("слово1", "12.5", "01:01:20", "слово2"), tokens);
    }

    @Test
    void testExtractDoublesOnly() {
        List<String> tokens = List.of("100", "12.5", "-3.14", "1e-5", "01:02:23", "текст", "42");

        Double[] doubles = StringProcessor.extractDoubles(tokens);

        assertArrayEquals(new Double[]{12.5, -3.14, 1e-5}, doubles);
    }

    @Test
    void testExtractAndSortValidDates() {
        List<String> tokens = List.of("31:12:24", "32:13:25", "15:05:20", "12.5", "29:02:23", "01:01:22");

        Date[] dates = StringProcessor.extractAndSortDates(tokens);

        assertEquals(3, dates.length);
        SimpleDateFormat sdf = new SimpleDateFormat("dd:MM:yy");
        assertEquals("15:05:20", sdf.format(dates[0]));
        assertEquals("01:01:22", sdf.format(dates[1]));
        assertEquals("31:12:24", sdf.format(dates[2]));
    }

    @Test
    void testInsertRandomBeforeFirstDouble() {
        String text = "начало; 15.75; конец";
        List<String> tokens = StringProcessor.tokenize(text, "; ");
        Double[] doubles = StringProcessor.extractDoubles(tokens);

        String result = StringProcessor.insertRandomBeforeFirstDouble(text, tokens, doubles);

        assertTrue(result.matches("^начало; \\[\\d{3}\\] 15\\.75; конец$"));
    }

    @Test
    void testInsertRandomAtEndWhenNoDoubles() {
        String text = "только текст и целое 42";
        List<String> tokens = StringProcessor.tokenize(text, " ");
        Double[] doubles = StringProcessor.extractDoubles(tokens);

        String result = StringProcessor.insertRandomBeforeFirstDouble(text, tokens, doubles);

        assertTrue(result.matches("^только текст и целое 42 \\[\\d{3}\\]$"));
    }

    @Test
    void testRemoveShortestDigitToCyrillicSubstring() {
        String text = "abc 123длинное 9;я конец";
        String result = StringProcessor.removeShortestDigitToCyrillicSubstring(text);
        assertEquals("abc 12линное 9;я конец", result);

        String textWithDelimiter = "abc 123--длинное 9;я конец";
        String resultWithDelimiter = StringProcessor.removeShortestDigitToCyrillicSubstring(textWithDelimiter);
        assertEquals("abc 123--длинное  конец", resultWithDelimiter);
    }

    @Test
    void testRemoveShortestWhenNoMatches() {
        String text = "no cyrillic 12345 here";

        String result = StringProcessor.removeShortestDigitToCyrillicSubstring(text);

        assertEquals(text, result);
    }
}
