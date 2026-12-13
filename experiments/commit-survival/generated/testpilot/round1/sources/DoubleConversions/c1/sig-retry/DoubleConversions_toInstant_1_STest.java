package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;

import static org.junit.Assert.*;

public class DoubleConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter (the method under test does not use it for Double inputs)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should throw NullPointerException
        // (the current implementation of DoubleConversions.toInstant does not guard against null)
        assertThrows(NullPointerException.class,
                () -> DoubleConversions.toInstant(null, mockConverter));

        // Act & Assert – Double with fractional seconds
        Double withFraction = 1622548800.123456789; // 2021‑06‑01T12:00:00.123456789Z
        Instant expectedWithFraction = Instant.ofEpochSecond(1622548800L, 123456789L);
        Instant actualWithFraction = DoubleConversions.toInstant(withFraction, mockConverter);
        assertEquals(expectedWithFraction, actualWithFraction);

        // Act & Assert – Double that represents a whole number of seconds
        Double wholeSeconds = 1622548800.0; // 2021‑06‑01T12:00:00Z
        Instant expectedWhole = Instant.ofEpochSecond(1622548800L);
        Instant actualWhole = DoubleConversions.toInstant(wholeSeconds, mockConverter);
        assertEquals(expectedWhole, actualWhole);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
