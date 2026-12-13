package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known LocalDate
        LocalDate localDate = LocalDate.of(2023, 5, 10); // 2023‑05‑10

        // The expected Instant is the start of the day at UTC
        Instant expected = localDate.atStartOfDay(ZoneOffset.UTC).toInstant();

        // Act: invoke the method under test
        Instant actual = LocalDateConversions.toInstant(localDate, null);

        // Assert: the returned Instant must match the expected one
        assertEquals(
                "Instant derived from LocalDate should be equal to the start of day at UTC",
                expected,
                actual
        );
    }
}
