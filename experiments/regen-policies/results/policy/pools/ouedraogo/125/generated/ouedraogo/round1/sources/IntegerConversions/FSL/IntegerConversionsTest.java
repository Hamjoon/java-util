package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class IntegerConversionsTest {

    private final Converter converter = new Converter(new ConverterOptions());

    /**
     * Verify that a normal positive integer is correctly forwarded to LongConversions.
     */
    @Test
    public void testPositiveIntegerIsConvertedToLocalTime() {
        Integer ms = 12345; // 12 345 milliseconds
        LocalTime expected = LongConversions.toLocalTime(ms.longValue(), converter);
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals("Positive integer should be converted to the same LocalTime as LongConversions", expected, actual);
    }

    /**
     * Verify that zero milliseconds yields midnight (00:00) and is correctly forwarded.
     */
    @Test
    public void testZeroIsConvertedToMidnight() {
        Integer ms = 0;
        LocalTime expected = LongConversions.toLocalTime(0L, converter);
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals("Zero milliseconds should map to midnight", expected, actual);
    }

    /**
     * Verify that Integer.MAX_VALUE is handled without overflow and matches LongConversions.
     */
    @Test
    public void testMaxIntIsConverted() {
        Integer ms = Integer.MAX_VALUE; // 2 147 483 647 ms
        LocalTime expected = LongConversions.toLocalTime(ms.longValue(), converter);
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals("MAX_VALUE should be converted consistently", expected, actual);
    }

    /**
     * Verify that a negative integer is forwarded to LongConversions.
     * The behaviour of LongConversions for negative values is library‑specific;
     * this test ensures that IntegerConversions does not alter the value.
     */
    @Test
    public void testNegativeIntegerIsConverted() {
        Integer ms = -5000; // -5 seconds
        LocalTime expected = LongConversions.toLocalTime(ms.longValue(), converter);
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals("Negative integer should be passed unchanged", expected, actual);
    }

    /**
     * Ensure that passing {@code null} as the source object throws a NullPointerException
     * because the unboxing of a null {@code Integer} fails.
     */
    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsNPE() {
        IntegerConversions.toLocalTime(null, converter);
    }

    /**
     * Ensure that passing an object that is not an {@code Integer} results in a {@code ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testNonIntegerInputThrowsClassCastException() {
        String notAnInteger = "12345";
        IntegerConversions.toLocalTime(notAnInteger, converter);
    }

    /**
     * Verify that the method works with an {@code Integer} that is actually a subclass
     * (e.g., {@code java.lang.Long} cannot be used, but a custom subclass of {@code Integer}
     * would still be an {@code Integer} due to final nature). This test is defensive – it
     * simply confirms that a valid {@code Integer} reference works.
     */
    @Test
    public void testIntegerReferenceWorks() {
        Integer ms = Integer.valueOf(60000); // 1 minute
        LocalTime expected = LongConversions.toLocalTime(ms.longValue(), converter);
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals(expected, actual);
    }
}
