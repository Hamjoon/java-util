package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toDuration(Object, Converter)}.
 */
public class DoubleConversions_toDuration_11_STest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter that will be used for non‑numeric inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        Duration expectedFromString = Duration.ofSeconds(5);
        Mockito.when(mockConverter.convert("5s", Duration.class)).thenReturn(expectedFromString);

        // Act – numeric conversion (Double → Duration)
        Double numericInput = 2.5;                     // 2.5 seconds
        Duration numericResult = DoubleConversions.toDuration(numericInput, mockConverter);

        // Assert – numeric conversion yields the correct Duration (2.5 s = 2500 ms)
        assertEquals(Duration.ofMillis(2500), numericResult);

        // Act – non‑numeric conversion delegated to the Converter
        Duration stringResult = DoubleConversions.toDuration("5s", mockConverter);

        // Assert – the mock Converter's result is returned unchanged
        assertEquals(expectedFromString, stringResult);
    }
}
