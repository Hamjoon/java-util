package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LocalTimeConversions_toDouble_4_STest {

    @Test
    public void testToDouble() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime sampleTime = LocalTime.of(13, 45, 30, 500_000_000); // 13:45:30.5
        double expected = sampleTime.toSecondOfDay() + sampleTime.getNano() / 1_000_000_000.0;

        // Act & Assert – direct LocalTime input (converter should not be used)
        double resultFromLocalTime = LocalTimeConversions.toDouble(sampleTime, mockConverter);
        assertEquals("Conversion from LocalTime should yield correct double value", expected, resultFromLocalTime, 1e-9);
        // No interaction with the converter for a LocalTime argument
        verify(mockConverter, times(0)).convert(Mockito.any(), Mockito.any());

        // Arrange – String input that must be converted via the Converter
        String timeString = "13:45:30.5";
        when(mockConverter.convert(eq(timeString), eq(LocalTime.class))).thenReturn(sampleTime);

        // Act – String input
        double resultFromString = LocalTimeConversions.toDouble(timeString, mockConverter);
        assertEquals("Conversion from String via Converter should yield same double value", expected, resultFromString, 1e-9);

        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(timeString), eq(LocalTime.class));
    }
}
