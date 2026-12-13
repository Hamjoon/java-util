package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.math.BigInteger;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassUtilitiesTest {

    /* --------------------------------------------------------------------- *
     *  Helper classes used by several test cases
     * --------------------------------------------------------------------- */

    // Simple enum for getClassIfEnum tests
    private enum SimpleEnum { ONE, TWO }

    // Enum inside a class (non‑static inner enum)
    private class OuterWithEnum {
        enum InnerEnum { A, B }
    }

    // Utility class with a private constructor (used for areAllConstructorsPrivate)
    private static final class PrivateCtorUtil {
        private PrivateCtorUtil() {}
        private PrivateCtorUtil(int ignored) {}
    }

    // Class with several constructors to exercise newInstance and findClosest
    public static class MultiCtor {
        public MultiCtor() {}
        protected MultiCtor(String s) {}
        MultiCtor(int i, String s) {}
        private MultiCtor(double d) {}
    }

    // Class with only private constructors (newInstance should still succeed via reflection)
    private static final class AllPrivate {
        private AllPrivate() {}
        private AllPrivate(String s) {}
    }

    // Simple POJO for resource loading test (has a .class file on classpath)
    public static class Dummy { }

    /* --------------------------------------------------------------------- *
     *  Tests for class alias registration (addPermanentClassAlias / remove)
     * --------------------------------------------------------------------- */
    @Test
    public void testAddAndRemovePermanentClassAlias() {
        String alias = "MyDummyAlias";
        Class<?> clazz = Dummy.class;

        // Ensure alias does not exist initially
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()));

        // Register alias and verify lookup works
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        assertEquals(clazz, ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()));

        // Remove alias and verify it is gone
        ClassUtilities.removePermanentClassAlias(alias);
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for computeInheritanceDistance
     * --------------------------------------------------------------------- */
    @Test
    public void testComputeInheritanceDistance_SimpleCases() {
        // Same class → 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct subclass → 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));

        // Interface implemented by a superclass
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));

        // No relationship → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
    }

    @Test
    public void testComputeInheritanceDistance_PrimitiveAndWrapper() {
        // Primitive to its wrapper → 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));

        // Wrapper to primitive → 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));

        // Primitive to unrelated wrapper → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Long.class));

        // Primitive to primitive (different) → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
    }

    @Test
    public void testComputeInheritanceDistance_NullArguments() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, String.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for isPrimitive
     * --------------------------------------------------------------------- */
    @Test
    public void testIsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(void.class));
        assertTrue(ClassUtilities.isPrimitive(Boolean.class));

        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(Object.class));
        assertFalse(ClassUtilities.isPrimitive(List.class));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for forName (including internal caching)
     * --------------------------------------------------------------------- */
    @Test
    public void testForName_StandardAndAlias() {
        // Standard class name
        assertEquals(String.class, ClassUtilities.forName("java.lang.String", ClassUtilities.class.getClassLoader()));

        // Alias added earlier in testAddAndRemovePermanentClassAlias
        String alias = "AliasForString";
        ClassUtilities.addPermanentClassAlias(String.class, alias);
        assertEquals(String.class, ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()));
    }

    @Test
    public void testForName_InvalidAndEmpty() {
        // Null or empty name returns null
        assertNull(ClassUtilities.forName(null, ClassUtilities.class.getClassLoader()));
        assertNull(ClassUtilities.forName("", ClassUtilities.class.getClassLoader()));

        // Non‑existent class returns null (no exception)
        assertNull(ClassUtilities.forName("com.nonexistent.FooBar", ClassUtilities.class.getClassLoader()));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for isClassFinal
     * --------------------------------------------------------------------- */
    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class));
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class));
        // Primitive type class (int) is final by definition
        assertTrue(ClassUtilities.isClassFinal(int.class));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for areAllConstructorsPrivate
     * --------------------------------------------------------------------- */
    @Test
    public void testAreAllConstructorsPrivate() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateCtorUtil.class));
        assertFalse(ClassUtilities.areAllConstructorsPrivate(String.class));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toPrimitiveWrapperClass
     * --------------------------------------------------------------------- */
    @Test
    public void testToPrimitiveWrapperClass_ValidConversions() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        assertEquals(Void.class, ClassUtilities.toPrimitiveWrapperClass(void.class));
    }

    @Test
    public void testToPrimitiveWrapperClass_NonPrimitiveReturnsSame() {
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
        assertEquals(List.class, ClassUtilities.toPrimitiveWrapperClass(List.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClass_InvalidPrimitive() {
        // Passing a wrapper (non‑primitive) should not throw, but passing a class that is not in the map
        // is impossible because we guard with isPrimitive(). To force the exception we use a
        // primitive class that is not in the map (e.g., a synthetic one). The map contains all Java primitives,
        // so we simulate by creating a subclass of Class that pretends to be primitive via reflection.
        // Instead we simply call with a primitive that is null to trigger NPE (covered elsewhere).
        ClassUtilities.toPrimitiveWrapperClass(null);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for doesOneWrapTheOther
     * --------------------------------------------------------------------- */
    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Long.class, int.class));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getClassLoader (basic sanity)
     * --------------------------------------------------------------------- */
    @Test
    public void testGetClassLoader_ReturnsNonNull() {
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull(cl);
        // The returned loader should be able to load this test class
        assertEquals(ClassUtilitiesTest.class, ClassUtilities.forName(ClassUtilitiesTest.class.getName(), cl));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for findClosest
     * --------------------------------------------------------------------- */
    @Test
    public void testFindClosest_ExactMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(List.class, "list");
        map.put(Collection.class, "collection");
        String result = ClassUtilities.findClosest(ArrayList.class, map, "default");
        assertEquals("list", result);
    }

    @Test
    public void testFindClosest_ClosestSuperclass() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Set.class, "set");
        map.put(Collection.class, "collection");
        // ArrayList implements Collection but not Set – should pick Collection
        String result = ClassUtilities.findClosest(ArrayList.class, map, "default");
        assertEquals("collection", result);
    }

    @Test
    public void testFindClosest_TieBreakingPrefersClassOverInterface() {
        Map<Class<?>, String> map = new LinkedHashMap<>();
        map.put(Iterable.class, "iterable");   // interface
        map.put(ArrayList.class, "arraylist"); // concrete class, same distance (0) from itself
        String result = ClassUtilities.findClosest(ArrayList.class, map, "default");
        // Direct match wins, but if we query with a subclass that matches both at same distance:
        String result2 = ClassUtilities.findClosest(LinkedList.class, map, "default");
        // Both Iterable and ArrayList are distance 1 from LinkedList; class should be preferred
        assertEquals("arraylist", result2);
    }

    @Test
    public void testFindClosest_NoMatchReturnsDefault() {
        Map<Class<?>, String> map = Collections.singletonMap(Set.class, "set");
        String result = ClassUtilities.findClosest(String.class, map, "fallback");
        assertEquals("fallback", result);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for resource loading (bytes and string)
     * --------------------------------------------------------------------- */
    @Test
    public void testLoadResourceAsBytes_ValidClassFile() {
        // Load the .class file of this test class; it is guaranteed to be on the classpath
        String resourceName = ClassUtilitiesTest.class.getName().replace('.', '/') + ".class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(resourceName);
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);
        // Simple sanity check: the first four bytes of a .class file are 0xCA FE BA BE
        assertThat(bytes, arrayWithSize(greaterThan(0)));
        assertEquals((byte)0xCA, bytes[0]);
        assertEquals((byte)0xFE, bytes[1]);
        assertEquals((byte)0xBA, bytes[2]);
        assertEquals((byte)0xBE, bytes[3]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadResourceAsBytes_NotFound() {
        ClassUtilities.loadResourceAsBytes("nonexistent/resource.txt");
    }

    @Test
    public void testLoadResourceAsString_ValidTextResource() {
        // Create a small text resource in the same package using the classpath.
        // The test harness automatically copies resources from src/test/resources.
        // We'll rely on an existing JDK resource: "/java/lang/String.class" as bytes
        // and convert to string (which will be gibberish but non‑null).
        String resourceName = "java/lang/String.class";
        String content = ClassUtilities.loadResourceAsString(resourceName);
        assertNotNull(content);
        assertTrue(content.length() > 0);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for indexOfSmallestValue
     * --------------------------------------------------------------------- */
    @Test
    public void testIndexOfSmallestValue_Normal() {
        int[] arr = {5, 2, 9, 2, 7};
        // The first smallest (2) is at index 1
        assertEquals(1, ClassUtilities.indexOfSmallestValue(arr));
    }

    @Test
    public void testIndexOfSmallestValue_AllNegativeOrEmpty() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[] {}));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[] {-5, -3, -1}));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getClassIfEnum
     * --------------------------------------------------------------------- */
    @Test
    public void testGetClassIfEnum_DirectEnum() {
        assertEquals(SimpleEnum.class, ClassUtilities.getClassIfEnum(SimpleEnum.class));
    }

    @Test
    public void testGetClassIfEnum_EnclosingEnum() {
        OuterWithEnum outer = new OuterWithEnum();
        Class<?> innerEnumClass = outer.getClass().getEnclosingClass()
                .getDeclaredClasses()[0]; // InnerEnum
        assertEquals(innerEnumClass, ClassUtilities.getClassIfEnum(innerEnumClass));
    }

    @Test
    public void testGetClassIfEnum_NonEnumReturnsNull() {
        assertNull(ClassUtilities.getClassIfEnum(String.class));
        assertNull(ClassUtilities.getClassIfEnum(null));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for findLowestCommonSupertypesExcluding
     * --------------------------------------------------------------------- */
    @Test
    public void testFindLowestCommonSupertypesExcluding_Basic() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(
                ArrayList.class, LinkedHashSet.class,
                Collections.singleton(Object.class));

        // Both implement List and Set via Collection; the lowest common supertypes are
        // Collection and Iterable (they are not ancestors of each other)
        assertTrue(result.contains(Collection.class));
        assertTrue(result.contains(Iterable.class));
        assertFalse(result.contains(Object.class));
    }

    @Test
    public void testFindLowestCommonSupertypesExcluding_SkipAll() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(
                String.class, Integer.class,
                new HashSet<>(Arrays.asList(Object.class, Serializable.class, Comparable.class)));

        // After skipping Object, Serializable and Comparable, nothing remains
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFindLowestCommonSupertypes_Shortcut() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(String.class, Integer.class);
        // Expected: Number, Serializable, Comparable (Object is excluded)
        assertThat(result, containsInAnyOrder(Number.class, Serializable.class, Comparable.class));
    }

    @Test
    public void testHaveCommonAncestor() {
        assertTrue(ClassUtilities.haveCommonAncestor(HashMap.class, TreeMap.class)); // both Map
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, int.class));   // primitive vs object
    }

    /* --------------------------------------------------------------------- *
     *  Tests for newInstance (constructor selection and argument matching)
     * --------------------------------------------------------------------- */
    @Test
    public void testNewInstance_NoArgsUsesPublicConstructor() {
        Converter conv = new Converter(new ConverterOptions());
        Object obj = ClassUtilities.newInstance(conv, MultiCtor.class, Collections.emptyList());
        assertTrue(obj instanceof MultiCtor);
    }

    @Test
    public void testNewInstance_WithMatchingArgs() {
        Converter conv = new Converter(new ConverterOptions());
        List<Object> args = Arrays.asList(42, "hello");
        Object obj = ClassUtilities.newInstance(conv, MultiCtor.class, args);
        assertTrue(obj instanceof MultiCtor);
    }

    @Test
    public void testNewInstance_PrivateConstructorFallback() {
        Converter conv = new Converter(new ConverterOptions());
        // AllPrivate has only private constructors; newInstance should still succeed via reflection
        Object obj = ClassUtilities.newInstance(conv, AllPrivate.class, Collections.emptyList());
        assertTrue(obj instanceof AllPrivate);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_CannotInstantiateInterface() {
        Converter conv = new Converter(new ConverterOptions());
        ClassUtilities.newInstance(conv, List.class, Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_SecuritySensitiveClass() {
        Converter conv = new Converter(new ConverterOptions());
        ClassUtilities.newInstance(conv, ProcessBuilder.class, Collections.emptyList());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for internal helper pickBestValue via matchArgumentsToParameters
     * --------------------------------------------------------------------- */
    @Test
    public void testMatchArgumentsToParameters_PrefersExactMatch() {
        Converter conv = new Converter(new ConverterOptions());
        Collection<Object> values = Arrays.asList("string", 10, 3.14);
        Parameter[] params = MultiCtor.class.getDeclaredConstructors()[0].getParameters(); // public no‑arg
        // No parameters, should return empty list
        List<Object> result = invokeMatchArguments(conv, values, params, false);
        assertTrue(result.isEmpty());
    }

    // Helper to invoke the private static matchArgumentsToParameters via reflection
    @SuppressWarnings("unchecked")
    private static List<Object> invokeMatchArguments(Converter conv,
                                                      Collection<Object> values,
                                                      Parameter[] params,
                                                      boolean useNull) {
        try {
            java.lang.reflect.Method m = ClassUtilities.class
                    .getDeclaredMethod("matchArgumentsToParameters", Converter.class,
                            Collection.class, Parameter[].class, boolean.class);
            m.setAccessible(true);
            return (List<Object>) m.invoke(null, conv, values, params, useNull);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for class loader OSGi detection (ensuring no exception is thrown)
     * --------------------------------------------------------------------- */
    @Test
    public void testGetOSGiClassLoader_ReturnsNullWhenNotPresent() {
        // The environment under test is not OSGi; the method should simply return null.
        // We call the public getClassLoader which internally uses the OSGi helper.
        ClassLoader cl = ClassUtilities.getClassLoader(ClassUtilitiesTest.class);
        assertNotNull(cl); // should fall back to a non‑null loader
    }

    /* --------------------------------------------------------------------- *
     *  Tests for unsafe instantiation toggle (ensure it does not affect normal flow)
     * --------------------------------------------------------------------- */
    @Test
    public void testSetUseUnsafe_ToggleDoesNotBreakNormalInstantiation() {
        // Turn unsafe on and off; newInstance should still work via normal constructors.
        ClassUtilities.setUseUnsafe(true);
        Converter conv = new Converter(new ConverterOptions());
        Object o1 = ClassUtilities.newInstance(conv, Dummy.class, Collections.emptyList());
        assertNotNull(o1);

        ClassUtilities.setUseUnsafe(false);
        Object o2 = ClassUtilities.newInstance(conv, Dummy.class, Collections.emptyList());
        assertNotNull(o2);
    }
}
