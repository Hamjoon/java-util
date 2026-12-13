package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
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
        Mockito.when(mockSet.size()).thenReturn(7);

        // Act: wrap the mock set with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> wrapper = new ConcurrentNavigableSetNullSafe<>(mockSet);

        // Assert: size() should delegate to the underlying set and return the mocked value.
        assertEquals("The size reported by the wrapper should match the underlying set's size.", 7, wrapper.size());
    }
}
