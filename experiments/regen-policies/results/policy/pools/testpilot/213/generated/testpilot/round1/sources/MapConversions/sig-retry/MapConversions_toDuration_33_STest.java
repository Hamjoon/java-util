package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toDuration_33_STest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter that knows how to turn a String or Number into a Duration
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq("PT5M"), eq(Duration.class))).thenReturn(Duration.ofMinutes(5));
        when(mockConverter.convert(eq(120L), eq(Duration.class))).thenReturn(Duration.ofSeconds(120));

        // Input maps that mimic the structure expected by MapConversions.toDuration
        Map<String, Object> stringMap = Collections.singletonMap("value", "PT5M");
        Map<String, Object> numberMap = Collections.singletonMap("value", 120L);
        Duration already = Duration.ofSeconds(42);
        Map<String, Object> durationMap = Collections.singletonMap("value", already);

        // Act & Assert

        // 1. String input – should be delegated to the converter
        Duration fromString = MapConversions.toDuration(stringMap, mockConverter);
        assertEquals(Duration.ofMinutes(5), fromString);

        // 2. Numeric input – should be delegated to the converter
        Duration fromNumber = MapConversions.toDuration(numberMap, mockConverter);
        assertEquals(Duration.ofSeconds(120), fromNumber);

        // 3. Already‑a‑Duration – should be returned unchanged (no converter interaction)
        Duration fromDuration = MapConversions.toDuration(durationMap, mockConverter);
        assertSame(already, fromDuration);

        // Verify that the mock was used exactly as expected
        verify(mockConverter, times(1)).convert(eq("PT5M"), eq(Duration.class));
        verify(mockConverter, times(1)).convert(eq(120L), eq(Duration.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
