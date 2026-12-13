package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

// com.cedarsoftware.util.ConcurrentNavigableSetNullSafe
// public void clear()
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

        // Act: clear via the wrapper
        wrapper.clear();

        // Assert: both the wrapper and the underlying set are empty
        assertTrue(wrapper.isEmpty());
        assertTrue(underlying.isEmpty());

        // Act & Assert: calling clear again on an already‑empty set should be a no‑op and not throw
        wrapper.clear();
        assertTrue(wrapper.isEmpty());
        assertTrue(underlying.isEmpty());
    }
}
