package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link MapConversions#toString(Object, Converter)}.
 *
 * The {@code MapConversions.toString} implementation expects the source map to contain a
 * special key – either {@code "value"} or {@code "_v"} – whose associated value is the
 * map that should be rendered as a {@code String}.  The original test passed the map
 * directly, which caused an {@code IllegalArgumentException}.  This fixed version wraps
 * the map under the required {@code "value"} key.
 */
public class MapConversions_toString_11_STest {

    @Test
    public void testToString() {
        // Arrange – create a map with predictable iteration order
        CompactLinkedMap innerMap = new CompactLinkedMap();
        innerMap.put("a", 1);
        innerMap.put("b", true);

        // Wrap the inner map in an outer map using the required key ("value")
        CompactLinkedMap outerMap = new CompactLinkedMap();
        outerMap.put("value", innerMap);

        // Arrange – mock a Converter that converts keys and values to specific strings
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("a", String.class)).thenReturn("A");
        Mockito.when(converter.convert("b", String.class)).thenReturn("B");
        Mockito.when(converter.convert(1, String.class)).thenReturn("ONE");
        Mockito.when(converter.convert(true, String.class)).thenReturn("TRUE");

        // Act – invoke the method under test
        String result = MapConversions.toString(outerMap, converter);

        // Assert – verify the string representation matches the expected format
        assertEquals("{A=ONE, B=TRUE}", result);

        // Additional sanity check – a null source should yield null (no NPE)
        assertNull(MapConversions.toString(null, converter));
    }
}
