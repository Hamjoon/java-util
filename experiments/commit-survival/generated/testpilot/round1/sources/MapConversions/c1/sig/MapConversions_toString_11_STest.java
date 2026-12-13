package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link MapConversions#toString(Object, Converter)}.
 */
public class MapConversions_toString_11_STest {

    @Test
    public void testToString() {
        // Arrange – create a map with predictable iteration order
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("a", 1);
        map.put("b", true);

        // Arrange – mock a Converter that converts keys and values to specific strings
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("a", String.class)).thenReturn("A");
        Mockito.when(converter.convert("b", String.class)).thenReturn("B");
        Mockito.when(converter.convert(1, String.class)).thenReturn("ONE");
        Mockito.when(converter.convert(true, String.class)).thenReturn("TRUE");

        // Act – invoke the method under test
        String result = MapConversions.toString(map, converter);

        // Assert – verify the string representation matches the expected format
        assertEquals("{A=ONE, B=TRUE}", result);

        // Additional sanity check – a null source should yield null (no NPE)
        assertNull(MapConversions.toString(null, converter));
    }
}
