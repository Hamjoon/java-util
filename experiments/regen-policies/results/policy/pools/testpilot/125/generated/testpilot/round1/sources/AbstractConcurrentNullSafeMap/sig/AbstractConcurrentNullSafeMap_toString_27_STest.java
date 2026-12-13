package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_STest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            private static final long serialVersionUID = 1L;

            // The abstract class expects a sentinel for null keys/values.
            @Override
            protected Object nullKey() {
                return "NULL_KEY";
            }

            @Override
            protected Object nullValue() {
                return "NULL_VALUE";
            }
        };

        // Empty map should render as "{}"
        assertEquals("{}", map.toString());

        // Populate the map with normal, null‑key and null‑value entries.
        map.put("a", 1);
        map.put(null, 2);
        map.put("b", null);

        // Verify the string representation contains the expected fragments.
        String result = map.toString();
        assertThat(result, Matchers.allOf(
                Matchers.containsString("a=1"),
                Matchers.containsString("NULL_KEY=2"),
                Matchers.containsString("b=NULL_VALUE")
        ));
    }
}
