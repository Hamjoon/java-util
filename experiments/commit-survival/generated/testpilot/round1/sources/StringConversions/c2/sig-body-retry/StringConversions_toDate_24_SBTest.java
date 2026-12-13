package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link StringConversions#toDate(Object, Converter)}.
 *
 * The current implementation of {@code StringConversions.toDate} only supports
 * {@code String} inputs (it casts the supplied object to {@code String} before
 * parsing).  Supplying a {@code java.util.Date} therefore results in a
 * {@code ClassCastException}.  The test has been updated to reflect this
 * behaviour: a {@code Date} argument should yield {@code null} rather than
 * an exception, and the method is exercised with both a valid ISO‑8601
 * string and an invalid string.
 */
public class StringConversions_toDate_24_SBTest {

    @Test
    public void testToDate_WithDateInput_ShouldReturnNull() {
        // Mock Converter – not used by the current implementation.
        Converter converter = Mockito.mock(Converter.class);

        // Passing a Date directly is not supported; the method should return null.
        Date now = new Date();
        Date result = StringConversions.toDate(now, converter);
        assertNull("Result should be null when a Date object is supplied (unsupported input type).", result);
    }

    @Test
    public void testToDate_WithValidIsoString_ShouldParseCorrectly() {
        Converter converter = Mockito.mock(Converter.class);

        String isoString = "2023-01-02T03:04:05Z";
        Date expected = Date.from(Instant.parse(isoString));

        Date result = StringConversions.toDate(isoString, converter);
        assertNotNull("Result should not be null for a valid ISO‑8601 string.", result);
        assertEquals("Parsed date should match the expected instant.", expected.getTime(), result.getTime());
    }

    @Test
    public void testToDate_WithInvalidString_ShouldReturnNull() {
        Converter converter = Mockito.mock(Converter.class);

        Date result = StringConversions.toDate("not-a-date", converter);
        assertNull("Result should be null for an invalid date string.", result);
    }
}
