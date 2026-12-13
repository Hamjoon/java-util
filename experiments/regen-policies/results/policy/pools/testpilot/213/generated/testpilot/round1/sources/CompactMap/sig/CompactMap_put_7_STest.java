package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#put(Object, Object)}.
 */
public class CompactMap_put_7_STest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. Inserting a new key should return null and increase the size.
        Integer previous = map.put("one", 1);
        assertNull("First insertion of a key must return null", previous);
        assertThat("Map size after first insertion", map.size(), Matchers.is(1));
        assertThat("Value associated with 'one' after first insertion", map.get("one"), Matchers.is(1));

        // 2. Inserting another new key behaves the same.
        previous = map.put("two", 2);
        assertNull("Second insertion of a new key must return null", previous);
        assertThat("Map size after second insertion", map.size(), Matchers.is(2));
        assertThat("Value associated with 'two' after insertion", map.get("two"), Matchers.is(2));

        // 3. Updating an existing key should return the old value and keep the size unchanged.
        previous = map.put("one", 10);
        assertThat("Updating an existing key must return the previous value", previous, Matchers.is(1));
        assertThat("Map size must stay the same after updating an existing key", map.size(), Matchers.is(2));
        assertThat("Value associated with 'one' after update", map.get("one"), Matchers.is(10));

        // 4. Updating the second key as well.
        previous = map.put("two", 20);
        assertThat("Updating the second key must return the previous value", previous, Matchers.is(2));
        assertThat("Map size must stay the same after second update", map.size(), Matchers.is(2));
        assertThat("Value associated with 'two' after update", map.get("two"), Matchers.is(20));

        // 5. Ensure that putting a null value is allowed (CompactMap permits null values).
        previous = map.put("one", null);
        assertThat("Putting a null value should return the previous non‑null value", previous, Matchers.is(10));
        assertThat("Map size must stay unchanged when value is replaced with null", map.size(), Matchers.is(2));
        assertNull("Value associated with 'one' should now be null", map.get("one"));
    }
}
