package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_remove_11_SUTest {

    @Test
    public void testRemove() {
        // Use a concrete implementation of AbstractConcurrentNullSafeMap.
        // ConcurrentNullSafeHashMap is the standard concrete subclass provided by the library.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // 1. Removing a key that is present should return the previous value
        map.put("one", 1);
        map.put("two", 2);
        Integer removed = map.remove("one");
        assertThat("remove should return the previous value for an existing key", removed, is(1));
        assertThat("key should no longer be present after removal", map.containsKey("one"), is(false));
        assertThat("other keys must stay untouched", map.get("two"), is(2));

        // 2. Removing a key that is absent should return null
        Integer absentRemoval = map.remove("missing");
        assertThat("remove on a missing key must return null", absentRemoval, is(nullValue()));

        // 3. Removing a null key must be null‑safe (no NPE) and return null
        Integer nullKeyRemoval = map.remove(null);
        assertThat("remove on a null key must return null and not throw", nullKeyRemoval, is(nullValue()));
    }
}
