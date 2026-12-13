package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class InstantConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        // Non‑Instant input should be delegated to the Converter
        when(mockConverter.convert("123.45", Double.class)).thenReturn(123.45);

        // Act & Assert for non‑Instant value
        double resultFromString = InstantConversions.toDouble("123.45", mockConverter);
        assertEquals(123.45, resultFromString, 0.000001);
        verify(mockConverter, times(1)).convert("123.45", Double.class);

        // Reset interactions for the next part of the test
        reset(mockConverter);

        // Instant input should be converted to epoch seconds as a double without using the Converter
        Instant instant = Instant.ofEpochSecond(10, 500_000_000); // 10.5 seconds
        double resultFromInstant = InstantConversions.toDouble(instant, mockConverter);
        assertEquals(10.5, resultFromInstant, 0.000001);
        // Ensure the converter was NOT used for Instant conversion
        verifyNoInteractions(mockConverter);
    }
}
