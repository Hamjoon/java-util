package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_toString_12_STest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("{}", map.toString());

        // Populate the map with a couple of entries
        map.put("a", 1);
        map.put("b", 2);
        String result = map.toString();

        // The string representation must start with '{', end with '}',
        // and contain both key/value pairs regardless of order.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("a=1"),
                Matchers.containsString("b=2")
        ));
    }
}
