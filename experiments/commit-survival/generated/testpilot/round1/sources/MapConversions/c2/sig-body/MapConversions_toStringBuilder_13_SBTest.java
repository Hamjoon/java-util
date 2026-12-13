package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MapConversions#toStringBuilder(Object, Converter)}.
 */
public class MapConversions_toStringBuilder_13_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a simple map with a single entry
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("key", "value");

        // A minimal Converter implementation that simply returns a StringBuilder
        // containing the string representation of the supplied object.
        Converter converter = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object from, Class<T> toClass) {
                if (toClass == StringBuilder.class) {
                    return (T) new StringBuilder(String.valueOf(from));
                }
                // For any other conversion request just return null (not used in this test)
                return null;
            }
        };

        // Act – invoke the method under test
        StringBuilder sb = MapConversions.toStringBuilder(map, converter);

        // Assert – the result must be non‑null and contain the expected key/value representation
        assertNotNull("The returned StringBuilder should not be null", sb);
        String result = sb.toString();

        // The exact formatting of MapConversions is not part of the contract we are testing,
        // but we expect the key, the value and an equals sign to appear somewhere in the output.
        assertThat("Result should contain the map key", result, Matchers.containsString("key"));
        assertThat("Result should contain the map value", result, Matchers.containsString("value"));
        assertThat("Result should contain an equals sign separating key and value", result, Matchers.containsString("="));
    }
}
