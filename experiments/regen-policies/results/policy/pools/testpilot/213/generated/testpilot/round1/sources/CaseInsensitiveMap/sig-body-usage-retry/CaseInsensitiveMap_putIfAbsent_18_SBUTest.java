package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SBUTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // 1. Absent key – should return null and store the value
        assertNull("putIfAbsent on a missing key must return null", map.putIfAbsent("Foo", 10));
        assertEquals("Value must be stored and retrievable case‑insensitively", Integer.valueOf(10), map.get("foo"));
        assertEquals("Value must be stored and retrievable case‑insensitively", Integer.valueOf(10), map.get("FOO"));

        // 2. Existing key with different case – must not replace, must return existing value
        Integer previous = map.putIfAbsent("FOO", 20);
        assertEquals("putIfAbsent on an existing key must return the current value", Integer.valueOf(10), previous);
        assertEquals("Existing value must remain unchanged", Integer.valueOf(10), map.get("foo"));

        // 3. Null value handling – first insertion with null should succeed
        assertNull("putIfAbsent with null value on a missing key must return null", map.putIfAbsent("Bar", null));
        assertTrue("Key with null value must be present", map.containsKey("bar"));
        assertNull("Stored value must be null", map.get("BAR"));

        // 4. Attempt to putIfAbsent on the same key (different case) with a non‑null value –
        //    according to Map.putIfAbsent semantics, a null mapping is treated as absent,
        //    so the new value should be stored and the method should return null.
        Integer prevNull = map.putIfAbsent("bAr", 5);
        assertNull("putIfAbsent should return the existing null value (treated as absent)", prevNull);
        assertEquals("Value must be updated after putIfAbsent on a key that previously mapped to null",
                     Integer.valueOf(5), map.get("BAR"));
    }
}
