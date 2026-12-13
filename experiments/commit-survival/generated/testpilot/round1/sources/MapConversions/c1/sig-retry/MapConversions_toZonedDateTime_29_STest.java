package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toZonedDateTime_29_STest {

    @Test
    public void testToZonedDateTime_DelegatesToConverter() {
        // ------------------------------------------------------------
        // 1) When the source object is a Map the method should delegate to the
        //    Converter.  We stub the mock to return a known ZonedDateTime and verify
        //    that the delegation occurs exactly once with the expected arguments.
        // ------------------------------------------------------------
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("anyKey", "anyValue");   // content is irrelevant for the stub

        String isoString = "2023-01-15T10:20:30+02:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(isoString);

        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(sourceMap), eq(ZonedDateTime.class))).thenReturn(expected);

        ZonedDateTime result = MapConversions.toZonedDateTime(sourceMap, mockConverter);
        assertEquals("Converted ZonedDateTime should match the stubbed value", expected, result);

        // Verify that the converter was called exactly once with the correct parameters.
        verify(mockConverter, times(1)).convert(eq(sourceMap), eq(ZonedDateTime.class));
    }

    @Test
    public void testToZonedDateTime_NullInputReturnsNull() {
        // ------------------------------------------------------------
        // 2) When the source object is null the method should return null and not
        //    invoke the Converter.
        // ------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        ZonedDateTime result = MapConversions.toZonedDateTime(null, mockConverter);
        assertNull("Null input should produce null output", result);
        verifyNoInteractions(mockConverter);
    }
}
