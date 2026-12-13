package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /*  List of public methods (extracted from ClassUtilities)                */
    /* ---------------------------------------------------------------------- */
    // public static void addPermanentClassAlias(Class<?> clazz, String alias)
    // public static void removePermanentClassAlias(String alias)
    // public static int computeInheritanceDistance(Class<?> source, Class<?> destination)
    // public static boolean isPrimitive(Class<?> c)
    // public static Class<?> forName(String name, ClassLoader classLoader)
    // public static boolean isClassFinal(Class<?> c)
    // public static boolean areAllConstructorsPrivate(Class<?> c)
    // public static Class<?> toPrimitiveWrapperClass(Class<?> primitiveClass)
    // public static boolean doesOneWrapTheOther(Class<?> x, Class<?> y)
    // public static ClassLoader getClassLoader()
    // public static ClassLoader getClassLoader(final Class<?> anchorClass)

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAndRemovePermanentClassAlias() throws Exception {
        String alias = "myStringAlias";
        Class<?> target = String.class;

        // Ensure alias does not exist
        ClassUtilities.removePermanentClassAlias(alias);
        assertNull(ClassUtilities.forName(alias, ClassUtilities.getClassLoader()));

        // Add alias and verify lookup works
        ClassUtilities.addPermanentClassAlias(target, alias);
        Class<?> loaded = ClassUtilities.forName(alias, ClassUtilities.getClassLoader());
        assertEquals(target, loaded);

        // Remove alias and verify it is gone
        ClassUtilities.removePermanentClassAlias(alias);
        assertNull(ClassUtilities.forName(alias, ClassUtilities.getClassLoader()));
    }

    @Test
    public void testComputeInheritanceDistance_SameClass() {
        int d = ClassUtilities.computeInheritanceDistance(String.class, String.class);
        assertEquals(0, d);
    }

    @Test
    public void testComputeInheritanceDistance_NullArguments() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    @Test
    public void testComputeInheritanceDistance_PrimitiveWrapper() {
        // int primitive to Integer wrapper
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // Integer wrapper to int primitive
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
        // mismatched primitive/wrapper
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Long.class));
        // primitive to primitive (different) should be -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
    }

    @Test
    public void testComputeInheritanceDistance_ClassHierarchy() {
        // ArrayList -> List (interface) distance = 1
        int d1 = ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class);
        assertEquals(1, d1);

        // ArrayList -> Collection distance = 2 (ArrayList -> List -> Collection)
        int d2 = ClassUtilities.computeInheritanceDistance(ArrayList.class, java.util.Collection.class);
        assertEquals(2, d2);

        // Unrelated classes -> -1
        int d3 = ClassUtilities.computeInheritanceDistance(String.class, Integer.class);
        assertEquals(-1, d3);
    }

    @Test
    public void testIsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(boolean.class));
        assertTrue(ClassUtilities.isPrimitive(Boolean.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(void.class)); // void is primitive but not in prims set; still true via isPrimitive()
    }

    @Test
    public void testForName_Basic() {
        ClassLoader cl = ClassUtilities.getClassLoader();
        // null or empty name returns null
        assertNull(ClassUtilities.forName(null, cl));
        assertNull(ClassUtilities.forName("", cl));

        // Valid class name
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", cl);
        assertEquals(String.class, stringClass);

        // Unknown class returns null
        assertNull(ClassUtilities.forName("non.existent.FooBar", cl));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testForName_SecurityExceptionWrapped() {
        // ClassLoader is on the blacklist inside internalClassForName
        ClassUtilities.forName("java.lang.ClassLoader", ClassUtilities.getClassLoader());
    }

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class)); // not final
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Runtime has a private constructor only
        assertTrue(ClassUtilities.areAllConstructorsPrivate(Runtime.class));

        // String has public constructors
        assertFalse(ClassUtilities.areAllConstructorsPrivate(String.class));
    }

    @Test
    public void testToPrimitiveWrapperClass() {
        // Primitive to wrapper
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Void.class, ClassUtilities.toPrimitiveWrapperClass(void.class));

        // Non‑primitive returns itself
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, Long.class));
    }

    @Test
    public void testGetClassLoader_NoArguments() {
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull(cl);
        // It should be an instance of ClassLoader (obviously)
        assertThat(cl, instanceOf(ClassLoader.class));
    }

    @Test
    public void testGetClassLoader_WithAnchor() {
        ClassLoader cl = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertNotNull(cl);
        assertThat(cl, instanceOf(ClassLoader.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge case and exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeInheritanceDistance_PrimitiveToNonPrimitiveMismatch() {
        // source primitive, destination non‑primitive and not considered primitive
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, String.class));
    }

    @Test
    public void testComputeInheritanceDistance_NonPrimitiveToPrimitiveMismatch() {
        // source non‑primitive, destination primitive
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, int.class));
    }

    @Test
    public void testForName_AliasResolutionAndCleanup() {
        String alias = "customDateAlias";
        try {
            ClassUtilities.addPermanentClassAlias(java.util.Date.class, alias);
            Class<?> loaded = ClassUtilities.forName(alias, ClassUtilities.getClassLoader());
            assertEquals(java.util.Date.class, loaded);
        } finally {
            // cleanup to avoid side‑effects on other tests
            ClassUtilities.removePermanentClassAlias(alias);
        }
        // after removal the alias should no longer resolve
        assertNull(ClassUtilities.forName(alias, ClassUtilities.getClassLoader()));
    }

    @Test
    public void testToPrimitiveWrapperClass_NullArgument() {
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testAddPermanentClassAlias_NullAliasAndClass() {
        // The underlying map permits null keys/values; we simply verify that no exception is thrown
        ClassUtilities.addPermanentClassAlias(null, null);
        // Retrieval with null alias should give null (as map returns null for missing key)
        assertNull(ClassUtilities.forName(null, ClassUtilities.getClassLoader()));
        // Clean up (no effect, but keeping symmetry)
        ClassUtilities.removePermanentClassAlias(null);
    }

    @Test
    public void testAreAllConstructorsPrivate_OnEnum() {
        // Enum types have private constructors automatically
        assertTrue(ClassUtilities.areAllConstructorsPrivate(Thread.State.class));
    }

    @Test
    public void testDoesOneWrapTheOther_WithNulls() {
        try {
            ClassUtilities.doesOneWrapTheOther(null, Integer.class);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
        try {
            ClassUtilities.doesOneWrapTheOther(int.class, null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
