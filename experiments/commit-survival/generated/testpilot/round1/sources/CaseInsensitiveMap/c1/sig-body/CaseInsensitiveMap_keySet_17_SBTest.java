package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class CaseInsensitiveMap_keySet_17_SBTest {

    @Test
    public void testKeySet() {
        // --------------------------------------------------------------------
        // 1. Populate the map with mixed‑case keys
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // --------------------------------------------------------------------
        // 2. Verify that the keySet view is case‑insensitive for contains()
        // --------------------------------------------------------------------
        Set<String> keySet = map.keySet();
        assertTrue("keySet should contain \"one\" (case‑insensitive)", keySet.contains("one"));
        assertTrue("keySet should contain \"Two\" (case‑insensitive)", keySet.contains("Two"));
        assertFalse("keySet should not contain \"four\"", keySet.contains("four"));

        // --------------------------------------------------------------------
        // 3. Verify iterator returns plain Strings (not CaseInsensitiveString)
        // --------------------------------------------------------------------
        List<String> iterated = new ArrayList<>();
        for (String k : keySet) {
            iterated.add(k);
        }
        assertThat("iterator should return the original key strings",
                iterated, Matchers.containsInAnyOrder("One", "TWO", "three"));

        // --------------------------------------------------------------------
        // 4. Remove a key via the keySet view and check map consistency
        // --------------------------------------------------------------------
        assertTrue("remove should succeed for existing key (case‑insensitive)", keySet.remove("ONE"));
        assertFalse("map should no longer contain the removed key", map.containsKey("One"));
        assertEquals("keySet size after removal", 2, keySet.size());

        // --------------------------------------------------------------------
        // 5. removeAll – remove a collection of keys (mixed case)
        // --------------------------------------------------------------------
        boolean changed = keySet.removeAll(Arrays.asList("two", "FOUR"));
        assertTrue("removeAll should report a change when something is removed", changed);
        assertFalse("map should no longer contain \"TWO\"", map.containsKey("TWO"));
        assertEquals("keySet size after removeAll", 1, keySet.size());

        // --------------------------------------------------------------------
        // 6. retainAll – keep only the specified key
        // --------------------------------------------------------------------
        map.put("Alpha", 10);
        map.put("Beta", 20);
        Set<String> ks = map.keySet(); // fresh view after modifications
        boolean retained = ks.retainAll(Collections.singleton("alpha"));
        assertTrue("retainAll should report a change when elements are discarded", retained);
        assertEquals("keySet size after retainAll", 1, ks.size());
        assertTrue("remaining key should be \"Alpha\" (case‑insensitive)", ks.contains("ALPHA"));

        // --------------------------------------------------------------------
        // 7. clear – empty the map via the keySet view
        // --------------------------------------------------------------------
        ks.clear();
        assertTrue("map should be empty after clear()", map.isEmpty());

        // --------------------------------------------------------------------
        // 8. Re‑populate and test toArray() and hashCode()
        // --------------------------------------------------------------------
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);
        Set<String> ks2 = map.keySet();

        Object[] array = ks2.toArray();
        assertThat("toArray should contain all keys as Strings",
                Arrays.asList(array), Matchers.containsInAnyOrder("One", "TWO", "three"));

        // Expected hashCode is the sum of lower‑cased key hashCodes
        int expectedHash = "one".hashCode() + "two".hashCode() + "three".hashCode();
        assertEquals("hashCode of keySet should be based on lower‑cased keys", expectedHash, ks2.hashCode());
    }
}
