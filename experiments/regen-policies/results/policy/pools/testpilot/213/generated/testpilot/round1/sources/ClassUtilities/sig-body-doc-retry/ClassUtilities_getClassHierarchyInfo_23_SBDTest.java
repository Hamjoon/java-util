package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ClassUtilities.ClassHierarchyInfo;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ClassUtilities_getClassHierarchyInfo_23_SBDTest {

    @Test
    public void testGetClassHierarchyInfo() {
        // Obtain hierarchy information for a well‑known class
        ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(java.util.ArrayList.class);
        assertNotNull("ClassHierarchyInfo should not be null", info);

        // Verify that the set of all supertypes contains the expected classes
        assertTrue(info.getAllSupertypes().contains(java.util.ArrayList.class));
        assertTrue(info.getAllSupertypes().contains(java.util.AbstractList.class));
        assertTrue(info.getAllSupertypes().contains(java.util.AbstractCollection.class));
        assertTrue(info.getAllSupertypes().contains(java.util.List.class));
        assertTrue(info.getAllSupertypes().contains(java.util.Collection.class));
        assertTrue(info.getAllSupertypes().contains(java.util.RandomAccess.class));
        assertTrue(info.getAllSupertypes().contains(java.io.Serializable.class));
        assertTrue(info.getAllSupertypes().contains(java.lang.Cloneable.class));
        assertTrue(info.getAllSupertypes().contains(java.lang.Iterable.class));
        assertTrue(info.getAllSupertypes().contains(java.lang.Object.class));

        // Verify the distance map contains the correct inheritance distances
        Map<Class<?>, Integer> distances = info.getDistanceMap();

        // distance 0 – the source class itself
        assertEquals(Integer.valueOf(0), distances.get(java.util.ArrayList.class));

        // distance 1 – direct super‑interfaces and immediate superclass
        assertEquals(Integer.valueOf(1), distances.get(java.util.AbstractList.class));
        assertEquals(Integer.valueOf(1), distances.get(java.util.List.class));
        assertEquals(Integer.valueOf(1), distances.get(java.util.RandomAccess.class));
        assertEquals(Integer.valueOf(1), distances.get(java.io.Serializable.class));
        assertEquals(Integer.valueOf(1), distances.get(java.lang.Cloneable.class));

        // distance 2 – super‑interfaces of the immediate superclass
        assertEquals(Integer.valueOf(2), distances.get(java.util.AbstractCollection.class));
        assertEquals(Integer.valueOf(2), distances.get(java.util.Collection.class));

        // distance 3 – higher‑level interfaces / Object
        assertEquals(Integer.valueOf(3), distances.get(java.lang.Iterable.class));
        assertEquals(Integer.valueOf(3), distances.get(java.lang.Object.class));
    }
}
