package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link MapConversions#toString(Object, Converter)}.
 */
public class MapConversions_toString_11_SBUTest {

    @Test
    public void testToString() {
        // Arrange – a deterministic map with predictable iteration order
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("alpha", 42);
        source.put("beta", true);
        source.put("gamma", "text");

        // Mock a Converter that simply prefixes the original value with "converted:"
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(String.class)))
               .thenAnswer(invocation -> "converted:" + invocation.getArgument(0));

        // Act – invoke the method under test
        String result = MapConversions.toString(source, mockConverter);

        // Assert – the result must contain the converted values in map‑style syntax
        assertNotNull("Result should not be null", result);
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));
        assertTrue("Result should contain converted entry for 'alpha'",
                result.contains("alpha=converted:42"));
        assertTrue("Result should contain converted entry for 'beta'",
                result.contains("beta=converted:true"));
        assertTrue("Result should contain converted entry for 'gamma'",
                result.contains("gamma=converted:text"));

        // Verify that the converter was called exactly once per entry
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(42), eq(String.class));
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(true), eq(String.class));
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq("text"), eq(String.class));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
