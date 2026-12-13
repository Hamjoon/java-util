package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

/**
 * Tests for {@link MapConversions#toString(Object, Converter)}.
 */
public class MapConversions_toString_11_SUTest {

    @Test
    public void testToString() {
        // Build a map with a variety of value types
        CompactMap<String, Object> map = new CompactMap<>();
        map.put("int", 42);
        map.put("str", "hello");
        map.put("list", Arrays.asList(1, 2, 3));

        // The library requires a ConverterOptions instance for the Converter constructor
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Convert the map to a string
        String result = MapConversions.toString(map, converter);

        // Basic sanity checks
        assertNotNull("Result should not be null", result);
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));

        // Verify that each entry appears in the string representation
        assertThat(result, Matchers.containsString("int=42"));
        assertThat(result, Matchers.containsString("str=hello"));
        // The list is rendered using its standard toString()
        assertThat(result, Matchers.containsString("[1, 2, 3]"));
    }
}
