package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import static org.mockito.Mockito.*;

public class BigIntegerConversions_toLocalDateTime_10_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        // Stub the converter to return a non‑null options object with a valid ZoneId
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // A known epoch‑millisecond value (2020‑09‑13T12:26:40Z)
        long epochMilli = 1_600_000_000_000L;
        BigInteger bigInt = BigInteger.valueOf(epochMilli);
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault());

        // Act
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(bigInt, mockConverter);

        // Assert – normal conversion
        assertEquals("Conversion from BigInteger epoch milliseconds should match expected LocalDateTime",
                     expected, result);

        // Act – null input
        LocalDateTime nullResult = BigIntegerConversions.toLocalDateTime(null, mockConverter);

        // Assert – null handling
        assertNull("Conversion with null source should return null", nullResult);
    }
}
