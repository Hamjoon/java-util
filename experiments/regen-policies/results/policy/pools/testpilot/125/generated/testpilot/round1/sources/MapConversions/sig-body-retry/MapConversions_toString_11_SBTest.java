package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class MapConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // Arrange – a simple map with a couple of entries
        CompactMap map = new CompactMap();
        map.put("key1", 123);
        map.put("key2", true);

        // Use the real Converter implementation with default options.
        // The default Converter can already convert any object to a String
        // by delegating to Object.toString().
        Converter converter = new Converter(new ConverterOptions());

        // Act – invoke the method under test
        String actual = MapConversions.toString(map, converter);

        // Assert – the result should be identical to the map's own toString()
        // because the default converter mirrors Object.toString().
        String expected = map.toString();
        assertEquals(expected, actual);

        // Also verify that a null source yields a null result (no NPE)
        assertNull(MapConversions.toString(null, converter));
    }
}
