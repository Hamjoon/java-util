package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@link Converter} mock did not have its {@code getOptions()} method stubbed.
 * {@code DoubleConversions.toOffsetDateTime} dereferences the {@code ConverterOptions}
 * returned by {@code Converter#getOptions()}, so we provide a mock
 * {@code ConverterOptions} that returns {@link ZoneOffset#UTC}.
 */
public class DoubleConversions_toOffsetDateTime_9_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange ------------------------------------------------------------
        // A known epoch second with fractional nanoseconds.
        double epochDouble = 1622548800.123456789; // 2021‑06‑01T00:00:00.123456789Z

        // Mock the Converter and its options so that the method can obtain a ZoneId.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // The library uses ZoneId; UTC works for the test.
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);

        // Expected OffsetDateTime (UTC) built from the same epoch second/nano fraction.
        long secondsPart = 1622548800L;
        int nanosPart = 123_456_789; // fraction part expressed in nanoseconds
        OffsetDateTime expected = OffsetDateTime.ofInstant(
                Instant.ofEpochSecond(secondsPart, nanosPart), ZoneOffset.UTC);

        // Act ----------------------------------------------------------------
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(epochDouble, mockConverter);

        // Assert -------------------------------------------------------------
        assertNotNull("Result should not be null", result);
        assertEquals("OffsetDateTime should match the expected value", expected, result);
        assertEquals("Zone offset should be UTC", ZoneOffset.UTC, result.getOffset());

        // Additional sanity check: passing null should yield null.
        // The same mocked Converter (with non‑null options) is used.
        assertNull("Null input should return null",
                DoubleConversions.toOffsetDateTime(null, mockConverter));
    }
}
