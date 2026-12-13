package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ClassUtilities.ClassHierarchyInfo;
import com.cedarsoftware.util.ClassUtilities.SecurityChecker;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

import static org.junit.Assert.*;

public class ClassUtilitiesTest {

    /*--------------------------------------------------------------------
     *  Primitive / Wrapper utilities
     *--------------------------------------------------------------------*/
    @Test
    public void testPrimitiveAndWrapperUtilities() {
        // getPrimitiveFromWrapper
        assertEquals(int.class, ClassUtilities.getPrimitiveFromWrapper(Integer.class));
        assertEquals(boolean.class, ClassUtilities.getPrimitiveFromWrapper(Boolean.class));
        assertEquals(void.class, ClassUtilities.getPrimitiveFromWrapper(Void.class));

        // isPrimitive (primitive and wrapper)
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(void.class));
        assertTrue(ClassUtilities.isPrimitive(Void.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));

        // doesOneWrapTheOther
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, Long.class));

        // toPrimitiveWrapperClass
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        assertEquals(Void.class, ClassUtilities.toPrimitiveWrapperClass(void.class));
        // non‑primitive is returned unchanged
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
        // illegal primitive (none) – we test the exception path
        try {
            ClassUtilities.toPrimitiveWrapperClass(void.class); // valid, should not throw
        } catch (IllegalArgumentException e) {
            fail("Void.class is a recognized primitive and should not cause an exception");
        }
    }

    /*--------------------------------------------------------------------
     *  Class final / private‑constructor detection
     *--------------------------------------------------------------------*/
    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class)); // not final
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateCtor.class));
        assertFalse(ClassUtilities.areAllConstructorsPrivate(String.class));
    }

    // helper class with only private constructors
    private static final class PrivateCtor {
        private PrivateCtor() {}
        private PrivateCtor(int ignored) {}
    }

    /*--------------------------------------------------------------------
     *  Inheritance distance
     *--------------------------------------------------------------------*/
    @Test
    public void testComputeInheritanceDistance() {
        // direct interface implementation
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        // subclass chain
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));
        // unrelated types
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
        // same class
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
        // primitive handling
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
    }

    /*--------------------------------------------------------------------
     *  findClosest – closest matching class in a map
     *--------------------------------------------------------------------*/
    @Test
    public void testFindClosestExactMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "number");
        map.put(Integer.class, "integer");
        map.put(Double.class, "double");

        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("integer", result); // exact match wins
    }

    @Test
    public void testFindClosestInheritanceMatchPrefersClassOverInterface() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(List.class, "listInterface");
        map.put(AbstractList.class, "abstractListClass");

        // ArrayList implements List and extends AbstractList
        String result = ClassUtilities.findClosest(ArrayList.class, map, "default");
        assertEquals("abstractListClass", result); // class is preferred over interface when distances equal
    }

    @Test
    public void testFindClosestFallbackToDefault() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Set.class, "set");
        String result = ClassUtilities.findClosest(String.class, map, "fallback");
        assertEquals("fallback", result);
    }

    /*--------------------------------------------------------------------
     *  Resource loading
     *--------------------------------------------------------------------*/
    @Test
    public void testLoadResourceAsStringAndBytes() {
        // The test resource file must exist in the same package (src/test/resources)
        String expected = "Hello Resource\n";
        String content = ClassUtilities.loadResourceAsString("testResource.txt");
        assertEquals(expected, content);

        byte[] bytes = ClassUtilities.loadResourceAsBytes("testResource.txt");
        assertArrayEquals(expected.getBytes(java.nio.charset.StandardCharsets.UTF_8), bytes);
    }

    /*--------------------------------------------------------------------
     *  indexOfSmallestValue (deprecated)
     *--------------------------------------------------------------------*/
    @Test
    public void testIndexOfSmallestValue() {
        assertEquals(1, ClassUtilities.indexOfSmallestValue(new int[]{5, 2, 9}));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[]{}));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
        // negative numbers are ignored by the implementation (> -1 check)
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[]{-3, -2, -1}));
    }

    /*--------------------------------------------------------------------
     *  Enum detection utilities
     *--------------------------------------------------------------------*/
    @Test
    public void testGetClassIfEnum() {
        assertEquals(TestEnum.class, ClassUtilities.getClassIfEnum(TestEnum.class));
        assertNull(ClassUtilities.getClassIfEnum(String.class));
    }

    private enum TestEnum { A, B }

    /*--------------------------------------------------------------------
     *  Lowest common supertypes utilities
     *--------------------------------------------------------------------*/
    @Test
    public void testFindLowestCommonSupertypes() {
        Set<Class<?>> common = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        // Object is excluded, we expect Number and Comparable (both are lowest)
        assertTrue(common.contains(Number.class));
        assertTrue(common.contains(Comparable.class));
        // No extra types
        assertEquals(2, common.size());

        // Same class – not excluded
        Set<Class<?>> same = ClassUtilities.findLowestCommonSupertypes(String.class, String.class);
        assertEquals(Collections.singleton(String.class), same);
    }

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        Set<Class<?>> excluded = new HashSet<>(Arrays.asList(Number.class));
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Integer.class, Double.class, excluded);
        // Number excluded, only Comparable should remain
        assertEquals(Collections.singleton(Comparable.class), result);
    }

    @Test
    public void testHaveCommonAncestor() {
        assertTrue(ClassUtilities.haveCommonAncestor(Integer.class, Double.class)); // Number
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, Integer.class)); // only Object, which is excluded
    }

    /*--------------------------------------------------------------------
     *  newInstance – simple class creation
     *--------------------------------------------------------------------*/
    @Test
    public void testNewInstanceSimpleClass() throws Exception {
        Converter converter = new Converter(null);
        Object obj = ClassUtilities.newInstance(converter, SimpleClass.class, Collections.emptyList());
        assertNotNull(obj);
        assertTrue(obj instanceof SimpleClass);
        Field f = SimpleClass.class.getDeclaredField("value");
        f.setAccessible(true);
        assertEquals(10, f.getInt(obj));
    }

    // Simple class with a no‑arg constructor that sets a field
    public static class SimpleClass {
        private int value;
        public SimpleClass() {
            this.value = 10;
        }
    }

    /*--------------------------------------------------------------------
     *  ClassLoader utilities
     *--------------------------------------------------------------------*/
    @Test
    public void testGetClassLoader() {
        ClassLoader cl = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertNotNull(cl);
    }

    /*--------------------------------------------------------------------
     *  SecurityChecker basic behavior (positive path)
     *--------------------------------------------------------------------*/
    @Test
    public void testSecurityCheckerAllowsSafeClass() {
        // String is not blocked
        SecurityChecker.verifyClass(String.class);
        // no exception means pass
    }

    // The blocked classes are internal; we only verify that calling verifyClass on a safe class works.
}
