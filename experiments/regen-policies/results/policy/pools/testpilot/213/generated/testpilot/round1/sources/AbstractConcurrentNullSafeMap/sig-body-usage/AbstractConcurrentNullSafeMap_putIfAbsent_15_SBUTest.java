package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_putIfAbsent_15_SBUTest {

    @Test
    public void testPutIfAbsent() {
        // Use the concrete null‑safe map implementation provided by the library
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. Empty map – should return null and store the value
        Integer ret1 = map.putIfAbsent("first", 1);
        assertNull("First insertion should return null", ret1);
        assertEquals(Integer.valueOf(1), map.get("first"));

        // 2. Key already present – should return existing value and NOT replace it
        Integer ret2 = map.putIfAbsent("first", 99);
        assertEquals("Second insertion should return the previous value", Integer.valueOf(1), ret2);
        assertEquals("Value must remain unchanged", Integer.valueOf(1), map.get("first"));

        // 3. Null value handling – first insertion of null returns null, second insertion returns null and does not replace
        Integer ret3 = map.putIfAbsent("nullValue", null);
        assertNull("Inserting null value the first time should return null", ret3);
        assertTrue("Map must contain the key after inserting null value", map.containsKey("nullValue"));
        assertNull("Stored value must be null", map.get("nullValue"));

        Integer ret4 = map.putIfAbsent("nullValue", 5);
        assertNull("Inserting a non‑null value when a null is already present should return null (the previous null)", ret4);
        assertNull("Existing null value must stay unchanged", map.get("nullValue"));

        // 4. Null key handling – the map must accept a null key
        Integer ret5 = map.putIfAbsent(null, 10);
        assertNull("First insertion with null key should return null", ret5);
        assertTrue("Map must contain the null key", map.containsKey(null));
        assertEquals(Integer.valueOf(10), map.get(null));

        // 5. Subsequent putIfAbsent on the same null key – should return the existing value and not replace it
        Integer ret6 = map.putIfAbsent(null, 20);
        assertEquals("Second insertion with null key should return the previous value", Integer.valueOf(10), ret6);
        assertEquals("Value for null key must remain unchanged", Integer.valueOf(10), map.get(null));
    }
}
