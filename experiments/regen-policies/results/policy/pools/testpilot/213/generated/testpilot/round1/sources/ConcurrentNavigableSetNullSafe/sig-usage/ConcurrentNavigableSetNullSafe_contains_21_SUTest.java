package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.NavigableSet;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConcurrentNavigableSetNullSafe_contains_21_SUTest {

    @Test
    public void testContains() {
        // Arrange – create a mock NavigableSet that defines its own contains behaviour
        @SuppressWarnings("unchecked")
        NavigableSet<String> backingSet = mock(NavigableSet.class);
        when(backingSet.contains("present")).thenReturn(true);
        when(backingSet.contains("absent")).thenReturn(false);
        // The underlying set would normally throw NPE for null; we simulate a safe return value
        when(backingSet.contains(null)).thenReturn(false);

        // Create the null‑safe wrapper around the mock
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Act & Assert – normal element present
        assertTrue("set should contain the element that the backing set reports as present", set.contains("present"));
        // Act & Assert – normal element absent
        assertFalse("set should not contain an element that the backing set reports as absent", set.contains("absent"));
        // Act & Assert – null handling (must not throw and must return false)
        assertFalse("set.contains(null) should safely return false rather than throwing", set.contains(null));

        // Verify that the wrapper delegated the call to the backing set exactly once per argument
        verify(backingSet, times(1)).contains("present");
        verify(backingSet, times(1)).contains("absent");
        verify(backingSet, times(1)).contains(null);
        verifyNoMoreInteractions(backingSet);
    }
}
