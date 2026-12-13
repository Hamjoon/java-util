package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#put(Object, Object)}.
 */
public class CompactMap_put_6_SDUTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. Inserting a new key should return null and increase the size
        Integer previous = map.put("alpha", 10);
        assertNull("First insertion should return null", previous);
        assertThat("Map size after first insertion", map.size(), Matchers.is(1));
        assertThat("Value associated with 'alpha' after first insertion", map.get("alpha"), Matchers.is(10));

        // 2. Inserting the same key again should return the old value and not change the size
        previous = map.put("alpha", 20);
        assertThat("Second insertion should return previous value", previous, Matchers.is(10));
        assertThat("Map size after updating existing key", map.size(), Matchers.is(1));
        assertThat("Value associated with 'alpha' after update", map.get("alpha"), Matchers.is(20));

        // 3. Inserting a different key with a null value should be allowed and return null
        previous = map.put("beta", null);
        assertNull("Inserting a new key with null value should return null", previous);
        assertThat("Map size after inserting null value", map.size(), Matchers.is(2));
        assertTrue("Map should contain key 'beta'", map.containsKey("beta"));
        assertNull("Value associated with 'beta' should be null", map.get("beta"));

        // 4. Re‑inserting the null value under the same key should return the previous null
        previous = map.put("beta", null);
        assertNull("Re‑inserting null should return previous null", previous);
        assertThat("Map size should remain unchanged after re‑inserting null", map.size(), Matchers.is(2));
    }
}
