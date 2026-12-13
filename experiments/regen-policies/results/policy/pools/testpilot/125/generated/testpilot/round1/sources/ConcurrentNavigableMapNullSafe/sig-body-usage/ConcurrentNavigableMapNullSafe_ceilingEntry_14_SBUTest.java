package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_SBUTest {

    @Test
    public void testCeilingEntry() {
        // Create a map that uses natural ordering of Integer keys
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();

        // Populate the map with several entries
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");

        // 1. key that is between two existing keys → should return the next higher entry
        Map.Entry<Integer, String> entry = map.ceilingEntry(15);
        assertNotNull("Ceiling entry for 15 should not be null", entry);
        assertThat(entry.getKey(), is(20));
        assertThat(entry.getValue(), is("twenty"));

        // 2. key that exactly matches an existing key → should return that entry
        entry = map.ceilingEntry(10);
        assertNotNull("Ceiling entry for 10 should not be null", entry);
        assertThat(entry.getKey(), is(10));
        assertThat(entry.getValue(), is("ten"));

        // 3. key greater than any existing key → should return null
        entry = map.ceilingEntry(35);
        assertNull("Ceiling entry for 35 should be null", entry);

        // 4. null key handling – the wrapper allows null keys by masking them.
        //    Insert a null key and verify that ceilingEntry(null) returns that entry.
        map.put(null, "nullValue");
        entry = map.ceilingEntry(null);
        assertNotNull("Ceiling entry for null should not be null", entry);
        assertNull("Key of the ceiling entry for null should be null", entry.getKey());
        assertThat(entry.getValue(), is("nullValue"));

        // 5. After inserting a null key, a non‑null key that is greater than null
        //    should still return the correct ceiling entry.
        entry = map.ceilingEntry(5);
        assertNotNull("Ceiling entry for 5 should not be null", entry);
        // The null key is considered the smallest, so the ceiling of 5 is the entry with key 10
        assertThat(entry.getKey(), is(10));
        assertThat(entry.getValue(), is("ten"));
    }
}
