package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.AbstractMap;

/**
 * Tests for {@link ClassUtilities#computeInheritanceDistance(Class, Class)}.
 */
public class ClassUtilities_computeInheritanceDistance_3_SBDUTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class → distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct interface implementation → distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));

        // Interface extends another interface → distance 2
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));

        // Direct superclass → distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(HashMap.class, AbstractMap.class));

        // Super‑class chain → distance 2 (HashMap → AbstractMap → Object)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(HashMap.class, Object.class));

        // Class hierarchy (Integer → Number → Object)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // No relationship → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Integer.class, String.class));

        // Null arguments → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, List.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(ArrayList.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
