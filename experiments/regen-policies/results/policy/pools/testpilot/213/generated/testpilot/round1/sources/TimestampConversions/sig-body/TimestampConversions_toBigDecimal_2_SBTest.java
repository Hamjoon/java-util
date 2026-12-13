package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests for {@link TimestampConversions#toBigDecimal(Object, Converter)}.
 */
public class TimestampConversions_toBigDecimal_2_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a Timestamp with known epoch‑millis and nanos
        long epochMillis = 1_622_548_800_123L; // 2021‑06‑01T12:00:00.123Z
        int nanos = 456_789;                  // additional nanoseconds
        Timestamp timestamp = new Timestamp(epochMillis);
        timestamp.setNanos(nanos);

        // The Instant that the Timestamp should produce
        Instant expectedInstant = timestamp.toInstant();

        // Mock a Converter – its behaviour is irrelevant for this test
        Converter mockConverter = Mockito.mock(Converter.class);

        // The BigDecimal we expect the static call to return
        BigDecimal expectedBigDecimal = new BigDecimal("12345.6789");

        // Mock the static method in InstantConversions
        try (MockedStatic<InstantConversions> mocked = Mockito.mockStatic(InstantConversions.class)) {
            mocked.when(() -> InstantConversions.toBigDecimal(expectedInstant, mockConverter))
                  .thenReturn(expectedBigDecimal);

            // Act – invoke the method under test
            BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, mockConverter);

            // Assert – the result should be the mocked BigDecimal
            assertEquals(expectedBigDecimal, actual);

            // Verify that the static method was called with the correct arguments
            mocked.verify(() -> InstantConversions.toBigDecimal(expectedInstant, mockConverter));
        }
    }
}
