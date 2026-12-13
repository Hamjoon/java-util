package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CaseInsensitiveMap#compute(Object, java.util.function.BiFunction)}.
 * The test verifies:
 * <ul>
 *   <li>Case‑insensitive key handling.</li>
 *   <li>Correct application of the remapping function for existing entries.</li>
 *   <li>Correct handling when the key is absent.</li>
 *   <li>Removal of an entry when the remapping function returns {@code null}.</li>
 *   <li>The return value of {@code compute} matches the map state.</li>
 * </ul>
 */
public class CaseInsensitiveMap_compute_16_SUTest {

    @Test
    public void testCompute() {
        // -----------------------------------------------------------------
        // 1. Initialise a case‑insensitive map and put an entry using mixed case.
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 10);                     // stored under "key" internally

        // -----------------------------------------------------------------
        // 2. Compute on the same logical key using a different case.
        //    The remapping function should receive the existing value (10)
        //    and return 15. The map must now contain 15 under any case variant.
        // -----------------------------------------------------------------
        Integer result1 = map.compute("kEy", (k, v) -> v + 5);
        assertEquals(Integer.valueOf(15), result1);
        assertEquals(Integer.valueOf(15), map.get("KEY"));
        assertEquals(Integer.valueOf(15), map.get("key"));
        assertEquals(Integer.valueOf(15), map.get("KeY"));

        // -----------------------------------------------------------------
        // 3. Compute on a key that is not present. The remapping function
        //    receives {@code null} for the current value and should create a new entry.
        // -----------------------------------------------------------------
        Integer result2 = map.compute("newKey", (k, v) -> (v == null) ? 1 : v + 1);
        assertEquals(Integer.valueOf(1), result2);
        assertEquals(Integer.valueOf(1), map.get("NEWKEY"));
        assertTrue(map.containsKey("newkey"));

        // -----------------------------------------------------------------
        // 4. Compute with a remapping function that returns {@code null}.
        //    This must remove the entry associated with the logical key.
        // -----------------------------------------------------------------
        Integer result3 = map.compute("KEY", (k, v) -> null);
        assertNull(result3);
        assertFalse(map.containsKey("key"));
        assertFalse(map.containsKey("KeY"));
        assertFalse(map.containsKey("KEY"));

        // -----------------------------------------------------------------
        // 5. Verify that the map now only contains the entry added in step 3.
        // -----------------------------------------------------------------
        assertEquals(1, map.size());
        assertThat(map.keySet(), Matchers.containsInAnyOrder("newKey"));
        assertEquals(Integer.valueOf(1), map.get("newkey"));
    }
}
