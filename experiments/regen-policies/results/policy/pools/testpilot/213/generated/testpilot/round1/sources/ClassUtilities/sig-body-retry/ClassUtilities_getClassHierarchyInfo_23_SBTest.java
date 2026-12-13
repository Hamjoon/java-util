package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ClassUtilities.ClassHierarchyInfo;
import org.junit.Test;

import java.util.ArrayList;
import java.util.AbstractList;
import java.util.AbstractCollection;
import java.util.List;
import java.util.Collection;
import java.util.Set;
import java.util.Map;

import static org.junit.Assert.*;

public class ClassUtilities_getClassHierarchyInfo_23_SBTest {

    @Test
    public void testGetClassHierarchyInfo() {
        // Obtain hierarchy info for a well‑known class
        ClassHierarchyInfo info1 = ClassUtilities.getClassHierarchyInfo(ArrayList.class);
        ClassHierarchyInfo info2 = ClassUtilities.getClassHierarchyInfo(ArrayList.class);

        // The cache should return the same instance on subsequent calls
        assertSame("ClassHierarchyInfo should be cached and identical on repeated calls", info1, info2);

        // Verify root class (accessing the package‑private field directly)
        assertEquals("Root class must be the class we queried", ArrayList.class, info1.rootClass);

        // Verify that the set of all supertypes contains expected entries
        Set<Class<?>> supertypes = info1.allSupertypes;
        assertTrue("Supertypes must contain the class itself", supertypes.contains(ArrayList.class));
        assertTrue("Supertypes must contain AbstractList", supertypes.contains(AbstractList.class));
        assertTrue("Supertypes must contain AbstractCollection", supertypes.contains(AbstractCollection.class));
        assertTrue("Supertypes must contain List interface", supertypes.contains(List.class));
        assertTrue("Supertypes must contain Collection interface", supertypes.contains(Collection.class));
        assertTrue("Supertypes must contain Object", supertypes.contains(Object.class));

        // Verify distance map entries (BFS distances)
        Map<Class<?>, Integer> distances = info1.distanceMap;

        assertEquals("Distance to self must be 0", Integer.valueOf(0), distances.get(ArrayList.class));
        assertEquals("Distance to direct superclass must be 1", Integer.valueOf(1), distances.get(AbstractList.class));
        assertEquals("Distance to directly implemented interfaces must be 1", Integer.valueOf(1), distances.get(List.class));
        assertEquals("Distance to AbstractCollection (super‑superclass) must be 2", Integer.valueOf(2), distances.get(AbstractCollection.class));
        assertEquals("Distance to Collection (via List) must be 2", Integer.valueOf(2), distances.get(Collection.class));
        assertEquals("Distance to Iterable (via Collection) must be 3", Integer.valueOf(3), distances.get(Iterable.class));
    }
}
