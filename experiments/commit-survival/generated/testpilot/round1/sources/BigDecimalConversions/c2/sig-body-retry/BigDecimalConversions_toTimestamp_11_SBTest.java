package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BigDecimalConversions_toTimestamp_11_SBTest {

    /**
     * Verify that {@link BigDecimalConversions#toTimestamp(Object, Converter)} correctly converts a
     * {@link java.math.BigDecimal} representing epoch‑millis into a {@link Timestamp}.  The method
     * should not attempt to use the supplied {@link Converter} for a {@code BigDecimal} input, so we
     * mock the converter and verify that it is never invoked.
     */
    @Test
    public void testToTimestampFromBigDecimal() {
        // Arrange – an instant we want to end up with as a Timestamp
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        long epochMillis = instant.toEpochMilli();               // 1672578896000L
        BigDecimal bigDecimalMillis = BigDecimal.valueOf(epochMillis);
        Timestamp expectedTimestamp = Timestamp.from(instant);

        // A mock Converter – it should never be called for a BigDecimal input
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Timestamp actualTimestamp = BigDecimalConversions.toTimestamp(bigDecimalMillis, mockConverter);

        // Assert – the conversion result must match the expected Timestamp
        assertThat("The returned Timestamp should match the expected value",
                actualTimestamp, is(equalTo(expectedTimestamp)));

        // Verify that the mock Converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
