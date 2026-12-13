package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code MapConversions#toString(Object, Converter)} method.
 */
public class MapConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a map with a known insertion order.
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", null);   // also verify handling of null values

        // Create a mock Converter that simply returns the object's toString()
        // representation for any conversion request to String.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? null : arg.toString();
               });

        // Act – invoke the method under test.
        String result = MapConversions.toString(map, converter);

        // Assert – the string representation should match the expected format.
        // CompactLinkedMap preserves insertion order, and MapConversions builds a
        // comma‑separated list of “key=value” pairs, using the supplied Converter
        // for each value.
        assertEquals("a=1, b=2, c=null", result);
    }
}
