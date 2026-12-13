package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#containsKey(Object)}.
 */
public class CompactMap_containsKey_3_SDUTest {

    @Test
    public void testContainsKey() {
        // Create a CompactMap and populate it with a few entries, including a null key.
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 99);

        // Positive cases: keys that are present.
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Map should contain a null key", map.containsKey(null));

        // Negative cases: keys that are not present.
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));
        assertFalse("Map should not contain key of wrong type (Integer)", map.containsKey(123));

        // Remove a key and verify that containsKey reflects the change.
        map.remove("beta");
        assertFalse("After removal, map should not contain key \"beta\"", map.containsKey("beta"));

        // Use Hamcrest for an additional style of assertion.
        assertThat("containsKey should return true for existing key", map.containsKey("alpha"), Matchers.is(true));
        assertThat("containsKey should return false for missing key", map.containsKey("delta"), Matchers.is(false));
    }
}
