package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LongConversionsTest {

    /** Helper to obtain a dummy Converter instance – the implementation does not matter for these tests. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    // ----------------------------------------------------------------------
    //  1. List of public (exposed) methods in LongConversions
    // ----------------------------------------------------------------------
    // The class only contains one static conversion method:
    //   static LocalTime toLocalTime(Object from, Converter converter)
    //   – package‑private visibility (accessible from the same package, i.e., this test class).

    // ----------------------------------------------------------------------
    //  2. Basic functionality test
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalTime_BasicConversion() {
        // 1,234 milliseconds = 1 second + 234 milliseconds
        Long input = 1_234L;
        LocalTime expected = LocalTime.ofNanoOfDay(1_234L * 1_000_000L);
        LocalTime actual = LongConversions.toLocalTime(input, dummyConverter());

        assertThat("Converted LocalTime should match expected value", actual, is(expected));
    }

    // ----------------------------------------------------------------------
    //  3. Edge‑case tests – valid boundaries
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalTime_ZeroMillis() {
        Long input = 0L;
        LocalTime expected = LocalTime.MIDNIGHT; // 00:00
        LocalTime actual = LongConversions.toLocalTime(input, dummyConverter());

        assertEquals("Zero milliseconds must produce MIDNIGHT", expected, actual);
    }

    @Test
    public void testToLocalTime_MaximumMillis() {
        // Maximum valid millisecond value for a day: 86,399,999 (23:59:59.999)
        Long maxMillis = 86_399_999L;
        LocalTime expected = LocalTime.ofNanoOfDay(maxMillis * 1_000_000L);
        LocalTime actual = LongConversions.toLocalTime(maxMillis, dummyConverter());

        assertEquals("Maximum millis should convert to the last nanosecond of the day", expected, actual);
    }

    // ----------------------------------------------------------------------
    //  4. Edge‑case tests – illegal arguments (expect IllegalArgumentException)
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalTime_NegativeMillis_Throws() {
        Long negative = -1L;
        try {
            LongConversions.toLocalTime(negative, dummyConverter());
            fail("Negative millis should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0 && <= 86399999"));
            // verify the cause is from LocalTime.ofNanoOfDay
            assertThat(e.getCause(), instanceOf(RuntimeException.class));
        }
    }

    @Test
    public void testToLocalTime_ExceedsMaximumMillis_Throws() {
        Long tooLarge = 86_400_000L; // one millisecond beyond the day limit
        try {
            LongConversions.toLocalTime(tooLarge, dummyConverter());
            fail("Millis greater than max should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0 && <= 86399999"));
        }
    }

    // ----------------------------------------------------------------------
    //  5. Null and type‑mismatch handling (not caught by the method – expect runtime exceptions)
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalTime_NullInput_ThrowsNullPointerException() {
        try {
            LongConversions.toLocalTime(null, dummyConverter());
            fail("Null input should result in NullPointerException due to unboxing");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testToLocalTime_WrongObjectType_ThrowsClassCastException() {
        Integer notALong = 12345;
        try {
            LongConversions.toLocalTime(notALong, dummyConverter());
            fail("Non‑Long input should cause ClassCastException");
        } catch (ClassCastException e) {
            // expected
        }
    }

    // ----------------------------------------------------------------------
    //  6. Verify that the supplied Converter instance does not influence the result
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalTime_ConverterIrrelevant() {
        Long input = 5_000L;
        Converter first = dummyConverter();
        Converter second = dummyConverter(); // a different instance

        LocalTime firstResult = LongConversions.toLocalTime(input, first);
        LocalTime secondResult = LongConversions.toLocalTime(input, second);

        assertEquals("Result must be identical regardless of Converter instance", firstResult, secondResult);
    }
}
