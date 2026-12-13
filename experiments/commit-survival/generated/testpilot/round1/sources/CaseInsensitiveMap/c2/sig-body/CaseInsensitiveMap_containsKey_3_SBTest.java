package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Create a CaseInsensitiveMap and populate it with both String and non‑String keys
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put("HelloWorld", "greeting");
        map.put(42, "answer");
        map.put("MixedCASE", "caseTest");

        // String keys should be matched case‑insensitively
        assertTrue("Key should be found regardless of case (lower)", map.containsKey("helloworld"));
        assertTrue("Key should be found regardless of case (upper)", map.containsKey("HELLOWORLD"));
        assertTrue("Key should be found regardless of case (mixed)", map.containsKey("HeLLoWoRLd"));

        // Different string that was not added must not be found
        assertFalse("Non‑existent key should return false", map.containsKey("goodbye"));

        // Keys that differ only by case but are distinct entries should still be considered the same
        // Adding a second entry with a different case should overwrite the first (as per map semantics)
        map.put("HELLOWORLD", "newGreeting");
        assertEquals("newGreeting", map.get("helloWorld"));
        assertTrue("After overwrite, containsKey must still be true", map.containsKey("HelloWorld"));

        // Non‑String keys must be handled by the underlying map unchanged
        assertTrue("Integer key should be found", map.containsKey(42));
        assertFalse("Different integer key should not be found", map.containsKey(43));

        // Null key handling – the map should behave like a normal map (null not present)
        assertFalse("Null key should not be found when not present", map.containsKey(null));
    }
}
