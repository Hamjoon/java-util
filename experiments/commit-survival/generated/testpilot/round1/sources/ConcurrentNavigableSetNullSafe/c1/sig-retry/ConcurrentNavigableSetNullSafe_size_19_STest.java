package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.Iterator;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#size()}.
 */
public class ConcurrentNavigableSetNullSafe_size_19_STest {

    @Test
    public void testSize() {
        // Arrange: create a mock NavigableSet that reports a known size.
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mockSet = (NavigableSet<Integer>) Mockito.mock(NavigableSet.class);
        // The implementation of size() in ConcurrentNavigableSetNullSafe iterates over the set,
        // so we must also provide a non‑null iterator to avoid NPE.
        Iterator<Integer> emptyIter = Collections.emptyIterator();
        Mockito.when(mockSet.iterator()).thenReturn(emptyIter);
        // The size() method may still be called directly; we keep the stub for completeness.
        Mockito.when(mockSet.size()).thenReturn(7);

        // Act: wrap the mock set with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> wrapper = new ConcurrentNavigableSetNullSafe<>(mockSet);

        // Assert: size() should delegate to the underlying set and return the mocked value.
        assertEquals("The size reported by the wrapper should match the underlying set's size.", 7, wrapper.size());
    }
}
