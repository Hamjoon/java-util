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

        // Direct interface implementation
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));

        // Interface inheritance (List extends Collection)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(List.class, Collection.class));

        // Two‑step inheritance: ArrayList → List → Collection
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));

        // Primitive wrapper hierarchy: Integer → Number → Object
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Unrelated classes → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // Null arguments → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));

        // Map interface implementation
        assertEquals(1, ClassUtilities.computeInheritanceDistance(HashMap.class, Map.class));
    }
}
