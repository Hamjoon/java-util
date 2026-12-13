package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@link AbstractConcurrentNullSafeMap#toString()} implementation.
 */
public class AbstractConcurrentNullSafeMap_toString_27_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testToString() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The constructor of AbstractConcurrentNullSafeMap expects a raw ConcurrentMap,
        // so we cast the generic ConcurrentHashMap to the raw type to satisfy the signature.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>((ConcurrentMap) new ConcurrentHashMap<String, String>()) {
                    // No additional implementation required – all abstract members are supplied by the
                    // superclass when a backing ConcurrentMap is provided.
                };

        // Populate the map with normal, null‑key and null‑value entries.
        map.put("key1", "value1");
        map.put(null, "nullKey");
        map.put("nullValue", null);

        // Obtain the string representation.
        String result = map.toString();

        // Basic sanity checks – the string should look like a map representation.
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Verify that each entry appears in the string.  Order is not guaranteed, so we check
        // for the presence of each expected fragment.
        assertThat(result, Matchers.allOf(
                Matchers.containsString("key1=value1"),
                Matchers.containsString("null=nullKey"),
                Matchers.containsString("nullValue=null")
        ));
    }
}
