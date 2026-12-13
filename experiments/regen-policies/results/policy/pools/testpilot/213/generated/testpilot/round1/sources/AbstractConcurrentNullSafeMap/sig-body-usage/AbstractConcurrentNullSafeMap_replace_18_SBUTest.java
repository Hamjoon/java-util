package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_18_SBUTest {

    @Test
    public void testReplace() {
        // Use the concrete implementation provided by the library.
        ConcurrentHashMapNullSafe<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. replace on a missing key should return null and not create an entry.
        Integer resultMissing = map.replace("missing", 42);
        assertNull("replace on absent key must return null", resultMissing);
        assertFalse("map must not contain the key after replace on absent key", map.containsKey("missing"));

        // 2. put a null value using putIfAbsent (null‑safe) and verify it is stored as null.
        map.putIfAbsent("key", null);
        assertTrue("key should be present after putIfAbsent", map.containsKey("key"));
        assertNull("value associated with key must be null", map.get("key"));

        // 3. replace the null value with a non‑null value.
        Integer previous = map.replace("key", 100);
        assertNull("replace should return the previous null value", previous);
        assertEquals("value after replace must be the new non‑null value", Integer.valueOf(100), map.get("key"));

        // 4. replace the existing non‑null value with another non‑null value.
        Integer old = map.replace("key", 200);
        assertEquals("replace must return the previous value", Integer.valueOf(100), old);
        assertEquals("value after second replace must be updated", Integer.valueOf(200), map.get("key"));

        // 5. replace the existing value with null.
        Integer beforeNull = map.replace("key", null);
        assertEquals("replace must return the previous non‑null value", Integer.valueOf(200), beforeNull);
        assertTrue("key must still be present after replacing with null", map.containsKey("key"));
        assertNull("value must now be null after replace with null", map.get("key"));
    }
}
