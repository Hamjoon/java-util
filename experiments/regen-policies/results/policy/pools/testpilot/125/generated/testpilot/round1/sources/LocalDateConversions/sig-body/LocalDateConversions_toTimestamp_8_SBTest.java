package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactMap;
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
        // ----- Normal conversion cases -----
        // Epoch start (1970‑01‑01) should produce a Timestamp with 0 milliseconds.
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        Timestamp tsEpoch = LocalDateConversions.toTimestamp(epoch, Mockito.mock(Converter.class));
        assertEquals("Timestamp for epoch should be 0", 0L, tsEpoch.getTime());

        // A non‑trivial date (2020‑02‑29, a leap day) – compute expected millis using the same formula.
        LocalDate leapDay = LocalDate.of(2020, 2, 29);
        long expectedMillis = leapDay.toEpochDay() * 86_400L * 1_000L;
        Timestamp tsLeap = LocalDateConversions.toTimestamp(leapDay, null);
        assertEquals("Timestamp for 2020‑02‑29 is incorrect", expectedMillis, tsLeap.getTime());

        // ----- Error handling case -----
        // Supplying an object that is not a LocalDate must result in a ClassCastException.
        try {
            LocalDateConversions.toTimestamp("not a LocalDate", null);
            fail("Expected ClassCastException when passing a non‑LocalDate object");
        } catch (ClassCastException expected) {
            // Expected path – test passes.
        }
    }
}
