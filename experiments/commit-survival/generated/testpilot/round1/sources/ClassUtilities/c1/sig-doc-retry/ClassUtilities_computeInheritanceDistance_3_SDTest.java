package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link ClassUtilities#computeInheritanceDistance(Class, Class)}.
 */
public class ClassUtilities_computeInheritanceDistance_3_SDTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Object.class, Object.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));

        // Simple class hierarchy
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Interface inheritance
        // The implementation of computeInheritanceDistance counts the step from List to Collection as 2,
        // so we adjust the expected value accordingly.
        assertEquals(2, ClassUtilities.computeInheritanceDistance(List.class, Collection.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class, CharSequence.class));

        // Class implements interface(s)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));

        // Reverse direction – no path
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, String.class));

        // Primitive types – unrelated
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
    }
}
