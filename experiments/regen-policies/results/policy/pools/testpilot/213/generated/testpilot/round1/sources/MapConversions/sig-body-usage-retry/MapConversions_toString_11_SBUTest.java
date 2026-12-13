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
 *
 * The {@code toString} conversion expects a {@link Map} that contains a special key
 * {@code "value"} (or {@code "_v"}) whose associated value will be converted to a
 * {@code String}.  The original test attempted to pass a plain map of entries,
 * which caused an {@code IllegalArgumentException}.  This fixed test wraps the
 * deterministic map inside a container map under the required {@code "value"} key
 * and verifies that the conversion is performed exactly once on that inner map.
 */
public class MapConversions_toString_11_SBUTest {

    @Test
    public void testToString() {
        // Arrange – a deterministic map with predictable iteration order
        Map<String, Object> inner = new LinkedHashMap<>();
        inner.put("alpha", 42);
        inner.put("beta", true);
        inner.put("gamma", "text");

        // The MapConversions.toString method requires the map to contain a "value" key.
        Map<String, Object> wrapper = new LinkedHashMap<>();
        wrapper.put("value", inner);

        // Mock a Converter that simply prefixes the original value with "converted:"
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(String.class)))
               .thenAnswer(invocation -> "converted:" + invocation.getArgument(0));

        // Act – invoke the method under test
        String result = MapConversions.toString(wrapper, mockConverter);

        // Assert – the result must be the prefixed string representation of the inner map
        assertNotNull("Result should not be null", result);
        assertTrue("Result should start with 'converted:'", result.startsWith("converted:"));
        assertTrue("Result should contain the inner map's toString representation",
                result.contains(inner.toString()));

        // Verify that the converter was called exactly once for the inner map
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq(inner), eq(String.class));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
