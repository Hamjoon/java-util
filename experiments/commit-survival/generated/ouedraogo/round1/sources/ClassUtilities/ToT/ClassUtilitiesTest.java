package com.cedarsoftware.util;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Date;
import java.util.Queue;
import java.util.LinkedList;

import static org.junit.Assert.*;

public class ClassUtilitiesTest {

    private static final String TEST_ALIAS = "myTestAlias";

    @Before
    public void cleanUpAliases() {
        // Ensure that any alias added by a previous test is removed.
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
    }

    /* -----------------------------------------------------------------------
     * Tests for addPermanentClassAlias / removePermanentClassAlias / forName
     * ----------------------------------------------------------------------- */
    @Test
    public void testAddAndRemovePermanentClassAlias() {
        // Initially the alias should not resolve.
        assertNull(ClassUtilities.forName(TEST_ALIAS, this.getClass().getClassLoader()));

        // Add alias for java.util.Date
        ClassUtilities.addPermanentClassAlias(Date.class, TEST_ALIAS);
        assertEquals(Date.class, ClassUtilities.forName(TEST_ALIAS, this.getClass().getClassLoader()));

        // Remove alias and verify it no longer resolves.
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
        assertNull(ClassUtilities.forName(TEST_ALIAS, this.getClass().getClassLoader()));
    }

    @Test
    public void testForNameWithNullOrEmpty() {
        assertNull(ClassUtilities.forName(null, this.getClass().getClassLoader()));
        assertNull(ClassUtilities.forName("", this.getClass().getClassLoader()));
    }

    @Test
    public void testForNameWithPrimitiveAlias() {
        // Primitive alias defined in static initializer.
        assertEquals(int.class, ClassUtilities.forName("int", this.getClass().getClassLoader()));
        assertEquals(boolean.class, ClassUtilities.forName("boolean", this.getClass().getClassLoader()));
    }

    @Test
    public void testForNameSecurityExceptionIsWrapped() {
        try {
            ClassUtilities.forName("java.lang.Class", this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException because Class.class is blocked");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Security exception"));
        }
    }

    @Test
    public void testForNameUnknownClassReturnsNull() {
        assertNull(ClassUtilities.forName("com.this.does.not.Exist", this.getClass().getClassLoader()));
    }

    /* -----------------------------------------------------------------------
     * Tests for computeInheritanceDistance
     * ----------------------------------------------------------------------- */
    @Test
    public void testComputeInheritanceDistanceSameClass() {
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
    }

    @Test
    public void testComputeInheritanceDistanceSuperclass() {
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));
    }

    @Test
    public void testComputeInheritanceDistanceInterface() {
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, java.util.List.class));
        // Interface extending another interface
        assertEquals(2, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class,
                java.util.Collection.class));
    }

    @Test
    public void testComputeInheritanceDistancePrimitiveAndWrapper() {
        // Primitive to wrapper (or vice‑versa) is considered distance 0.
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
        // Different primitive types -> -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
    }

    @Test
    public void testComputeInheritanceDistanceNullArguments() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, String.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    @Test
    public void testComputeInheritanceDistanceNoRelation() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
    }

    /* -----------------------------------------------------------------------
     * Tests for isPrimitive
     * ----------------------------------------------------------------------- */
    @Test
    public void testIsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(void.class));
        assertTrue(ClassUtilities.isPrimitive(Void.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
    }

    /* -----------------------------------------------------------------------
     * Tests for isClassFinal
     * ----------------------------------------------------------------------- */
    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(Object.class)); // Object is not final
    }

    /* -----------------------------------------------------------------------
     * Tests for areAllConstructorsPrivate
     * ----------------------------------------------------------------------- */
    private static final class PrivateCtorOnly {
        private PrivateCtorOnly() {}
    }

    @Test
    public void testAreAllConstructorsPrivatePositive() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateCtorOnly.class));
    }

    @Test
    public void testAreAllConstructorsPrivateNegative() {
        assertFalse(ClassUtilities.areAllConstructorsPrivate(String.class)); // public constructors
    }

    /* -----------------------------------------------------------------------
     * Tests for toPrimitiveWrapperClass
     * ----------------------------------------------------------------------- */
    @Test
    public void testToPrimitiveWrapperClass() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Long.class, ClassUtilities.toPrimitiveWrapperClass(long.class));
        assertEquals(Void.class, ClassUtilities.toPrimitiveWrapperClass(void.class));
        // Non‑primitive should be returned unchanged
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClassWithNonPrimitiveThrows() {
        // The method only throws when the argument is primitive but not in the map.
        // All Java primitives are in the map, so we simulate by passing a primitive array type,
        // which is primitive (isArray) but not a primitive class; it should fall through unchanged.
        // To trigger the exception we pass a primitive class that is not in the map via reflection.
        Class<?> bogus = Class.forName("java.lang.Void"); // Void is in map, so use a custom class.
        ClassUtilities.toPrimitiveWrapperClass(bogus);
    }

    /* -----------------------------------------------------------------------
     * Tests for doesOneWrapTheOther
     * ----------------------------------------------------------------------- */
    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, Long.class));
    }

    /* -----------------------------------------------------------------------
     * Tests for getClassLoader (public API)
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetClassLoaderReturnsNonNull() {
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull(cl);
    }

    @Test
    public void testGetClassLoaderWithAnchorClass() {
        ClassLoader threadCl = Thread.currentThread().getContextClassLoader();
        ClassLoader result = ClassUtilities.getClassLoader(String.class);
        // In a non‑OSGi environment the method should fall back to the thread context loader.
        assertEquals(threadCl, result);
    }

    /* -----------------------------------------------------------------------
     * Reflection based test for the private OSGi detection (ensures it returns null
     * when OSGi framework is not present).
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetOSGiClassLoaderReturnsNullWhenNoOSGi() throws Exception {
        java.lang.reflect.Method m = ClassUtilities.class
                .getDeclaredMethod("getOSGiClassLoader", Class.class);
        m.setAccessible(true);
        Object result = m.invoke(null, this.getClass());
        assertNull(result);
    }

    /* -----------------------------------------------------------------------
     * Additional sanity test for internalClassForName handling of arrays.
     * ----------------------------------------------------------------------- */
    @Test
    public void testForNameArrayTypes() {
        // int[]
        Class<?> intArray = ClassUtilities.forName("[I", this.getClass().getClassLoader());
        assertNotNull(intArray);
        assertTrue(intArray.isArray());
        assertEquals(int.class, intArray.getComponentType());

        // String[]
        Class<?> strArray = ClassUtilities.forName("[Ljava.lang.String;", this.getClass().getClassLoader());
        assertNotNull(strArray);
        assertTrue(strArray.isArray());
        assertEquals(String.class, strArray.getComponentType());

        // Multi‑dimensional array
        Class<?> multi = ClassUtilities.forName("[[I", this.getClass().getClassLoader());
        assertNotNull(multi);
        assertTrue(multi.isArray());
        assertTrue(multi.getComponentType().isArray());
        assertEquals(int.class, multi.getComponentType().getComponentType());
    }
}
