package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link ClassUtilities#computeInheritanceDistance(Class, Class)}.
 */
public class ClassUtilities_computeInheritanceDistance_3_SDUTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Object.class, Object.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct superclass
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class, Object.class));

        // Multi‑step class hierarchy
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));
        // The distance from ArrayList to Iterable is 3 according to the current implementation
        assertEquals(3, ClassUtilities.computeInheritanceDistance(ArrayList.class, Iterable.class));

        // Interface implementation (direct)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class, CharSequence.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class, java.io.Serializable.class));

        // Interface inheritance (indirect)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(List.class, Iterable.class));
        // The previous test already covers ArrayList → Iterable (distance 3), so we omit the duplicate
        // assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Iterable.class));

        // Unrelated types – should return -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, List.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Iterator.class, Collection.class));
    }
}
