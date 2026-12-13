package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ClassUtilities.ClassHierarchyInfo;
import com.cedarsoftware.util.ClassUtilities.SecurityChecker;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Primitive / Wrapper handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsPrimitive_WithPrimitivesAndWrappers() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(void.class));
        assertTrue(ClassUtilities.isPrimitive(Void.class));

        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(Object.class));
    }

    @Test
    public void testToPrimitiveWrapperClass_Conversion() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        assertEquals(Void.class, ClassUtilities.toPrimitiveWrapperClass(void.class));

        // non‑primitive should be returned unchanged
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClass_WithNonPrimitiveThrows() {
        // Passing a non‑primitive that is not in the map should cause IllegalArgumentException
        ClassUtilities.toPrimitiveWrapperClass(Object.class);
    }

    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
    }

    @Test
    public void testGetPrimitiveFromWrapper() {
        assertEquals(int.class, ClassUtilities.getPrimitiveFromWrapper(Integer.class));
        assertEquals(boolean.class, ClassUtilities.getPrimitiveFromWrapper(Boolean.class));
        assertNull(ClassUtilities.getPrimitiveFromWrapper(String.class));
    }

    /* ----------------------------------------------------------------------
     *  Inheritance distance
     * ---------------------------------------------------------------------- */

    @Test
    public void testComputeInheritanceDistance_SameClass() {
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
    }

    @Test
    public void testComputeInheritanceDistance_PrimitiveAndWrapper() {
        // primitive ↔ wrapper should be distance 0 (treated as same primitive)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
    }

    @Test
    public void testComputeInheritanceDistance_ClassHierarchy() {
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));
    }

    @Test
    public void testComputeInheritanceDistance_NoRelation() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
    }

    /* ----------------------------------------------------------------------
     *  Class final / private‑constructor checks
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class));
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateCtor.class));
        assertFalse(ClassUtilities.areAllConstructorsPrivate(PublicCtor.class));
    }

    // Helper classes for the above test
    private static final class PrivateCtor {
        private PrivateCtor() {}
    }

    private static final class PublicCtor {
        public PublicCtor() {}
        private PublicCtor(int ignored) {}
    }

    /* ----------------------------------------------------------------------
     *  findClosest
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindClosest_ExactMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Integer.class, "Integer");
        String result = ClassUtilities.findClosest(Integer.class, map, "Default");
        assertEquals("Integer", result);
    }

    @Test
    public void testFindClosest_InheritanceMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(List.class, "List");
        String result = ClassUtilities.findClosest(Double.class, map, "Default");
        assertEquals("Number", result);
    }

    @Test
    public void testFindClosest_TieBreakingPreferClassOverInterface() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Iterable.class, "Iterable");
        map.put(Collection.class, "Collection");
        // For ArrayList, both are interfaces with the same distance (1). Collection is a sub‑interface of Iterable,
        // so it should be preferred.
        String result = ClassUtilities.findClosest(ArrayList.class, map, "Default");
        assertEquals("Collection", result);
    }

    @Test
    public void testFindClosest_NoMatchReturnsDefault() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Set.class, "Set");
        String result = ClassUtilities.findClosest(String.class, map, "Default");
        assertEquals("Default", result);
    }

    /* ----------------------------------------------------------------------
     *  indexOfSmallestValue (deprecated)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIndexOfSmallestValue_NormalArray() {
        int[] data = {5, 2, 9, 2, 7};
        int idx = ClassUtilities.indexOfSmallestValue(data);
        // The first smallest (value 2) is at index 1
        assertEquals(1, idx);
    }

    @Test
    public void testIndexOfSmallestValue_NullOrEmpty() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[0]));
    }

    @Test
    public void testIndexOfSmallestValue_AllNegative() {
        int[] data = {-5, -3, -9, -1};
        // All values are negative; algorithm ignores negatives, so returns -1
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(data));
    }

    /* ----------------------------------------------------------------------
     *  Enum detection
     * ---------------------------------------------------------------------- */

    private enum SampleEnum { A, B }

    @Test
    public void testGetClassIfEnum_WithEnum() {
        Class<?> enumClass = ClassUtilities.getClassIfEnum(SampleEnum.class);
        assertEquals(SampleEnum.class, enumClass);
    }

    @Test
    public void testGetClassIfEnum_WithNonEnum() {
        assertNull(ClassUtilities.getClassIfEnum(String.class));
    }

    /* ----------------------------------------------------------------------
     *  Lowest common supertypes
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindLowestCommonSupertypes_Basic() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        // Expected to contain Number and Comparable (Object is filtered out)
        assertThat(result, containsInAnyOrder(Number.class, Comparable.class));
    }

    @Test
    public void testFindLowestCommonSupertypes_IdenticalClasses() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(String.class, String.class);
        // String itself is not excluded, so we expect a singleton set
        assertEquals(Collections.singleton(String.class), result);
    }

    @Test
    public void testFindLowestCommonSupertypes_NoCommonBeyondObject() {
        // Two unrelated classes that only share Object, Serializable, etc.
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Object.class, Thread.class);
        // Object is excluded, leaving an empty set
        assertTrue(result.isEmpty());
    }

    @Test
    public void testHaveCommonAncestor() {
        assertTrue(ClassUtilities.haveCommonAncestor(Integer.class, Double.class));
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, Integer.class));
    }

    /* ----------------------------------------------------------------------
     *  Resource loading
     * ---------------------------------------------------------------------- */

    @Test
    public void testLoadResourceAsBytes_Success() {
        // Load the compiled class file of ClassUtilities itself – it must be on the classpath.
        String resourceName = "com/cedarsoftware/util/ClassUtilities.class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(resourceName);
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadResourceAsBytes_NotFound() {
        ClassUtilities.loadResourceAsBytes("nonexistent/resource/doesnotexist.txt");
    }

    @Test
    public void testLoadResourceAsString_Consistency() {
        String resourceName = "com/cedarsoftware/util/ClassUtilities.class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(resourceName);
        String asString = ClassUtilities.loadResourceAsString(resourceName);
        // The string should be the UTF‑8 representation of the same byte array
        assertEquals(new String(bytes, java.nio.charset.StandardCharsets.UTF_8), asString);
    }

    /* ----------------------------------------------------------------------
     *  Class hierarchy info caching
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetClassHierarchyInfo_CacheWorks() {
        ClassHierarchyInfo info1 = ClassUtilities.getClassHierarchyInfo(ArrayList.class);
        ClassHierarchyInfo info2 = ClassUtilities.getClassHierarchyInfo(ArrayList.class);
        // The two references should be the same object because of caching
        assertSame(info1, info2);
        // Verify depth calculation (ArrayList → AbstractList → AbstractCollection → Object = 3)
        assertEquals(3, info1.getDepth());
    }

    /* ----------------------------------------------------------------------
     *  SecurityChecker behavior (basic sanity)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSecurityChecker_BlockingKnownClass() {
        assertTrue(SecurityChecker.isSecurityBlocked(ClassLoader.class));
        assertTrue(SecurityChecker.isSecurityBlockedName("java.lang.ProcessImpl"));
    }

    @Test
    public void testSecurityChecker_AllowsSafeClass() {
        assertFalse(SecurityChecker.isSecurityBlocked(String.class));
    }

    /* ----------------------------------------------------------------------
     *  Miscellaneous utilities
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetClassLoader_ReturnsNonNull() {
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull(cl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoader_NullAnchorThrows() {
        ClassUtilities.getClassLoader(null);
    }

    @Test
    public void testForName_WithExistingClass() {
        Class<?> clazz = ClassUtilities.forName("java.util.ArrayList", ClassUtilities.class.getClassLoader());
        assertEquals(ArrayList.class, clazz);
    }

    @Test
    public void testForName_WithInvalidNameReturnsNull() {
        assertNull(ClassUtilities.forName("com.nonexistent.FooBar", ClassUtilities.class.getClassLoader()));
    }

    @Test
    public void testAddAndRemovePermanentClassAlias() {
        ClassUtilities.addPermanentClassAlias(String.class, "myStringAlias");
        Class<?> aliasClass = ClassUtilities.forName("myStringAlias", ClassUtilities.class.getClassLoader());
        assertEquals(String.class, aliasClass);
        ClassUtilities.removePermanentClassAlias("myStringAlias");
        assertNull(ClassUtilities.forName("myStringAlias", ClassUtilities.class.getClassLoader()));
    }

    /* ----------------------------------------------------------------------
     *  Converter‑related helper (used indirectly by newInstance – not exercised here)
     * ---------------------------------------------------------------------- */

    @Test
    public void testConverterSimpleConversionSupported() {
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);
        // Simple conversion from Integer to String is supported via toString()
        assertTrue(converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        // Conversion from String to Integer is also supported
        assertTrue(converter.isSimpleTypeConversionSupported(Integer.class, String.class));
    }
}
