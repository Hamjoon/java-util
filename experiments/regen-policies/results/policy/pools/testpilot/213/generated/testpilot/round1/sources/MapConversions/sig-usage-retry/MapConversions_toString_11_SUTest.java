package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class MapConversions_toString_11_SUTest {

    @Test
    public void testToString() {
        // ------------------------------------------------------------
        // Arrange – a deterministic map that satisfies MapConversions contract
        // ------------------------------------------------------------
        Map<String, Object> map = new LinkedHashMap<>();
        // The MapConversions.toString implementation requires a key named "value" (or "_v")
        // to be present; otherwise it throws IllegalArgumentException.
        map.put("value", "root");               // required key
        map.put("first", 1);
        map.put("second", true);
        map.put("third", "value");

        // Mock Converter – for any value it returns a predictable string
        Converter converter = mock(Converter.class);
        when(converter.convert(any(), eq(String.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return "converted:" + String.valueOf(arg);
        });

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        String result = MapConversions.toString(map, converter);

        // ------------------------------------------------------------
        // Assert – result contains the converted values in the expected order
        // ------------------------------------------------------------
        assertNotNull("Result must not be null", result);

        // The implementation uses the map's entry order (LinkedHashMap preserves insertion order)
        assertTrue("Result should contain converted value for key 'value'",
                result.contains("value=converted:root"));
        assertTrue("Result should contain converted value for key 'first'",
                result.contains("first=converted:1"));
        assertTrue("Result should contain converted value for key 'second'",
                result.contains("second=converted:true"));
        assertTrue("Result should contain converted value for key 'third'",
                result.contains("third=converted:value"));

        // Verify that the converter was called exactly once per map entry
        verify(converter, times(1)).convert(eq("root"), eq(String.class));
        verify(converter, times(1)).convert(eq(1), eq(String.class));
        verify(converter, times(1)).convert(eq(true), eq(String.class));
        verify(converter, times(1)).convert(eq("value"), eq(String.class));
        verifyNoMoreInteractions(converter);

        // ------------------------------------------------------------
        // Additional check – handling of a null source object
        // ------------------------------------------------------------
        String nullResult = MapConversions.toString(null, converter);
        assertEquals("null", nullResult);
    }
}
