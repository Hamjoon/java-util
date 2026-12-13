package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDate;

import static org.junit.Assert.*;

public class LocalDateConversions_toTimestamp_8_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Epoch start (1970‑01‑01) should produce a Timestamp of 0 ms
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        Timestamp tsEpoch = LocalDateConversions.toTimestamp(epoch, mockConverter);
        assertEquals(0L, tsEpoch.getTime());

        // 2. A regular date – verify the calculation matches LocalDate's epoch day conversion
        LocalDate sample = LocalDate.of(2021, 12, 31);
        long expectedMillis = sample.toEpochDay() * 86_400L * 1_000L; // days → seconds → milliseconds
        Timestamp tsSample = LocalDateConversions.toTimestamp(sample, mockConverter);
        assertEquals(expectedMillis, tsSample.getTime());

        // 3. Passing an incompatible type should result in a ClassCastException
        try {
            LocalDateConversions.toTimestamp("not a LocalDate", mockConverter);
            fail("Expected ClassCastException when converting a non‑LocalDate object");
        } catch (ClassCastException ignored) {
            // Expected path
        }
    }
}
