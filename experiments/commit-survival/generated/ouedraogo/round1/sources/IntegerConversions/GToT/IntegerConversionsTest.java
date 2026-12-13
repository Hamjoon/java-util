package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.DateTimeException;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerConversionsTest {

    // Helper to create a default Converter instance
    private Converter createDefaultConverter() {
        return new Converter(new ConverterOptions());
    }

    // ----- Basic functional tests -----
    @Test
    public void testToLocalTime_Midnight() {
        Converter converter = createDefaultConverter();
        Integer ms = 0; // 0 ms → 00:00
        LocalTime expected = LocalTime.MIDNIGHT;
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime_Noon() {
        Converter converter = createDefaultConverter();
        Integer ms = 12 * 60 * 60 * 1000; // 12 hours → 12:00
        LocalTime expected = LocalTime.NOON;
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime_RandomValue() {
        Converter converter = createDefaultConverter();
        Integer ms = 13 * 60 * 60 * 1000 + 15 * 60 * 1000 + 42 * 1000; // 13:15:42
        LocalTime expected = LocalTime.of(13, 15, 42);
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals(expected, actual);
    }

    // ----- Edge‑case / exception tests -----
    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullFrom() {
        Converter converter = createDefaultConverter();
        IntegerConversions.toLocalTime(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTime_WrongType() {
        Converter converter = createDefaultConverter();
        String notAnInteger = "1234";
        IntegerConversions.toLocalTime(notAnInteger, converter);
    }

    @Test(expected = DateTimeException.class)
    public void testToLocalTime_NegativeMilliseconds() {
        Converter converter = createDefaultConverter();
        Integer ms = -1; // invalid negative value
        IntegerConversions.toLocalTime(ms, converter);
    }

    @Test
    public void testToLocalTime_ExactlyOneDay() {
        Converter converter = createDefaultConverter();
        Integer ms = 24 * 60 * 60 * 1000; // 86,400,000 ms
        try {
            LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
            // Expected wrap‑around to midnight
            assertEquals(LocalTime.MIDNIGHT, actual);
        } catch (DateTimeException e) {
            // Acceptable if the implementation rejects the exact‑day value
        }
    }

    @Test
    public void testToLocalTime_LargePositiveValue() {
        Converter converter = createDefaultConverter();
        Integer ms = Integer.MAX_VALUE; // ~24 days in ms
        long remainderMs = ms % (24L * 60 * 60 * 1000);
        LocalTime expected = LocalTime.ofNanoOfDay(remainderMs * 1_000_000L);
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals(expected, actual);
    }
}
