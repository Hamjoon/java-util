package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class MapConversions_toStringBuffer_12_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange: create a map with a known insertion order
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Use the real Converter implementation (requires ConverterOptions)
        Converter converter = new Converter(new ConverterOptions());

        // Act: invoke the method under test
        StringBuffer result = MapConversions.toStringBuffer(map, converter);

        // Assert: verify the result is as expected
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("Map should be rendered in insertion order with standard format",
                     "{a=1, b=2}", result.toString());
    }
}
