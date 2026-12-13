package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class LocalTimeConversions_toDouble_4_STest {

    @Test
    public void testToDouble_WithLocalTimeArgument() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime sampleTime = LocalTime.of(13, 45, 30, 500_000_000); // 13:45:30.5
        double expected = sampleTime.toSecondOfDay() + sampleTime.getNano() / 1_000_000_000.0;

        // Act
        double result = LocalTimeConversions.toDouble(sampleTime, mockConverter);

        // Assert
        assertEquals("Conversion from LocalTime should yield correct double value",
                expected, result, 1e-9);
        // No interaction with the converter for a LocalTime argument
        verify(mockConverter, times(0)).convert(Mockito.any(), Mockito.any());
    }

    @Test
    public void testToDouble_WithInvalidArgumentThrowsClassCastException() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String invalidInput = "13:45:30.5";

        // Act & Assert
        try {
            LocalTimeConversions.toDouble(invalidInput, mockConverter);
            fail("Expected ClassCastException when passing a non‑LocalTime argument");
        } catch (ClassCastException e) {
            // expected exception
        }

        // Verify that the converter was never invoked
        verify(mockConverter, times(0)).convert(Mockito.any(), Mockito.any());
    }
}
