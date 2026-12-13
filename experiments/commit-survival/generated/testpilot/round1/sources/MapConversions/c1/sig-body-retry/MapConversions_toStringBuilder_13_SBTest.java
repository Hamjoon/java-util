package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code MapConversions#toStringBuilder(Object, Converter)} method.
 */
public class MapConversions_toStringBuilder_13_SBTest {

    /**
     * Verifies that a map is correctly converted to a {@link StringBuilder}
     * whose {@code toString()} representation matches the map's {@code toString()}.
     */
    @Test
    public void testToStringBuilder() {
        // Arrange – create a map with a few entries
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("alpha", 123);
        map.put("beta", "xyz");
        map.put("gamma", true);

        // Use a real Converter instance with default options.
        // The default Converter will behave like an identity converter for the
        // simple types used in this test (it will ultimately call toString()).
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Act – invoke the method under test
        StringBuilder sb = MapConversions.toStringBuilder(map, converter);

        // Assert – the StringBuilder should contain the same textual representation as the map's toString()
        assertNotNull("Resulting StringBuilder must not be null", sb);
        assertEquals("StringBuilder content should match map's toString()", map.toString(), sb.toString());

        // Additional sanity check: the returned object must be a StringBuilder instance
        assertTrue("Returned object must be a StringBuilder", sb instanceof StringBuilder);
    }
}
