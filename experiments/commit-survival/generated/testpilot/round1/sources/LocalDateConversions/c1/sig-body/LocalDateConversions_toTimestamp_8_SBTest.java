package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toTimestamp(Object, Converter)}.
 */
public class LocalDateConversions_toTimestamp_8_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange
        LocalDate epochStart = LocalDate.of(1970, 1, 1); // epoch day = 0
        LocalDate arbitraryDate = LocalDate.of(2020, 1, 2); // known epoch day

        // A mock Converter – the method does not use it, but we pass it to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Timestamp tsEpochStart = LocalDateConversions.toTimestamp(epochStart, mockConverter);
        Timestamp tsArbitrary = LocalDateConversions.toTimestamp(arbitraryDate, mockConverter);

        // Assert
        // For 1970‑01‑01 the timestamp should be exactly 0 (midnight UTC).
        assertEquals("Timestamp for epoch start should be 0", 0L, tsEpochStart.getTime());

        // Compute expected milliseconds for the arbitrary date.
        long expectedMillis = arbitraryDate.toEpochDay() * 86_400_000L; // 86400 seconds * 1000 ms
        assertEquals("Timestamp for 2020‑01‑02 does not match expected epoch milliseconds",
                expectedMillis, tsArbitrary.getTime());

        // Verify that the mock Converter was never interacted with.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
