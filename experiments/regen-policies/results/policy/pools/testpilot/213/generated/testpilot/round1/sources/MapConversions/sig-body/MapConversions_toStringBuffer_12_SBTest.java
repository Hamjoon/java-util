package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toStringBuffer(Object, Converter)}.
 */
public class MapConversions_toStringBuffer_12_SBTest {

    @Test
    public void testToStringBuffer() {
        // ----- Arrange -----
        // Simple Converter that returns the input value unchanged.
        Converter identityConverter = new Converter() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> T convert(Object from, Class<T> toClass) {
                return (T) from;
            }
        };

        // A deterministic map (LinkedHashMap) to verify ordering in the output.
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // ----- Act -----
        StringBuffer sb = MapConversions.toStringBuffer(map, identityConverter);
        String result = sb == null ? null : sb.toString();

        // ----- Assert -----
        // The result should not be null and must contain each key‑value pair.
        assertNotNull("Resulting StringBuffer should not be null for a non‑null map", sb);
        assertThat(result, Matchers.containsString("alpha=1"));
        assertThat(result, Matchers.containsString("beta=2"));
        assertThat(result, Matchers.containsString("gamma=3"));
        // The order should follow the insertion order of the LinkedHashMap.
        assertTrue("Key‑value pairs should appear in insertion order",
                result.indexOf("alpha=1") < result.indexOf("beta=2") &&
                result.indexOf("beta=2") < result.indexOf("gamma=3"));

        // Verify that a null input yields a null result (no NPE).
        assertNull("Null input should produce a null StringBuffer", MapConversions.toStringBuffer(null, identityConverter));
    }
}
