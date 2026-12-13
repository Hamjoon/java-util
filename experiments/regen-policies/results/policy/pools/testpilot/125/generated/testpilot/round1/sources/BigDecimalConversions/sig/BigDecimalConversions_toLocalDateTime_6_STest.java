package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verifyZeroInteractions;

public class BigDecimalConversions_toLocalDateTime_6_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a BigDecimal representing epoch seconds (2021‑01‑01T00:00:00Z)
        BigDecimal epochSeconds = new BigDecimal("1609459200");
        // Expected LocalDateTime in the system default time‑zone
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneId.systemDefault());

        // A mock Converter – the conversion should not delegate to it for a numeric input
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        LocalDateTime actual = BigDecimalConversions.toLocalDateTime(epochSeconds, mockConverter);

        // Assert
        assertEquals("The converted LocalDateTime should match the expected value", expected, actual);
        // Verify that the mock converter was never used
        verifyZeroInteractions(mockConverter);
    }
}
