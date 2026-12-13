package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

public class CaseInsensitiveSet_removeAll_14_SDUTest {

    @Test
    public void testRemoveAll() {
        // --------------------------------------------------------------------
        // 1. Basic case‑insensitive removal and return value verification
        // --------------------------------------------------------------------
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Hello", "World", "Test"));

        // remove using different case variants
        boolean changed = set.removeAll(Arrays.asList("hello", "TEST"));
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("Set should contain only the element that was not removed", 1, set.size());
        assertTrue("Remaining element should be 'World' (case‑insensitive check)", set.contains("world"));
        assertTrue("Remaining element should be 'World' (different case)", set.contains("WORLD"));

        // --------------------------------------------------------------------
        // 2. No‑op removal (nothing matches) – should return false and keep set unchanged
        // --------------------------------------------------------------------
        boolean notChanged = set.removeAll(Arrays.asList("foo", "bar"));
        assertFalse("removeAll should return false when no elements are removed", notChanged);
        assertEquals("Set size must stay the same after a no‑op removal", 1, set.size());
        assertTrue("Set must still contain the original element", set.contains("World"));

        // --------------------------------------------------------------------
        // 3. Null collection argument – must throw NullPointerException
        // --------------------------------------------------------------------
        try {
            set.removeAll((Collection<?>) null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path – nothing to do
        }
    }
}
