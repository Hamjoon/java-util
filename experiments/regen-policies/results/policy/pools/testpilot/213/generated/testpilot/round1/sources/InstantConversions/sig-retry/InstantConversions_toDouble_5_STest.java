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
    public void testToDouble_WithInstant() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Instant input should be converted to epoch seconds as a double without using the Converter
        Instant instant = Instant.ofEpochSecond(10, 500_000_000); // 10.5 seconds

        // Act
        double resultFromInstant = InstantConversions.toDouble(instant, mockConverter);

        // Assert
        assertEquals(10.5, resultFromInstant, 0.000001);
        // Ensure the converter was NOT used for Instant conversion
        verifyNoInteractions(mockConverter);
    }
}
