package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.TreeSet;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_floor_3_SBTest {

    @Test
    public void testFloor() {
        // underlying NavigableSet (TreeSet) that orders elements naturally
        TreeSet<String> backingSet = new TreeSet<>();

        // wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> safeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // populate the set with a null element and a few strings
        safeSet.add(null);
        safeSet.add("a");
        safeSet.add("c");

        // 1. floor of an element that is present returns the element itself
        assertEquals("a", safeSet.floor("a"));
        // 2. floor of an element that is not present returns the greatest element < the argument
        assertEquals("a", safeSet.floor("b"));
        // 3. floor of a value greater than any element returns the highest element
        assertEquals("c", safeSet.floor("d"));
        // 4. floor of null returns null (null is stored in the set)
        assertNull(safeSet.floor(null));
        // 5. floor of a value that is less than the smallest non‑null element returns null,
        //    because the masked null sentinel is considered the smallest entry.
        assertNull(safeSet.floor("0"));
    }
}
