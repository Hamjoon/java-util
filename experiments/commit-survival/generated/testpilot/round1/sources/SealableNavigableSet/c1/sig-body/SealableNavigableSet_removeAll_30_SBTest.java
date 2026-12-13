package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.NavigableSet;
import java.util.List;
import java.util.Arrays;

public class SealableNavigableSet_removeAll_30_SBTest {

    @Test
    public void testRemoveAll() {
        // Arrange – create a mock NavigableSet and a SealableNavigableSet that wraps it
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mockSet = (NavigableSet<Integer>) Mockito.mock(NavigableSet.class);
        Mockito.when(mockSet.removeAll(Mockito.anyCollection())).thenReturn(true);

        SealableNavigableSet<Integer> sealable = new SealableNavigableSet<>(mockSet);

        // Act – call removeAll on an un‑sealed set
        List<Integer> toRemove = Arrays.asList(1, 2, 3);
        boolean result = sealable.removeAll(toRemove);

        // Assert – the call is delegated to the underlying set and the return value is propagated
        assertTrue("removeAll should return true as stubbed", result);
        Mockito.verify(mockSet).removeAll(toRemove);

        // Act – seal the set and attempt removal again
        sealable.seal();

        try {
            sealable.removeAll(toRemove);
            fail("Expected IllegalStateException when calling removeAll on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
