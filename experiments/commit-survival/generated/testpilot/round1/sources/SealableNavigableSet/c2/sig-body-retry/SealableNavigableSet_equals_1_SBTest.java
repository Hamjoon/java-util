package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;
import java.util.Arrays;

public class SealableNavigableSet_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Prepare two equal underlying sets
        NavigableSet<Integer> underlying1 = new TreeSet<>(Arrays.asList(1, 2, 3));
        NavigableSet<Integer> underlying2 = new TreeSet<>(Arrays.asList(1, 2, 3));
        // A different underlying set
        NavigableSet<Integer> different = new TreeSet<>(Arrays.asList(4, 5, 6));

        // Create SealableNavigableSet instances (raw type – the class is not generic)
        @SuppressWarnings("rawtypes")
        SealableNavigableSet sealable1 = new SealableNavigableSet(underlying1);
        @SuppressWarnings("rawtypes")
        SealableNavigableSet sealable2 = new SealableNavigableSet(underlying2);
        @SuppressWarnings("rawtypes")
        SealableNavigableSet sealableDiff = new SealableNavigableSet(different);

        // 1. Equality with itself (reference equality)
        assertTrue("SealableNavigableSet should be equal to itself", sealable1.equals(sealable1));

        // 2. Equality delegated to the wrapped NavigableSet – compare with the raw set
        assertTrue("SealableNavigableSet should be equal to an equal underlying set",
                sealable1.equals(underlying2));

        // 3. Equality with another SealableNavigableSet wrapping an equal set should be false
        // because the implementation delegates to navSet.equals(o) where o is the other wrapper,
        // which is not a Set.
        assertFalse("SealableNavigableSet should not be equal to another wrapper instance",
                sealable1.equals(sealable2));

        // 4. Inequality with a different underlying set
        assertFalse("SealableNavigableSet should not be equal to a different set",
                sealable1.equals(different));

        // 5. Inequality with a completely unrelated object
        assertFalse("SealableNavigableSet should not be equal to an unrelated object",
                sealable1.equals("some string"));
    }
}
