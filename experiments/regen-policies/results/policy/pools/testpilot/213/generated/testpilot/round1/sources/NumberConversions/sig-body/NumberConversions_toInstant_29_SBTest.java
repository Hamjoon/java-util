package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link NumberConversions#toInstant(Object, Converter)}.
 */
public class NumberConversions_toInstant_29_SBTest {

    @Test
    public void testToInstant() {
        // Arrange
        long expectedEpochMilli = 1_609_459_200_123L; // 2021‑01‑01T00:00:00.123Z
        Object source = "anyString";                 // the actual value is irrelevant – the mock will supply the long
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expectedEpochMilli);

        // Act
        Instant instant = NumberConversions.toInstant(source, mockConverter);

        // Assert
        assertEquals("Instant should be created from the epoch milli returned by the converter",
                     Instant.ofEpochMilli(expectedEpochMilli), instant);
        // Verify that the converter was asked to convert the source to a Long
        Mockito.verify(mockConverter).convert(source, Long.class);
    }
}
