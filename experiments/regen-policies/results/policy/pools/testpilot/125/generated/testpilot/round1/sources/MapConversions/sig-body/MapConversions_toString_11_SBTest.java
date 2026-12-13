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

        // A minimal Converter implementation that simply returns the
        // String representation of the supplied object.
        Converter converter = new Converter() {
            @Override
            public Object convert(Object from, Class<?> toClass) {
                // The MapConversions implementation expects the converter to
                // return an instance of the target class (String in this case).
                // Returning String.valueOf(...) satisfies that contract.
                return String.valueOf(from);
            }
        };

        // Act – invoke the method under test
        String actual = MapConversions.toString(map, converter);

        // Assert – the result should be identical to the map's own toString()
        // because the converter we supplied simply mirrors Object.toString().
        String expected = map.toString();
        assertEquals(expected, actual);

        // Also verify that a null source yields a null result (no NPE)
        assertNull(MapConversions.toString(null, converter));
    }
}
