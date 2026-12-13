package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Tests for {@link OffsetDateTimeConversions#toLong(Object, Converter)}.
 *
 * The current implementation of {@code OffsetDateTimeConversions.toLong} only supports
 * {@link OffsetDateTime} as the source type. Supplying any other type (e.g. {@link Date}
 * or {@link String}) results in a {@link ClassCastException}. The test suite therefore
 * verifies the successful conversion for {@code OffsetDateTime} and asserts that
 * unsupported source types throw the expected exception.
 */
public class OffsetDateTimeConversions_toLong_2_SBTest {

    /**
     * Verify that an {@link OffsetDateTime} is correctly converted to the epoch‑millisecond
     * representation.
     */
    @Test
    public void testToLongFromOffsetDateTime() {
        // Arrange – a mock Converter (the method under test does not invoke it for the
        // supported source type, but the signature requires a non‑null instance).
        Converter converter = Mockito.mock(Converter.class);

        // Create a deterministic OffsetDateTime instance.
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 123_000_000,   // hour, minute, second, nanosecond
                ZoneOffset.UTC);           // UTC offset

        long expectedEpochMilli = odt.toInstant().toEpochMilli();

        // Act
        long actual = OffsetDateTimeConversions.toLong(odt, converter);

        // Assert
        assertEquals("Conversion from OffsetDateTime should yield the correct epoch milli",
                expectedEpochMilli, actual);
    }

    /**
     * Verify that passing a {@link Date} results in a {@link ClassCastException}.
     */
    @Test
    public void testToLongFromDateThrowsClassCastException() {
        Converter converter = Mockito.mock(Converter.class);
        Date date = new Date();

        try {
            OffsetDateTimeConversions.toLong(date, converter);
            fail("Expected ClassCastException when converting java.util.Date");
        } catch (ClassCastException e) {
            // expected – test passes
        }
    }

    /**
     * Verify that passing an ISO‑8601 {@link String} results in a {@link ClassCastException}.
     */
    @Test
    public void testToLongFromStringThrowsClassCastException() {
        Converter converter = Mockito.mock(Converter.class);
        String isoString = "2023-05-10T12:34:56.123Z";

        try {
            OffsetDateTimeConversions.toLong(isoString, converter);
            fail("Expected ClassCastException when converting a String");
        } catch (ClassCastException e) {
            // expected – test passes
        }
    }
}
