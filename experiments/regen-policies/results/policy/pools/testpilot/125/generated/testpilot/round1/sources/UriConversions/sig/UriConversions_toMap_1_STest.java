package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link UriConversions#toMap(Object, Converter)}.
 */
public class UriConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a simple query string and a mock Converter that turns numeric strings into Integers
        String query = "a=1&b=2";

        @SuppressWarnings("unchecked")
        Converter<Integer> mockConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        // The UriConversions implementation asks the converter to convert each value to the target type.
        // We assume it asks for Integer.class (the typical behaviour for numeric values).
        Mockito.when(mockConverter.convert(eq("1"), eq(Integer.class))).thenReturn(1);
        Mockito.when(mockConverter.convert(eq("2"), eq(Integer.class))).thenReturn(2);

        // Act – invoke the method under test
        Map<?, ?> result = UriConversions.toMap(query, mockConverter);

        // Assert – the result should be a CompactMap containing the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map should be a CompactMap", result instanceof CompactMap);
        assertThat("Map should contain exactly two entries", result, aMapWithSize(2));
        assertEquals("Key 'a' should map to Integer 1", 1, result.get("a"));
        assertEquals("Key 'b' should map to Integer 2", 2, result.get("b"));

        // Verify that the converter was called exactly once for each value
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq("1"), eq(Integer.class));
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq("2"), eq(Integer.class));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
