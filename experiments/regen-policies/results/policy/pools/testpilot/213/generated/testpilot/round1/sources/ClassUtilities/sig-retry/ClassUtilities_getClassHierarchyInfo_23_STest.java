package com.cedarsoftware.util;

// com.cedarsoftware.util.ClassUtilities
// public static ClassHierarchyInfo getClassHierarchyInfo(Class<?> clazz)
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;

public class ClassUtilities_getClassHierarchyInfo_23_STest {

    @Test
    public void testGetClassHierarchyInfo() {
        // Obtain hierarchy information for a well‑known concrete class
        ClassUtilities.ClassHierarchyInfo info =
                ClassUtilities.getClassHierarchyInfo(java.util.ArrayList.class);

        // Basic non‑null checks
        assertNotNull("Info object must not be null", info);
        assertEquals("The clazz field must match the supplied class",
                java.util.ArrayList.class, info.getClazz());
        assertEquals("The direct superclass of ArrayList is AbstractList",
                java.util.AbstractList.class, info.getSuperClass());

        // Verify the direct interfaces implemented by ArrayList
        assertThat("ArrayList implements the expected direct interfaces",
                Arrays.asList(info.getInterfaces()),
                Matchers.containsInAnyOrder(
                        java.util.List.class,
                        java.util.RandomAccess.class,
                        java.lang.Cloneable.class,
                        java.io.Serializable.class));

        // Verify the ancestor chain (superclass hierarchy)
        assertThat("Ancestor chain should be AbstractList → AbstractCollection → Object",
                info.getAncestors(),
                Matchers.contains(
                        java.util.AbstractList.class,
                        java.util.AbstractCollection.class,
                        java.lang.Object.class));

        // Verify that allInterfaces includes interfaces from superclasses as well
        // (e.g., Collection, Iterable, etc.)
        assertThat("All interfaces should contain Collection (inherited via AbstractList)",
                info.getAllInterfaces(),
                Matchers.hasItem(java.util.Collection.class));
        assertThat("All interfaces should contain Iterable (inherited via Collection)",
                info.getAllInterfaces(),
                Matchers.hasItem(java.lang.Iterable.class));

        // Additional sanity checks
        assertFalse("ArrayList is not an interface", info.isInterface());
        assertFalse("ArrayList is not an array type", info.isArray());
        assertFalse("ArrayList is not a primitive type", info.isPrimitive());
    }
}
