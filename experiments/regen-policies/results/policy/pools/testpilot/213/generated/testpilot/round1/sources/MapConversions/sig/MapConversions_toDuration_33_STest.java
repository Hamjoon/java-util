package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toDuration_33_STest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter that knows how to turn a String into a Duration
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq("PT5M"), eq(Duration.class))).thenReturn(Duration.ofMinutes(5));
        when(mockConverter.convert(eq(120L), eq(Duration.class))).thenReturn(Duration.ofSeconds(120));
        // The method under test should return the same Duration instance when the input is already a Duration
        Duration already = Duration.ofSeconds(42);

        // Act & Assert
        // 1. String input – should be delegated to the converter
        Duration fromString = MapConversions.toDuration("PT5M", mockConverter);
        assertEquals(Duration.ofMinutes(5), fromString);

        // 2. Numeric input – should be delegated to the converter
        Duration fromNumber = MapConversions.toDuration(120L, mockConverter);
        assertEquals(Duration.ofSeconds(120), fromNumber);

        // 3. Already‑a‑Duration – should be returned unchanged (no converter interaction)
        Duration fromDuration = MapConversions.toDuration(already, mockConverter);
        assertSame(already, fromDuration);

        // Verify that the mock was used exactly as expected
        verify(mockConverter, times(1)).convert(eq("PT5M"), eq(Duration.class));
        verify(mockConverter, times(1)).convert(eq(120L), eq(Duration.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
