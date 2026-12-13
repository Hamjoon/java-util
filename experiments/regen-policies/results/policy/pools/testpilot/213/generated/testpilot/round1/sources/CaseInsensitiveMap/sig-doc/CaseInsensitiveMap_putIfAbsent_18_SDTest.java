package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CaseInsensitiveMap#putIfAbsent(Object, Object)}.
 */
public class CaseInsensitiveMap_putIfAbsent_18_SDTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map and add an initial entry.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value1");

        // putIfAbsent with a key that differs only in case should NOT replace the existing entry.
        String previous = map.putIfAbsent("kEy", "value2");
        assertThat("putIfAbsent should return the existing value for a case‑insensitive match",
                previous, Matchers.is("value1"));
        assertThat("Map size must remain unchanged after a failed putIfAbsent",
                map.size(), Matchers.is(1));
        assertThat("Original value must still be associated with the key (any case)",
                map.get("KEY"), Matchers.is("value1"));

        // putIfAbsent with a brand‑new key should insert the entry and return null.
        String absentResult = map.putIfAbsent("Other", "value3");
        assertNull("putIfAbsent should return null when the key was not previously present", absentResult);
        assertThat("Map size should increase after a successful putIfAbsent",
                map.size(), Matchers.is(2));
        assertThat("New key should be retrievable in a case‑insensitive way",
                map.get("other"), Matchers.is("value3"));
    }
}
