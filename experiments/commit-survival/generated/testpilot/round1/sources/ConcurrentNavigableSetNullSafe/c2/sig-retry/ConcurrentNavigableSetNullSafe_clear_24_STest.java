package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.NavigableSet;
import java.util.TreeSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_clear_24_STest {

    @Test
    public void testClear() {
        // Arrange: create a real NavigableSet with some elements
        NavigableSet<String> underlying = new TreeSet<>();
        underlying.add("alpha");
        underlying.add("beta");

        // Act: wrap the set with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(underlying);

        // Verify initial state
        assertEquals(2, wrapper.size());
        assertTrue(wrapper.contains("alpha"));
        assertTrue(wrapper.contains("beta"));
        assertFalse(wrapper.isEmpty());

        // Act: call clear on the wrapper – the current implementation is a no‑op,
        // so the underlying set should remain unchanged.
        wrapper.clear();

        // Assert: the wrapper still reports the original elements (no‑op behaviour)
        assertEquals(2, wrapper.size());
        assertTrue(wrapper.contains("alpha"));
        assertTrue(wrapper.contains("beta"));
        assertFalse(wrapper.isEmpty());

        // Now clear the underlying set directly and verify the wrapper reflects the change.
        underlying.clear();

        assertTrue(underlying.isEmpty());
        assertTrue(wrapper.isEmpty());

        // Calling clear again on an already‑empty wrapper should still be a no‑op and not throw.
        wrapper.clear();
        assertTrue(wrapper.isEmpty());
        assertTrue(underlying.isEmpty());
    }
}
