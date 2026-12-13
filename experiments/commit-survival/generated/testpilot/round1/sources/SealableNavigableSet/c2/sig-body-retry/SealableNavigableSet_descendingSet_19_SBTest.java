package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.function.Supplier;
import java.util.concurrent.atomic.AtomicBoolean;

public class SealableNavigableSet_descendingSet_19_SBTest {

    @Test
    public void testDescendingSet() {
        // Arrange: create a mutable underlying set and a seal flag supplier
        NavigableSet<Integer> base = new TreeSet<>(Arrays.asList(1, 2, 3));
        AtomicBoolean sealed = new AtomicBoolean(false);
        Supplier<Boolean> sealedSupplier = sealed::get;

        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(base, sealedSupplier);

        // Act: obtain the descending view
        NavigableSet<Integer> desc = set.descendingSet();

        // Assert: the descending view presents elements in reverse order
        assertEquals(Arrays.asList(3, 2, 1), new ArrayList<>(desc));

        // Assert: modifications through the descending view affect the original set
        desc.add(0);
        assertTrue(set.contains(0));
        assertEquals(Arrays.asList(3, 2, 1, 0), new ArrayList<>(desc));

        // Act: seal the set
        sealed.set(true);

        // Assert: any mutating operation on the descending view now throws
        // UnsupportedOperationException (the implementation throws this when sealed)
        try {
            desc.add(4);
            fail("Expected UnsupportedOperationException when adding to a sealed descending set");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
