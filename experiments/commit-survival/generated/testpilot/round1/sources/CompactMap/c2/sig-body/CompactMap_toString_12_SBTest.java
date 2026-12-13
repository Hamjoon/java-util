package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#toString()}.
 */
public class CompactMap_toString_12_SBTest {

    @Test
    public void testToString() {
        // 1. Empty map should produce "{}"
        CompactMap<String, String> empty = new CompactMap<>();
        assertEquals("{}", empty.toString());

        // 2. Simple map with a single entry – format "{key=value}"
        CompactMap<String, Integer> simple = new CompactMap<>();
        simple.put("one", 1);
        assertEquals("{one=1}", simple.toString());

        // 3. Map that contains a reference to itself as both key and value.
        //    The implementation replaces such occurrences with "(this Map)".
        CompactMap<Object, Object> self = new CompactMap<>();
        self.put(self, "value");   // key is the map itself
        self.put("key", self);     // value is the map itself

        String result = self.toString();

        // Verify overall structure
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));
        assertThat(result, Matchers.containsString(", "));

        // Verify self‑reference handling
        assertThat(result, Matchers.containsString("(this Map)=value"));
        assertThat(result, Matchers.containsString("key=(this Map)"));
    }
}
