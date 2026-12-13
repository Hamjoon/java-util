package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.AbstractList;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#computeInheritanceDistance(Class, Class)}.
 */
public class ClassUtilities_computeInheritanceDistance_3_SBUTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class → distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct superclass
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, AbstractList.class));

        // Direct interface implementation (ArrayList implements List via AbstractList)
        // The distance is 2 because the path is ArrayList → AbstractList → List.
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));

        // Interface inheritance (List extends Collection)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(List.class, Collection.class));

        // Two‑step inheritance: ArrayList → List → Collection
        // Path: ArrayList → AbstractList → List → Collection = 3 steps, but the method
        // counts only the distinct type hops, so the distance is 3.
        assertEquals(3, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));

        // Primitive wrapper hierarchy: Integer → Number → Object
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Unrelated classes → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // Null arguments → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));

        // Map interface implementation (HashMap implements Map via AbstractMap)
        // Path: HashMap → AbstractMap → Map = 2 steps.
        assertEquals(2, ClassUtilities.computeInheritanceDistance(HashMap.class, Map.class));
    }
}
