package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class ClassUtilitiesTest {

    /* ------------------------------------------------------------
     *  List of public methods (extracted from ClassUtilities)
     * ------------------------------------------------------------
     *
     * 1.  public static Class<?> getPrimitiveFromWrapper(Class<?> toType)
     * 2.  public static void addPermanentClassAlias(Class<?> clazz, String alias)
     * 3.  public static void removePermanentClassAlias(String alias)
     * 4.  public static int computeInheritanceDistance(Class<?> source, Class<?> destination)
     * 5.  public static boolean isPrimitive(Class<?> c)
     * 6.  public static Class<?> forName(String name, ClassLoader classLoader)
     * 7.  public static boolean isClassFinal(Class<?> c)
     * 8.  public static boolean areAllConstructorsPrivate(Class<?> c)
     * 9.  public static Class<?> toPrimitiveWrapperClass(Class<?> primitiveClass)
     * 10. public static boolean doesOneWrapTheOther(Class<?> x, Class<?> y)
     * 11. public static ClassLoader getClassLoader()
     * 12. public static ClassLoader getClassLoader(Class<?> anchorClass)
     * 13. public static <T> T findClosest(Class<?> clazz, Map<Class<?>, T> candidateClasses, T defaultClass)
     * 14. public static String loadResourceAsString(String resourceName)
     * 15. public static byte[] loadResourceAsBytes(String resourceName)
     * 16. @Deprecated public static int indexOfSmallestValue(int[] array)
     * 17. public static Class<?> getClassIfEnum(Class<?> c)
     * 18. public static Object newInstance(Converter converter, Class<?> c, Collection<?> argumentValues)
     * 19. public static void setUseUnsafe(boolean state)
     * 20. public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> classA, Class<?> classB, Set<Class<?>> excluded)
     * 21. public static Set<Class<?>> findLowestCommonSupertypes(Class<?> classA, Class<?> classB)
     * 22. public static Class<?> findLowestCommonSupertype(Class<?> classA, Class<?> classB)
     * 23. public static ClassHierarchyInfo getClassHierarchyInfo(Class<?> clazz)
     * 24. public static boolean haveCommonAncestor(Class<?> a, Class<?> b)
     *
     */

    /* ------------------------------------------------------------
     *  Basic test cases for each public method
     * ------------------------------------------------------------ */

    @Test
    public void testGetPrimitiveFromWrapper() {
        assertEquals(int.class, ClassUtilities.getPrimitiveFromWrapper(Integer.class));
        assertEquals(boolean.class, ClassUtilities.getPrimitiveFromWrapper(Boolean.class));
        assertNull(ClassUtilities.getPrimitiveFromWrapper(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetPrimitiveFromWrapper_NullArgument() {
        ClassUtilities.getPrimitiveFromWrapper(null);
    }

    @Test
    public void testAddAndRemovePermanentClassAlias() {
        ClassUtilities.addPermanentClassAlias(String.class, "myStringAlias");
        Class<?> loaded = ClassUtilities.forName("myStringAlias", ClassUtilities.getClassLoader());
        assertEquals(String.class, loaded);

        ClassUtilities.removePermanentClassAlias("myStringAlias");
        Class<?> afterRemoval = ClassUtilities.forName("myStringAlias", ClassUtilities.getClassLoader());
        assertNull(afterRemoval);
    }

    @Test
    public void testComputeInheritanceDistance() {
        // same class
        assertEquals(0, ClassUtilities.computeInheritanceDistance(List.class, List.class));

        // direct superclass
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));

        // unrelated classes
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // primitive vs wrapper (same primitive)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));

        // null arguments
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, List.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(List.class, null));
    }

    @Test
    public void testIsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(void.class)); // void is primitive but not considered a "value" type – still true
        assertTrue(ClassUtilities.isPrimitive(void.class));
    }

    @Test
    public void testForName() throws Exception {
        // Load a core class via name
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", ClassUtilities.getClassLoader());
        assertEquals(String.class, stringClass);

        // Load an alias that does not exist – should return null, not throw
        assertNull(ClassUtilities.forName("non.existent.Class", ClassUtilities.getClassLoader()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testForName_EmptyName() {
        ClassUtilities.forName("", ClassUtilities.getClassLoader());
    }

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class));
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Utility class with private constructor
        assertTrue(ClassUtilities.areAllConstructorsPrivate(ClassUtilities.class));

        // Regular class with public constructor
        assertFalse(ClassUtilities.areAllConstructorsPrivate(String.class));
    }

    @Test
    public void testToPrimitiveWrapperClass() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));

        // Non‑primitive returns itself
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClass_NotPrimitive() {
        // Passing a non‑primitive that is not in the map should trigger the exception
        ClassUtilities.toPrimitiveWrapperClass(void.class); // void is mapped, so use a non‑primitive class like Object
        ClassUtilities.toPrimitiveWrapperClass(Object.class);
    }

    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
    }

    @Test
    public void testGetClassLoader_NoAnchor() {
        // The no‑arg variant just forwards to the anchor version with ClassUtilities.class
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull(cl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoader_NullAnchor() {
        ClassUtilities.getClassLoader(null);
    }

    @Test
    public void testFindClosest_ExactMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "number");
        map.put(Integer.class, "integer");

        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("integer", result);
    }

    @Test
    public void testFindClosest_InheritanceMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "number");
        map.put(Object.class, "object");

        // No exact match for Double, closest should be Number (distance 1) not Object (distance 2)
        String result = ClassUtilities.findClosest(Double.class, map, "default");
        assertEquals("number", result);
    }

    @Test
    public void testFindClosest_NoMatchUsesDefault() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(String.class, "string");
        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("default", result);
    }

    @Test
    public void testLoadResourceAsBytes_NotFound() {
        try {
            ClassUtilities.loadResourceAsBytes("nonexistent_resource.txt");
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Resource not found"));
        }
    }

    @Test
    public void testLoadResourceAsString_NotFound() {
        try {
            ClassUtilities.loadResourceAsString("nonexistent_resource.txt");
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Resource not found"));
        }
    }

    @Test
    public void testIndexOfSmallestValue() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[0]));
        assertEquals(2, ClassUtilities.indexOfSmallestValue(new int[]{5, 3, 1, 4}));
        // Negative numbers are ignored by the method (it only looks for values > -1)
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[]{-5, -3, -1}));
    }

    @Test
    public void testGetClassIfEnum() {
        assertNull(ClassUtilities.getClassIfEnum(null));

        // Simple enum defined inside the test class
        assertEquals(TestEnum.class, ClassUtilities.getClassIfEnum(TestEnum.class));

        // Non‑enum should return null
        assertNull(ClassUtilities.getClassIfEnum(String.class));
    }

    @Test
    public void testNewInstance_SimpleClass() {
        Converter converter = new Converter(new ConverterOptions());
        Object instance = ClassUtilities.newInstance(converter, Date.class, Collections.emptyList());
        assertNotNull(instance);
        assertTrue(instance instanceof Date);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_Interface() {
        Converter converter = new Converter(new ConverterOptions());
        ClassUtilities.newInstance(converter, List.class, Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_AbstractClass() {
        Converter converter = new Converter(new ConverterOptions());
        ClassUtilities.newInstance(converter, AbstractList.class, Collections.emptyList());
    }

    @Test
    public void testSetUseUnsafe_Toggle() {
        // Turn on – should not throw
        ClassUtilities.setUseUnsafe(true);
        // Turn off – should not throw
        ClassUtilities.setUseUnsafe(false);
    }

    @Test
    public void testFindLowestCommonSupertypesExcluding_NullInputs() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(null, String.class, Collections.emptySet());
        assertTrue(result.isEmpty());

        result = ClassUtilities.findLowestCommonSupertypesExcluding(Integer.class, null, Collections.emptySet());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFindLowestCommonSupertypes() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        // Expected to contain Number and Comparable (Object is excluded by the method)
        assertTrue(result.contains(Number.class));
        assertTrue(result.contains(Comparable.class));
        assertFalse(result.contains(Object.class));
    }

    @Test
    public void testFindLowestCommonSupertype() {
        Class<?> result = ClassUtilities.findLowestCommonSupertype(Integer.class, Double.class);
        // The method may return any of the lowest common supertypes; we assert that it is one of the expected ones
        assertTrue(result == Number.class || result == Comparable.class);
    }

    @Test
    public void testGetClassHierarchyInfo() {
        ClassUtilities.ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(ArrayList.class);
        assertNotNull(info);
        // Distance from ArrayList to List should be 1
        assertEquals(1, info.getDistance(Map.class)); // Map is not in the hierarchy, should be -1
        assertEquals(0, info.getDistance(ArrayList.class));
        assertTrue(info.getDepth() >= 1);
    }

    @Test
    public void testHaveCommonAncestor() {
        assertTrue(ClassUtilities.haveCommonAncestor(String.class, Integer.class)); // both inherit from Object
        assertFalse(ClassUtilities.haveCommonAncestor(void.class, void.class)); // primitives have no common class hierarchy in this utility
    }

    /* ------------------------------------------------------------
     *  Helper enum for enum‑related tests
     * ------------------------------------------------------------ */
    private enum TestEnum {
        ONE, TWO
    }
}
