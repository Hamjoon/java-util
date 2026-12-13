package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.NavigableSet;
import java.util.List;
import java.util.Arrays;
import java.lang.reflect.Method;

public class SealableNavigableSet_removeAll_30_SBTest {

    @Test
    public void testRemoveAll() throws Exception {
        // Arrange – create a mock NavigableSet and a SealableNavigableSet that wraps it
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mockSet = (NavigableSet<Integer>) Mockito.mock(NavigableSet.class);
        Mockito.when(mockSet.removeAll(Mockito.anyCollection())).thenReturn(true);

        // Explicit generic constructor – avoids diamond‑operator inference issues
        SealableNavigableSet<Integer> sealable = new SealableNavigableSet<Integer>(mockSet);

        // Act – call removeAll on an un‑sealed set
        List<Integer> toRemove = Arrays.asList(1, 2, 3);
        boolean result = sealable.removeAll(toRemove);

        // Assert – the call is delegated to the underlying set and the return value is propagated
        assertTrue("removeAll should return true as stubbed", result);
        Mockito.verify(mockSet).removeAll(toRemove);

        // -----------------------------------------------------------------
        // Seal the set.  The concrete SealableNavigableSet implementation does
        // not expose a public `seal()` method in the version used for this
        // test suite, so we invoke it reflectively.
        // -----------------------------------------------------------------
        Method sealMethod = sealable.getClass().getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        sealMethod.invoke(sealable);

        // Act & Assert – removal on a sealed set must throw IllegalStateException
        try {
            sealable.removeAll(toRemove);
            fail("Expected IllegalStateException when calling removeAll on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
