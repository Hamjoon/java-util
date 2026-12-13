package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveMap_replace_21_SBTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a known entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Replace using a differently‑cased key – should succeed.
        Integer previous = map.replace("kEy", 2);
        assertEquals("replace should return the previous value", Integer.valueOf(1), previous);
        assertEquals("value should be updated to the new one", Integer.valueOf(2), map.get("KEY"));
        assertEquals("size should remain unchanged after replace", 1, map.size());

        // Attempt to replace a key that does not exist – should return null and not add the entry.
        Integer absentPrev = map.replace("nonexistent", 99);
        assertNull("replace on absent key should return null", absentPrev);
        assertFalse("map should not contain the absent key after replace", map.containsKey("nonexistent"));
        assertEquals("size should still be 1 after failed replace", 1, map.size());
    }
}
