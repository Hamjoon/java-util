package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests the {@code OffsetDateTimeConversions.toDate(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a known epoch‑millisecond value.
        final long expectedMillis = 1_609_459_200_000L; // 2021‑01‑01T00:00:00Z

        // The real Converter class is final and requires a ConverterOptions instance.
        // Using the default options is sufficient for the conversion we need (String → Long).
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Act: invoke the method under test, passing the epoch‑millis as a String so that
        // the Converter will actually perform a conversion to Long inside toDate().
        Date result = OffsetDateTimeConversions.toDate(String.valueOf(expectedMillis), converter);

        // Assert: the returned Date must represent the same instant as the expected milliseconds.
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be constructed from the long value returned by the conversion",
                     expectedMillis, result.getTime());
    }
}
