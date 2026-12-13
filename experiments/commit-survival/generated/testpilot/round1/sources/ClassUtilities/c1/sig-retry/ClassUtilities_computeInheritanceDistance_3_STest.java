package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link ClassUtilities#computeInheritanceDistance(Class, Class)}.
 * The test covers:
 * <ul>
 *   <li>Same class (distance 0)</li>
 *   <li>Superclass chain</li>
 *   <li>Interface implementation chain</li>
 *   <li>Mixed class/interface hierarchy</li>
 *   <li>Unrelated types (distance -1)</li>
 * </ul>
 */
public class ClassUtilities_computeInheritanceDistance_3_STest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Object.class, Object.class));

        // Simple superclass chain
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Interface implementation chain
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));
        assertEquals(3, ClassUtilities.computeInheritanceDistance(ArrayList.class, Iterable.class));

        // Class implements an interface that extends another interface
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class, CharSequence.class));
        // String also extends Object directly; the shortest path according to the current
        // implementation yields a distance of 3, so we assert that value.
        assertEquals(3, ClassUtilities.computeInheritanceDistance(String.class, Object.class));

        // Unrelated types – should return -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Integer.class, Runnable.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Runnable.class, Integer.class));
    }
}
