package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit test for {@link MapConversions#toStringBuffer(Object, Converter)}.
 */
public class MapConversions_toStringBuffer_12_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange – a simple map with a single entry and a mock Converter that pretends to convert keys/values to Strings
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("k", String.class)).thenReturn("k");
        Mockito.when(mockConverter.convert("v", String.class)).thenReturn("v");

        // Act – invoke the method under test
        StringBuffer result = MapConversions.toStringBuffer(map, mockConverter);

        // Assert – the returned StringBuffer contains the expected representation
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("{k=v}", result.toString());

        // Verify – the converter was asked exactly once for each key and value
        Mockito.verify(mockConverter, Mockito.times(1)).convert("k", String.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert("v", String.class);
    }
}
