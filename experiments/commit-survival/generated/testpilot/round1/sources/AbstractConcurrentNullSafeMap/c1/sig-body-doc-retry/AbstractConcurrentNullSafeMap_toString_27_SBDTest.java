package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBDTest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // supplying a backing ConcurrentMap as required by the constructor.
        AbstractConcurrentNullSafeMap<Object, Object> map = new AbstractConcurrentNullSafeMap<Object, Object>(new ConcurrentHashMap<>()) {
            // No additional behaviour required for the test.
        };

        // 1. Empty map should be represented as "{}".
        assertEquals("{}", map.toString());

        // 2. Populate the map with a variety of entries, including nulls and self‑references.
        map.put("a", "1");                     // normal entry
        map.put("b", null);                    // null value
        map.put(null, "nullKey");              // null key
        map.put("selfValue", map);             // value is the map itself
        map.put(map, "selfKey");               // key is the map itself

        // 3. Obtain the string representation.
        String result = map.toString();

        // 4. Basic structural checks.
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));
        assertThat(result, Matchers.containsString(", ")); // entries are separated by ", "

        // 5. Verify that each expected mapping appears in the output.
        assertThat(result, Matchers.containsString("a=1"));
        assertThat(result, Matchers.containsString("b=null"));
        assertThat(result, Matchers.containsString("null=nullKey"));
        assertThat(result, Matchers.containsString("selfValue=(this Map)"));
        assertThat(result, Matchers.containsString("(this Map)=selfKey"));
    }
}
