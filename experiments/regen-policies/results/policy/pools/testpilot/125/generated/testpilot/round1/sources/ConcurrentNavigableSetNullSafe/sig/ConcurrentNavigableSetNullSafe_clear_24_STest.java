package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests the {@code clear()} method of {@link ConcurrentNavigableSetNullSafe}.
 */
public class ConcurrentNavigableSetNullSafe_clear_24_STest {

    @Test
    public void testClear() {
        // ----- Test with a real NavigableSet -----
        NavigableSet<String> realSet = new TreeSet<>();
        realSet.add("alpha");
        realSet.add("beta");
        // Ensure the set is not empty before clearing
        assertFalse("Pre‑condition failed: realSet should contain elements", realSet.isEmpty());

        // Wrap the real set with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(realSet);
        // Invoke clear on the wrapper
        wrapper.clear();
        // The underlying set must now be empty
        assertTrue("After clear() the underlying set should be empty", realSet.isEmpty());

        // ----- Test that clear() delegates to the underlying set when it is a mock -----
        @SuppressWarnings("unchecked")
        NavigableSet<String> mockSet = Mockito.mock(NavigableSet.class);
        ConcurrentNavigableSetNullSafe<String> wrapperMock = new ConcurrentNavigableSetNullSafe<>(mockSet);
        // Call clear on the wrapper
        wrapperMock.clear();
        // Verify that the wrapper forwarded the call to the mock's clear() method
        Mockito.verify(mockSet).clear();
    }
}
