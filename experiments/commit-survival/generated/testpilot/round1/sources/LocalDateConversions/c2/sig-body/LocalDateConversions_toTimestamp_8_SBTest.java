package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.sql.Timestamp;

/**
 * Tests for {@link LocalDateConversions#toTimestamp(Object, Converter)}.
 */
public class LocalDateConversions_toTimestamp_8_SBTest {

    @Test
    public void testToTimestamp() {
        // Normal conversion – verify that the timestamp matches the epoch‑day calculation.
        LocalDate date = LocalDate.of(2021, 3, 14);
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp result = LocalDateConversions.toTimestamp(date, mockConverter);
        long expectedMillis = date.toEpochDay() * 86400L * 1000L;
        assertEquals(new Timestamp(expectedMillis), result);

        // Edge case – the Unix epoch start should produce a timestamp of 0.
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        Timestamp epochResult = LocalDateConversions.toTimestamp(epoch, null);
        assertEquals(new Timestamp(0L), epochResult);

        // Invalid input – passing a non‑LocalDate should throw a ClassCastException.
        try {
            LocalDateConversions.toTimestamp("not a LocalDate", mockConverter);
            fail("Expected ClassCastException when passing a non‑LocalDate object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes.
        }
    }
}
