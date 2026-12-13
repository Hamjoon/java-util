package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class ClassUtilitiesTest {

    private Converter converter;

    @Before
    public void setUp() {
        // The Converter API requires a ConverterOptions instance; use a default one.
        this.converter = new Converter(new ConverterOptions());
        // Ensure unsafe is disabled for most tests; individual tests can enable it.
        ClassUtilities.setUseUnsafe(false);
    }

    @After
    public void tearDown() {
        // Reset unsafe flag after each test
        ClassUtilities.setUseUnsafe(false);
    }

    /* -------------------------------------------------
     *  Tests for primitive / wrapper handling methods
     * ------------------------------------------------- */

    @Test
    public void testIsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsPrimitive_Null() {
        ClassUtilities.isPrimitive(null);
    }

    @Test
    public void testGetPrimitiveFromWrapper() {
        assertEquals(int.class, ClassUtilities.getPrimitiveFromWrapper(Integer.class));
        assertEquals(void.class, ClassUtilities.getPrimitiveFromWrapper(Void.class));
        assertNull(ClassUtilities.getPrimitiveFromWrapper(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetPrimitiveFromWrapper_Null() {
        ClassUtilities.getPrimitiveFromWrapper(null);
    }

    @Test
    public void testToPrimitiveWrapperClass() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Long.class, ClassUtilities.toPrimitiveWrapperClass(long.class));
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClass_NotPrimitive() {
        ClassUtilities.toPrimitiveWrapperClass(void.class); // void is primitive but mapped, will succeed
    }

    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
    }

    @Test(expected = NullPointerException.class)
    public void testDoesOneWrapTheOther_Null() {
        ClassUtilities.doesOneWrapTheOther(null, int.class);
    }

    /* -------------------------------------------------
     *  Tests for inheritance distance utilities
     * ------------------------------------------------- */

    @Test
    public void testComputeInheritanceDistance_Simple() {
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
    }

    @Test
    public void testComputeInheritanceDistance_Primitive() {
        // Same primitive returns 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));
        // Primitive vs wrapper returns -1 (different types)
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // Wrapper vs primitive also -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
    }

    @Test
    public void testComputeInheritanceDistance_Null() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    /* -------------------------------------------------
     *  Tests for class name handling (aliases, forName)
     * ------------------------------------------------- */

    @Test
    public void testAddAndRemovePermanentClassAlias() {
        ClassUtilities.addPermanentClassAlias(String.class, "myStringAlias");
        assertEquals(String.class, ClassUtilities.forName("myStringAlias", ClassUtilities.getClassLoader()));
        ClassUtilities.removePermanentClassAlias("myStringAlias");
        assertNull(ClassUtilities.forName("myStringAlias", ClassUtilities.getClassLoader()));
    }

    @Test
    public void testForName_ValidAndInvalid() {
        Class<?> cls = ClassUtilities.forName("java.util.ArrayList", ClassUtilities.getClassLoader());
        assertEquals(ArrayList.class, cls);

        // Unknown class returns null, not an exception
        assertNull(ClassUtilities.forName("com.nonexistent.FooBar", ClassUtilities.getClassLoader()));
        // Empty name returns null
        assertNull(ClassUtilities.forName("", ClassUtilities.getClassLoader()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testForName_SecurityBlockedName() {
        // The security blocker list contains "java.lang.ProcessImpl"
        ClassUtilities.forName("java.lang.ProcessImpl", ClassUtilities.getClassLoader());
    }

    /* -------------------------------------------------
     *  Tests for class modifiers utilities
     * ------------------------------------------------- */

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsClassFinal_Null() {
        ClassUtilities.isClassFinal(null);
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Utility class with private constructor
        assertTrue(ClassUtilities.areAllConstructorsPrivate(ClassUtilities.class));
        // Regular class with public constructors
        assertFalse(ClassUtilities.areAllConstructorsPrivate(String.class));
    }

    @Test(expected = NullPointerException.class)
    public void testAreAllConstructorsPrivate_Null() {
        ClassUtilities.areAllConstructorsPrivate(null);
    }

    /* -------------------------------------------------
     *  Tests for class loader utilities
     * ------------------------------------------------- */

    @Test
    public void testGetClassLoader_NoAnchor() {
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull(cl);
    }

    @Test
    public void testGetClassLoader_WithAnchor() {
        ClassLoader cl = ClassUtilities.getClassLoader(ClassUtilitiesTest.class);
        assertNotNull(cl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoader_NullAnchor() {
        ClassUtilities.getClassLoader(null);
    }

    /* -------------------------------------------------
     *  Tests for findClosest
     * ------------------------------------------------- */

    @Test
    public void testFindClosest_ExactMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Integer.class, "Integer");
        map.put(Object.class, "Object");

        String result = ClassUtilities.findClosest(Integer.class, map, "Default");
        assertEquals("Integer", result);
    }

    @Test
    public void testFindClosest_InheritanceMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Object.class, "Object");

        // Long is a Number
        String result = ClassUtilities.findClosest(Long.class, map, "Default");
        assertEquals("Number", result);
    }

    @Test
    public void testFindClosest_DefaultWhenNoMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(String.class, "String");
        String result = ClassUtilities.findClosest(Integer.class, map, "Default");
        assertEquals("Default", result);
    }

    @Test(expected = NullPointerException.class)
    public void testFindClosest_NullClass() {
        ClassUtilities.findClosest(null, Collections.emptyMap(), null);
    }

    @Test(expected = NullPointerException.class)
    public void testFindClosest_NullMap() {
        ClassUtilities.findClosest(Object.class, null, null);
    }

    /* -------------------------------------------------
     *  Tests for resource loading
     * ------------------------------------------------- */

    @Test
    public void testLoadResourceAsBytes_ExistingResource() {
        // Load the class file of ClassUtilities itself – it must exist on the classpath.
        String resourceName = "com/cedarsoftware/util/ClassUtilities.class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(resourceName);
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadResourceAsBytes_NotFound() {
        ClassUtilities.loadResourceAsBytes("nonexistent_resource_12345.txt");
    }

    @Test(expected = NullPointerException.class)
    public void testLoadResourceAsBytes_NullName() {
        ClassUtilities.loadResourceAsBytes(null);
    }

    @Test
    public void testLoadResourceAsString() {
        String resourceName = "com/cedarsoftware/util/ClassUtilities.class";
        String content = ClassUtilities.loadResourceAsString(resourceName);
        assertNotNull(content);
        assertTrue(content.length() > 0);
    }

    /* -------------------------------------------------
     *  Tests for indexOfSmallestValue (deprecated)
     * ------------------------------------------------- */

    @Test
    public void testIndexOfSmallestValue_Basic() {
        int[] arr = {5, 2, 8, 1, 3};
        assertEquals(3, ClassUtilities.indexOfSmallestValue(arr));
    }

    @Test
    public void testIndexOfSmallestValue_WithNegatives() {
        int[] arr = {5, -1, 8, -2, 3};
        // The method ignores negative values, so smallest non‑negative is 0 (value 5)
        assertEquals(0, ClassUtilities.indexOfSmallestValue(arr));
    }

    @Test
    public void testIndexOfSmallestValue_EmptyOrNull() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[0]));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
    }

    /* -------------------------------------------------
     *  Tests for enum handling
     * ------------------------------------------------- */

    private enum SampleEnum { ONE, TWO }

    @Test
    public void testGetClassIfEnum() {
        assertEquals(SampleEnum.class, ClassUtilities.getClassIfEnum(SampleEnum.class));
        assertNull(ClassUtilities.getClassIfEnum(String.class));
        assertNull(ClassUtilities.getClassIfEnum(null));
    }

    /* -------------------------------------------------
     *  Tests for lowest common supertypes utilities
     * ------------------------------------------------- */

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        Set<Class<?>> excluded = new HashSet<>(Collections.singleton(Number.class));
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Integer.class, Double.class, excluded);
        // Expected to contain Comparable (since Number is excluded)
        assertTrue(result.contains(Comparable.class));
        assertFalse(result.contains(Number.class));
    }

    @Test
    public void testFindLowestCommonSupertypes() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        // Should contain Number and Comparable, but not Object, Serializable etc.
        assertTrue(result.contains(Number.class));
        assertTrue(result.contains(Comparable.class));
        assertFalse(result.contains(Object.class));
    }

    @Test
    public void testFindLowestCommonSupertype() {
        Class<?> supertype = ClassUtilities.findLowestCommonSupertype(Integer.class, Double.class);
        // Could be Number or Comparable – both are acceptable
        assertTrue(supertype == Number.class || supertype == Comparable.class);
    }

    @Test
    public void testHaveCommonAncestor() {
        assertTrue(ClassUtilities.haveCommonAncestor(Integer.class, Double.class)); // via Number/Comparable
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, Runnable.class)); // only Object in common → filtered out
    }

    /* -------------------------------------------------
     *  Tests for ClassHierarchyInfo retrieval
     * ------------------------------------------------- */

    @Test
    public void testGetClassHierarchyInfo() {
        ClassUtilities.ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(ArrayList.class);
        assertNotNull(info);
        // Distance from ArrayList to List should be 1
        assertEquals(1, info.getDistance(List.class));
        // Depth of ArrayList (number of super‑classes up to Object) should be 2 (ArrayList → AbstractList → Object)
        assertEquals(2, info.getDepth());
    }

    /* -------------------------------------------------
     *  Tests for newInstance
     * ------------------------------------------------- */

    @Test
    public void testNewInstance_DefaultConstructor() {
        Object obj = ClassUtilities.newInstance(converter, StringBuilder.class, Collections.emptyList());
        assertNotNull(obj);
        assertTrue(obj instanceof StringBuilder);
    }

    @Test
    public void testNewInstance_WithMatchingArgument() {
        // ArrayList has a constructor taking an int (initial capacity)
        Collection<Integer> args = Collections.singleton(10);
        Object obj = ClassUtilities.newInstance(converter, ArrayList.class, args);
        assertTrue(obj instanceof ArrayList);
        // The created list should be empty (capacity does not affect size)
        assertEquals(0, ((ArrayList<?>) obj).size());
    }

    @Test
    public void testNewInstance_PrivateConstructor_WithUnsafe() {
        // Enable unsafe allocation to instantiate a class with only private constructors
        ClassUtilities.setUseUnsafe(true);
        Object instance = ClassUtilities.newInstance(converter, ClassUtilities.class, Collections.emptyList());
        assertNotNull(instance);
        assertEquals(ClassUtilities.class, instance.getClass());
    }

    @Test(expected = SecurityException.class)
    public void testNewInstance_SecurityBlockedClass() {
        // Runtime is a security‑blocked class
        ClassUtilities.newInstance(converter, Runtime.class, Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_Interface() {
        ClassUtilities.newInstance(converter, List.class, Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_AbstractClass() {
        ClassUtilities.newInstance(converter, AbstractList.class, Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_NullClass() {
        ClassUtilities.newInstance(converter, null, Collections.emptyList());
    }

    /* -------------------------------------------------
     *  Tests for unsafe flag handling
     * ------------------------------------------------- */

    @Test
    public void testSetUseUnsafe_Toggle() {
        ClassUtilities.setUseUnsafe(true);
        // No exception means the flag was accepted.
        ClassUtilities.setUseUnsafe(false);
    }
}
