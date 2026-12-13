package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LongConversions}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Normal conversions (midnight, typical hour, maximum allowed value)</li>
 *   <li>Edge cases (negative value, value larger than a day)</li>
 *   <li>Invalid input types (non‑Long objects, {@code null})</li>
 *   <li>Verification of the exception message produced by {@code toLocalTime}</li>
 * </ul>
 *
 * <p>Only the public API of {@link Converter} and the classes shown in the
 * problem statement are used – no mocking frameworks or external libraries.
 */
public class LongConversionsTest {

    /** Helper that creates a minimal {@link Converter} instance required by the API. */
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor according to the provided API.
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------------- */
    /*  Basic “happy‑path” tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void toLocalTime_midnight() {
        Long millis = 0L;                       // 00:00:00.000
        LocalTime expected = LocalTime.MIDNIGHT;

        LocalTime actual = LongConversions.toLocalTime(millis, dummyConverter());

        assertEquals("Midnight conversion failed", expected, actual);
    }

    @Test
    public void toLocalTime_oneHour() {
        Long millis = 3_600_000L;                // 1 hour = 3 600 000 ms
        LocalTime expected = LocalTime.of(1, 0); // 01:00

        LocalTime actual = LongConversions.toLocalTime(millis, dummyConverter());

        assertEquals("One‑hour conversion failed", expected, actual);
    }

    @Test
    public void toLocalTime_maximumAllowedValue() {
        // 86 399 999 ms = 23:59:59.999 (the highest value accepted by the method)
        Long millis = 86_399_999L;
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000); // 999 ms = 999_000_000 ns

        LocalTime actual = LongConversions.toLocalTime(millis, dummyConverter());

        assertEquals("Maximum allowed value conversion failed", expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case / exception tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void toLocalTime_negativeValue_throwsIllegalArgumentException() {
        Long millis = -1L;

        try {
            LongConversions.toLocalTime(millis, dummyConverter());
            fail("Expected IllegalArgumentException for negative millis");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString("Input value [-1] for conversion to LocalTime must be >= 0 && <= 86399999"));
        }
    }

    @Test
    public void toLocalTime_valueExceedingOneDay_throwsIllegalArgumentException() {
        Long millis = 86_400_000L; // exactly 24 hours – one millisecond too many

        try {
            LongConversions.toLocalTime(millis, dummyConverter());
            fail("Expected IllegalArgumentException for millis > 86_399_99");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString("Input value [86400000] for conversion to LocalTime must be >= 0 && <= 86399999"));
        }
    }

    @Test
    public void toLocalTime_nonLongObject_throwsClassCastException() {
        // The method casts the input to Long without checking – a ClassCastException is expected.
        Integer notALong = 12345;

        try {
            LongConversions.toLocalTime(notALong, dummyConverter());
            fail("Expected ClassCastException when passing non‑Long object");
        } catch (ClassCastException e) {
            // The exception message is implementation‑specific; just verify the type.
        }
    }

    @Test
    public void toLocalTime_nullInput_throwsNullPointerException() {
        try {
            LongConversions.toLocalTime(null, dummyConverter());
            fail("Expected NullPointerException when passing null as the value");
        } catch (NullPointerException e) {
            // The cast (Long) null triggers NPE; verify that it propagates.
        }
    }

    @Test
    public void toLocalTime_nullConverter_isAccepted() {
        // The converter argument is not used by the implementation, so null should be fine.
        Long millis = 5_000L; // 5 seconds
        LocalTime expected = LocalTime.ofSecondOfDay(5);

        LocalTime actual = LongConversions.toLocalTime(millis, null);

        assertEquals("Conversion should succeed even when converter is null", expected, actual);
    }
}
