package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import org.mockito.Mockito;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#isEmpty()}.
 */
public class ConcurrentNavigableSetNullSafe_isEmpty_20_SBTest {

    @Test
    public void testIsEmpty() {
        // ----- scenario 1: internal set reports empty -----
        @SuppressWarnings("unchecked")
        NavigableSet<String> emptyMock = (NavigableSet<String>) Mockito.mock(NavigableSet.class);
        Mockito.when(emptyMock.isEmpty()).thenReturn(true);

        ConcurrentNavigableSetNullSafe<String> emptyWrapper = new ConcurrentNavigableSetNullSafe<>(emptyMock);
        assertTrue("Wrapper should report empty when internal set is empty", emptyWrapper.isEmpty());
        Mockito.verify(emptyMock).isEmpty();

        // ----- scenario 2: internal set reports not empty -----
        @SuppressWarnings("unchecked")
        NavigableSet<String> nonEmptyMock = (NavigableSet<String>) Mockito.mock(NavigableSet.class);
        Mockito.when(nonEmptyMock.isEmpty()).thenReturn(false);

        ConcurrentNavigableSetNullSafe<String> nonEmptyWrapper = new ConcurrentNavigableSetNullSafe<>(nonEmptyMock);
        assertFalse("Wrapper should report not empty when internal set is not empty", nonEmptyWrapper.isEmpty());
        Mockito.verify(nonEmptyMock).isEmpty();
    }
}
