package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.*;

import static org.junit.Assert.*;

public class ClassUtilitiesTest {

    /*--------------------------------------------------------------
     *  Tests for addPermanentClassAlias / removePermanentClassAlias
     *--------------------------------------------------------------*/
    @Test
    public void testAddAndRemovePermanentClassAlias() {
        // Use Date as a known class
        String alias = "myDateAlias";

        // Ensure alias does not exist initially
        assertNull(ClassUtilities.forName(alias, ClassUtilities.getClassLoader()));

        // Add alias and verify lookup works
        ClassUtilities.addPermanentClassAlias(Date.class, alias);
        Class<?> found = ClassUtilities.forName(alias, ClassUtilities.getClassLoader());
        assertEquals(Date.class, found);

        // Remove alias and verify it is gone
        ClassUtilities.removePermanentClassAlias(alias);
        assertNull(ClassUtilities.forName(alias, ClassUtilities.getClassLoader()));
    }

    /*--------------------------------------------------------------
     *  Tests for computeInheritanceDistance
     *--------------------------------------------------------------*/
    @Test
    public void testComputeInheritanceDistanceSameClass() {
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
    }

    @Test
    public void testComputeInheritanceDistanceSuperclass() {
        // Integer -> Number
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
    }

    @Test
    public void testComputeInheritanceDistanceInterface() {
        // ArrayList implements List directly
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        // List extends Collection
        assertEquals(1, ClassUtilities.computeInheritanceDistance(List.class, Collection.class));
    }

    @Test
    public void testComputeInheritanceDistanceNoRelation() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
    }

    @Test
    public void testComputeInheritanceDistancePrimitiveToWrapper() {
        // int primitive to Integer wrapper
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // Integer wrapper to int primitive
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
    }

    @Test
    public void testComputeInheritanceDistancePrimitiveToNonWrapper() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, String.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, int.class));
    }

    @Test
    public void testComputeInheritanceDistanceNullArguments() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, String.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    /*--------------------------------------------------------------
     *  Tests for isPrimitive
     *--------------------------------------------------------------*/
    @Test
    public void testIsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(void.class));
        assertTrue(ClassUtilities.isPrimitive(Void.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(Object.class));
    }

    /*--------------------------------------------------------------
     *  Tests for toPrimitiveWrapperClass
     *--------------------------------------------------------------*/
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
        // Passing a primitive array (which is not a primitive) should trigger the exception
        ClassUtilities.toPrimitiveWrapperClass(int[].class);
    }

    /*--------------------------------------------------------------
     *  Tests for doesOneWrapTheOther
     *--------------------------------------------------------------*/
    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, Integer.class));
    }

    /*--------------------------------------------------------------
     *  Tests for isClassFinal
     *--------------------------------------------------------------*/
    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class)); // not final
    }

    /*--------------------------------------------------------------
     *  Tests for areAllConstructorsPrivate
     *--------------------------------------------------------------*/
    private static class PrivateCtorOnly {
        private PrivateCtorOnly() {}
        private PrivateCtorOnly(int ignored) {}
    }

    private static class MixedCtor {
        public MixedCtor() {}
        private MixedCtor(int ignored) {}
    }

    @Test
    public void testAreAllConstructorsPrivateTrue() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateCtorOnly.class));
    }

    @Test
    public void testAreAllConstructorsPrivateFalse() {
        assertFalse(ClassUtilities.areAllConstructorsPrivate(MixedCtor.class));
    }

    /*--------------------------------------------------------------
     *  Tests for getClassLoader overloads
     *--------------------------------------------------------------*/
    @Test
    public void testGetClassLoader() {
        ClassLoader cl1 = ClassUtilities.getClassLoader();
        assertNotNull(cl1);

        ClassLoader cl2 = ClassUtilities.getClassLoader(ClassUtilitiesTest.class);
        assertNotNull(cl2);
        // In a non‑OSGi environment both calls should return the same loader (the thread context loader)
        assertEquals(cl1, cl2);
    }

    /*--------------------------------------------------------------
     *  Tests for forName – normal classes, arrays, security, empty
     *--------------------------------------------------------------*/
    @Test
    public void testForNameStandardClass() {
        Class<?> c = ClassUtilities.forName("java.lang.String", ClassUtilities.getClassLoader());
        assertEquals(String.class, c);
    }

    @Test
    public void testForNameArrayClass() {
        // Two‑dimensional int array
        Class<?> c = ClassUtilities.forName("[[I", ClassUtilities.getClassLoader());
        assertEquals(int[][].class, c);
        // One‑dimensional String array
        Class<?> s = ClassUtilities.forName("[Ljava.lang.String;", ClassUtilities.getClassLoader());
        assertEquals(String[].class, s);
    }

    @Test
    public void testForNameEmptyOrNull() {
        assertNull(ClassUtilities.forName(null, ClassUtilities.getClassLoader()));
        assertNull(ClassUtilities.forName("", ClassUtilities.getClassLoader()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testForNameSecurityException() {
        // ClassLoader is on the blacklist that triggers a SecurityException inside internalClassForName
        ClassUtilities.forName("java.lang.ClassLoader", ClassUtilities.getClassLoader());
    }

    @Test
    public void testForNameNonExistentReturnsNull() {
        assertNull(ClassUtilities.forName("com.cedarsoftware.util.DoesNotExist", ClassUtilities.getClassLoader()));
    }

    /*--------------------------------------------------------------
     *  Tests for computeInheritanceDistance with interfaces & deep hierarchy
     *--------------------------------------------------------------*/
    @Test
    public void testComputeInheritanceDistanceDeepHierarchy() {
        // LinkedList -> AbstractSequentialList -> AbstractList -> AbstractCollection -> Object
        // That's 4 steps to Object
        assertEquals(4, ClassUtilities.computeInheritanceDistance(LinkedList.class, Object.class));
    }

    @Test
    public void testComputeInheritanceDistanceInterfaceToSuperclass() {
        // List (interface) to AbstractList (class) – not a direct inheritance, should be -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(List.class, AbstractList.class));
    }

    /*--------------------------------------------------------------
     *  Additional sanity checks for internal caches (no direct access)
     *--------------------------------------------------------------*/
    @Test
    public void testAddAliasDoesNotAffectOtherLookups() {
        // Add a temporary alias
        String alias = "tempAlias";
        ClassUtilities.addPermanentClassAlias(Integer.class, alias);
        // Normal lookup should still work
        assertEquals(Integer.class, ClassUtilities.forName("java.lang.Integer", ClassUtilities.getClassLoader()));
        // Alias lookup
        assertEquals(Integer.class, ClassUtilities.forName(alias, ClassUtilities.getClassLoader()));
        // Cleanup
        ClassUtilities.removePermanentClassAlias(alias);
    }

    /*--------------------------------------------------------------
     *  Test that primitive wrapper map works both ways
     *--------------------------------------------------------------*/
    @Test
    public void testWrapperMapBidirectional() {
        // Primitive to wrapper
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        // Wrapper to primitive via doesOneWrapTheOther
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
    }
}
