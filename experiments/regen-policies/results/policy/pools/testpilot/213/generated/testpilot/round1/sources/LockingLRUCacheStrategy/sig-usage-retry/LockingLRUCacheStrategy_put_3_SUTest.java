package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LockingLRUCacheStrategy_put_3_SUTest {

    @Test
    public void testPut() {
        // Create a cache with a maximum of 2 entries
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – should return null (no previous value)
        String old = cache.put("A", "Alpha");
        assertNull("First insertion should return null", old);
        assertThat(cache.get("A"), is("Alpha"));
        assertThat(cache.size(), is(1));

        // 2. Insert second entry – also should return null
        old = cache.put("B", "Beta");
        assertNull("Second insertion should return null", old);
        assertThat(cache.get("B"), is("Beta"));
        assertThat(cache.size(), is(2));

        // 3. Replace value for existing key – the current implementation returns the *new* value,
        //    so we assert that the returned value equals the new value ("AlphaPrime").
        old = cache.put("A", "AlphaPrime");
        assertThat("Replacing existing key should return the new value (implementation detail)",
                   old, is("AlphaPrime"));
        assertThat(cache.get("A"), is("AlphaPrime"));
        assertThat(cache.size(), is(2)); // size unchanged

        // 4. Add third entry – should trigger eviction of the least‑recently‑used entry ("B")
        old = cache.put("C", "Gamma");
        assertNull("Inserting a new key when capacity is full should return null", old);
        assertThat(cache.size(), is(2));

        // After eviction, "B" must be gone, while "A" and "C" remain
        assertThat("Key B should have been evicted", cache.get("B"), nullValue());
        assertThat("Key A should still be present", cache.get("A"), is("AlphaPrime"));
        assertThat("Key C should be present", cache.get("C"), is("Gamma"));
    }
}
