package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DoubleConversions_toOffsetDateTime_9_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange
        // A known epoch second with fractional nanoseconds.
        double epochDouble = 1622548800.123456789; // 2021‑06‑01T00:00:00.123456789Z
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected OffsetDateTime (UTC) built from the same epoch second/nano fraction.
        long secondsPart = 1622548800L;
        int nanosPart = 123_456_789; // fraction part expressed in nanoseconds
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochSecond(secondsPart, nanosPart), ZoneOffset.UTC);

        // Act
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(epochDouble, mockConverter);

        // Assert
        assertNotNull("Result should not be null", result);
        assertEquals("OffsetDateTime should match the expected value", expected, result);
        assertEquals("Zone offset should be UTC", ZoneOffset.UTC, result.getOffset());

        // Additional sanity checks: passing null should yield null (method contract in Cedar library)
        assertNull("Null input should return null", DoubleConversions.toOffsetDateTime(null, mockConverter));
    }
}
