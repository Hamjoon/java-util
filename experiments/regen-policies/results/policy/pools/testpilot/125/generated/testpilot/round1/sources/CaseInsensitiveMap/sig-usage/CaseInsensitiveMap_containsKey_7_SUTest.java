package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_SUTest {

    @Test
    public void testContainsKey() {
        // Create a case‑insensitive map and add some string keys with mixed case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("THREE", 3);

        // The map should recognise the keys regardless of the case used in the query
        assertTrue("Key 'one' should be found (different case)", map.containsKey("one"));
        assertTrue("Key 'ONE' should be found (different case)", map.containsKey("ONE"));
        assertTrue("Key 'tWo' should be found (different case)", map.containsKey("tWo"));
        assertTrue("Key 'three' should be found (different case)", map.containsKey("three"));

        // A key that was never added must not be reported as present
        assertFalse("Key 'four' was never added", map.containsKey("four"));

        // Non‑String keys are handled normally (case‑insensitivity does not apply)
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap rawMap = new CaseInsensitiveMap(); // raw type to allow non‑String keys
        rawMap.put(42, "answer");
        rawMap.put(true, "boolean");

        assertTrue("Integer key 42 should be found", rawMap.containsKey(42));
        assertTrue("Boolean key true should be found", rawMap.containsKey(Boolean.TRUE));
        assertFalse("Integer key 99 was never added", rawMap.containsKey(99));

        // Null key – the implementation does not support null keys, so containsKey should return false
        // (if it throws NPE, the test will fail, indicating a contract violation)
        assertFalse("Null key should not be considered present", map.containsKey(null));
    }
}
