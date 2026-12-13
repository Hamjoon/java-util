package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.Instant;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalDateTime_7_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a double that represents epoch seconds with a fractional part.
        double epochDouble = 12345.678; // 12345 seconds and 0.678 of a second since 1970‑01‑01T00:00Z

        // Mock a Converter and its options so that the method can obtain a ZoneId.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);

        // Act
        LocalDateTime result = DoubleConversions.toLocalDateTime(epochDouble, mockConverter);

        // Build the expected LocalDateTime using the same conversion logic that the implementation should follow.
        long secondsPart = (long) epochDouble; // 12345
        long nanosPart   = (long) ((epochDouble - secondsPart) * 1_000_000_000L); // 678_000_000
        Instant expectedInstant = Instant.ofEpochSecond(secondsPart, nanosPart);
        LocalDateTime expected = LocalDateTime.ofInstant(expectedInstant, ZoneOffset.UTC);

        // Assert
        assertEquals("The converted LocalDateTime does not match the expected value.", expected, result);
    }
}
