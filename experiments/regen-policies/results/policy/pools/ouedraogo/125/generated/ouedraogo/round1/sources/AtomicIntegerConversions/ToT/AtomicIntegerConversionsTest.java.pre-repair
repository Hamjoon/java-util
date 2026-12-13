package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    private final Converter converter = new Converter(new ConverterOptions());

    /* --------------------------------------------------------------
     * toAtomicInteger tests
     * -------------------------------------------------------------- */

    @Test
    public void testToAtomicIntegerCopiesValue() {
        AtomicInteger source = new AtomicInteger(42);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, converter);

        // Verify that a new instance is created and the value matches
        assertNotSame("Result should be a new instance", source, result);
        assertEquals("Result should have the same int value as the source", source.intValue(), result.intValue());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullFromThrowsNPE() {
        // Passing null should cause a NullPointerException when the cast is performed
        AtomicIntegerConversions.toAtomicInteger(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerWrongTypeThrowsClassCastException() {
        // Passing an object that is not an AtomicInteger should cause a ClassCastException
        String notAnAtomicInteger = "I am not an AtomicInteger";
        AtomicIntegerConversions.toAtomicInteger(notAnAtomicInteger, converter);
    }

    /* --------------------------------------------------------------
     * toLocalTime tests
     * -------------------------------------------------------------- */

    @Test
    public void testToLocalTimeDelegatesCorrectly() {
        // Choose a value that is comfortably within the range of a LocalTime (0‑23:59:59)
        int secondsOfDay = 12 * 60 * 60 + 34 * 60 + 56; // 12:34:56
        AtomicInteger source = new AtomicInteger(secondsOfDay);

        LocalTime expected = LongConversions.toLocalTime((long) secondsOfDay, converter);
        LocalTime actual = AtomicIntegerConversions.toLocalTime(source, converter);

        assertEquals("AtomicIntegerConversions should delegate to LongConversions correctly", expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNullFromThrowsNPE() {
        // Null source leads to NPE during the cast
        AtomicIntegerConversions.toLocalTime(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTimeWrongTypeThrowsClassCastException() {
        // Passing a non‑AtomicInteger should result in a ClassCastException
        Double notAnAtomicInteger = 123.45;
        AtomicIntegerConversions.toLocalTime(notAnAtomicInteger, converter);
    }

    @Test
    public void testToLocalTimeWithNegativeValue() {
        // Negative values are allowed by LongConversions – we just verify the delegation works
        int negativeSeconds = -1; // Represents 23:59:59 of the previous day in many implementations
        AtomicInteger source = new AtomicInteger(negativeSeconds);

        LocalTime expected = LongConversions.toLocalTime((long) negativeSeconds, converter);
        LocalTime actual = AtomicIntegerConversions.toLocalTime(source, converter);

        assertEquals("Negative atomic integer value should be converted consistently", expected, actual);
    }

    @Test
    public void testToLocalTimeWithZero() {
        AtomicInteger source = new AtomicInteger(0);
        LocalTime expected = LongConversions.toLocalTime(0L, converter);
        LocalTime actual = AtomicIntegerConversions.toLocalTime(source, converter);
        assertEquals("Zero value should map to LocalTime.MIDNIGHT", expected, actual);
    }
}
