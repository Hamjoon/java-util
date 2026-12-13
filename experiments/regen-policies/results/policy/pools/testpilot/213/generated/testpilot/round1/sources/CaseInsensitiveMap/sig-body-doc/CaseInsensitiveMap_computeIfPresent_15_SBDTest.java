package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.BiFunction;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfPresent(Object, BiFunction)}.
 */
public class CaseInsensitiveMap_computeIfPresent_15_SBDTest {

    @Test
    public void testComputeIfPresent() {
        // Create a case‑insensitive map and put an entry with mixed‑case key.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);

        // 1️⃣ Verify that computeIfPresent works with a different case
        //    and that the remapping function receives the *original* key string.
        Integer newValue = map.computeIfPresent("fOO", (k, v) -> {
            // The key supplied to the function must be exactly the one we passed.
            assertEquals("fOO", k);
            // Increment the existing value.
            return v + 10;
        });
        assertEquals(Integer.valueOf(11), newValue);
        // The map should now contain the updated value, accessible with any case.
        assertEquals(Integer.valueOf(11), map.get("FOO"));
        assertEquals(Integer.valueOf(11), map.get("foo"));

        // 2️⃣ Verify that calling computeIfPresent with a non‑existent key returns null
        //    and does not add a new entry.
        Integer absentResult = map.computeIfPresent("Bar", (k, v) -> 0);
        assertNull(absentResult);
        assertFalse(map.containsKey("Bar"));

        // 3️⃣ Verify that returning null from the remapping function removes the entry.
        Integer removedResult = map.computeIfPresent("Foo", (k, v) -> null);
        assertNull(removedResult);
        assertFalse(map.containsKey("Foo"));
    }
}
