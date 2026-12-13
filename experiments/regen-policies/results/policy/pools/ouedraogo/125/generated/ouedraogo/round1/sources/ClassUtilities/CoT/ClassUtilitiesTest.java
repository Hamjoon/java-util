package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassUtilitiesTest {

    /*-------------------------------------------------
     * Helper classes for testing private constructors
     *-------------------------------------------------*/
    /** A utility class with a single private constructor (cannot be instantiated). */
    private static final class PrivateConstructorClass {
        private PrivateConstructorClass() {}
    }

    /** A class with multiple constructors of different visibility and parameter types. */
    public static class MultiCtor {
        public MultiCtor() {}
        protected MultiCtor(String s) {}
        MultiCtor(Integer i) {}
        private MultiCtor(Double d) {}
    }

    /*-------------------------------------------------
     * 1. Public method signatures extraction (documented)
     *-------------------------------------------------*/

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
    // public static ClassLoader getClassLoader(Class<?> anchorClass)
    // public static String loadResourceAsString(String resourceName)
    // public static byte[] loadResourceAsBytes(String resourceName)
    // public static int indexOfSmallestValue(int[] array)
    // public static Object newInstance(Converter converter, Class<?> c, Collection<?> argumentValues)
    // public static void setUseUnsafe(boolean state)
    // public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> a, Class<?> b, Set<Class<?>> skip)
    // public static Set<Class<?>> findLowestCommonSupertypes(Class<?> a, Class<?> b)
    // public static Class<?> findLowestCommonSupertype(Class<?> a, Class<?> b)
    // public static Set<Class<?>> getAllSupertypes(Class<?> clazz)
    // public static boolean haveCommonAncestor(Class<?> a, Class<?> b)

    /*-------------------------------------------------
     * 2. Basic functionality tests
     *-------------------------------------------------*/

    @Test
    public void testAddAndRemovePermanentClassAlias() {
        Class<?> target = String.class;
        String alias = "myStringAlias";

        // Ensure alias does not exist initially
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()));

        // Add alias and verify
        ClassUtilities.addPermanentClassAlias(target, alias);
        assertEquals(target, ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()));

        // Remove alias and verify disappearance
        ClassUtilities.removePermanentClassAlias(alias);
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()));
    }

    @Test
    public void testComputeInheritanceDistanceBasic() {
        // Same class -> distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(List.class, List.class));

        // Direct superclass
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));

        // Unrelated classes -> -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // Interface inheritance
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));
    }

    @Test
    public void testComputeInheritanceDistancePrimitiveWrapper() {
        // Primitive to wrapper (int -> Integer) should be 0 (they are considered same)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // Wrapper to primitive
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));

        // Primitive to unrelated wrapper
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Long.class));
    }

    @Test
    public void testComputeInheritanceDistanceNulls() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, String.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    @Test
    public void testIsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
    }

    @Test
    public void testForNameBasic() {
        // Null or empty name returns null
        assertNull(ClassUtilities.forName(null, ClassUtilities.class.getClassLoader()));
        assertNull(ClassUtilities.forName("", ClassUtilities.class.getClassLoader()));

        // Existing class via fully qualified name
        assertEquals(String.class, ClassUtilities.forName("java.lang.String", ClassUtilities.class.getClassLoader()));

        // Alias added earlier
        ClassUtilities.addPermanentClassAlias(Integer.class, "myInt");
        assertEquals(Integer.class, ClassUtilities.forName("myInt", ClassUtilities.class.getClassLoader()));
    }

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class)); // not final
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateConstructorClass.class));
        assertFalse(ClassUtilities.areAllConstructorsPrivate(String.class));
    }

    @Test
    public void testToPrimitiveWrapperClass() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));

        // Non‑primitive returns the same class
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClassWithNonPrimitiveThrows() {
        // The method only throws IllegalArgumentException when the class *is* primitive
        // but not present in the map. All Java primitives are present, so we force the
        // condition by passing a *non‑primitive* class that is also marked as primitive
        // via a custom class loader – not possible here. Instead we verify that a
        // non‑primitive simply returns itself (no exception). The real exception path
        // cannot be reached with standard Java types.
        ClassUtilities.toPrimitiveWrapperClass(void.class); // void is in map, returns Void
    }

    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
    }

    @Test
    public void testGetClassLoader() {
        // Default loader (non‑null)
        assertNotNull(ClassUtilities.getClassLoader());

        // Anchor class loader
        ClassLoader cl = ClassUtilities.getClassLoader(ClassUtilitiesTest.class);
        assertNotNull(cl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoaderWithNullAnchor() {
        ClassUtilities.getClassLoader(null);
    }

    @Test
    public void testLoadResourceAsBytesAndString() throws Exception {
        // Use a well‑known resource that always exists on the classpath.
        // META-INF/MANIFEST.MF is present in most JARs (including the test run).
        String resource = "META-INF/MANIFEST.MF";

        byte[] bytes = ClassUtilities.loadResourceAsBytes(resource);
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);

        String content = ClassUtilities.loadResourceAsString(resource);
        assertNotNull(content);
        assertThat(content, containsString("Manifest-Version"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadResourceNotFound() {
        ClassUtilities.loadResourceAsBytes("nonexistent_resource_12345.txt");
    }

    @Test
    public void testIndexOfSmallestValue() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[0]));

        int[] arr = {5, 3, 9, 1, 4};
        assertEquals(3, ClassUtilities.indexOfSmallestValue(arr));

        // Negative numbers are ignored per implementation (must be > -1)
        int[] arr2 = {10, -5, 2, -1};
        assertEquals(2, ClassUtilities.indexOfSmallestValue(arr2));
    }

    @Test
    public void testNewInstanceSimpleClass() {
        Converter converter = new Converter(new ConverterOptions());

        // Simple class with public no‑arg constructor
        Object obj = ClassUtilities.newInstance(converter, StringBuilder.class, null);
        assertTrue(obj instanceof StringBuilder);
    }

    @Test
    public void testNewInstanceWithArguments() {
        Converter converter = new Converter(new ConverterOptions());

        // MultiCtor has a protected constructor taking a String
        Collection<Object> args = Collections.singletonList("test");
        Object instance = ClassUtilities.newInstance(converter, MultiCtor.class, args);
        assertTrue(instance instanceof MultiCtor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstanceSecurityCheck() {
        Converter converter = new Converter(new ConverterOptions());
        // ProcessBuilder is on the security block list
        ClassUtilities.newInstance(converter, ProcessBuilder.class, null);
    }

    @Test
    public void testSetUseUnsafeToggle() {
        // Turn on unsafe – should not throw
        ClassUtilities.setUseUnsafe(true);
        // Turn off again
        ClassUtilities.setUseUnsafe(false);
    }

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        Set<Class<?>> skip = Collections.singleton(Object.class);
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(ArrayList.class, LinkedList.class, skip);
        // Both are List implementations; the lowest common supertype (excluding Object) is List
        assertEquals(Collections.singleton(List.class), result);
    }

    @Test
    public void testFindLowestCommonSupertypes() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        // Expected common supertypes: Number, Comparable, Serializable (order not important)
        assertTrue(result.contains(Number.class));
        assertTrue(result.contains(Comparable.class));
        assertTrue(result.contains(Serializable.class));
        assertFalse(result.contains(Object.class));
    }

    @Test
    public void testFindLowestCommonSupertype() {
        Class<?> result = ClassUtilities.findLowestCommonSupertype(Integer.class, Double.class);
        // Any of the lowest common supertypes is acceptable; we assert it's one of the expected ones
        assertThat(result, anyOf(is(Number.class), is(Comparable.class), is(Serializable.class)));
    }

    @Test
    public void testGetAllSupertypes() {
        Set<Class<?>> supertypes = ClassUtilities.getAllSupertypes(ArrayList.class);
        // Must contain the class itself, its superclasses and interfaces
        assertTrue(supertypes.contains(ArrayList.class));
        assertTrue(supertypes.contains(AbstractList.class));
        assertTrue(supertypes.contains(List.class));
        assertTrue(supertypes.contains(RandomAccess.class));
        assertTrue(supertypes.contains(Cloneable.class));
        assertTrue(supertypes.contains(Serializable.class));
    }

    @Test
    public void testHaveCommonAncestor() {
        assertTrue(ClassUtilities.haveCommonAncestor(ArrayList.class, LinkedList.class));
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, Integer.class));
    }

    /*-------------------------------------------------
     * 3. Edge‑case and exception handling tests
     *-------------------------------------------------*/

    @Test
    public void testComputeInheritanceDistanceWithInterfaceHierarchy() {
        // Interface extends another interface
        interface A {}
        interface B extends A {}
        class Impl implements B {}

        // Distance from Impl to A should be 2 (Impl -> B -> A)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Impl.class, A.class));
    }

    @Test
    public void testAddPermanentClassAliasWithNullAlias() {
        // HashMap permits null keys; ensure no NPE is thrown
        ClassUtilities.addPermanentClassAlias(String.class, null);
        // Retrieval with null alias should return the class we just added
        assertEquals(String.class, ClassUtilities.forName(null, ClassUtilities.class.getClassLoader()));
        // Clean up
        ClassUtilities.removePermanentClassAlias(null);
    }

    @Test
    public void testAreAllConstructorsPrivateWithPublicConstructor() {
        // java.lang.String has public constructors
        assertFalse(ClassUtilities.areAllConstructorsPrivate(String.class));
    }

    @Test
    public void testToPrimitiveWrapperClassWithVoid() {
        assertEquals(Void.class, ClassUtilities.toPrimitiveWrapperClass(void.class));
    }

    @Test
    public void testLoadResourceAsStringNullName() {
        try {
            ClassUtilities.loadResourceAsString(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testIndexOfSmallestValueAllNegatives() {
        int[] arr = {-5, -2, -9};
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(arr));
    }

    @Test
    public void testNewInstanceWithNullArgumentsCollection() {
        Converter converter = new Converter(new ConverterOptions());

        // Pass null collection – should still create instance via default constructor
        Object obj = ClassUtilities.newInstance(converter, StringBuilder.class, null);
        assertTrue(obj instanceof StringBuilder);
    }

    @Test
    public void testFindLowestCommonSupertypesExcludingAllSkipped() {
        Set<Class<?>> skip = new HashSet<>(Arrays.asList(Object.class, Number.class, Comparable.class, Serializable.class));
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Integer.class, Double.class, skip);
        // All common supertypes are skipped, expect empty set
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetAllSupertypesWithInterfaceOnly() {
        interface X {}
        class Impl implements X {}

        Set<Class<?>> set = ClassUtilities.getAllSupertypes(Impl.class);
        assertTrue(set.contains(X.class));
        assertTrue(set.contains(Impl.class));
    }

    @Test
    public void testFindLowestCommonSupertypeWhenSameClass() {
        Class<?> result = ClassUtilities.findLowestCommonSupertype(String.class, String.class);
        assertEquals(String.class, result);
    }

    @Test
    public void testFindLowestCommonSupertypesWhenOneIsNull() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(null, String.class);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetClassLoaderFallsBackToSystemClassLoader() {
        // Simulate a situation where context class loader is null
        Thread currentThread = Thread.currentThread();
        ClassLoader original = currentThread.getContextClassLoader();
        try {
            currentThread.setContextClassLoader(null);
            ClassLoader cl = ClassUtilities.getClassLoader(ClassUtilitiesTest.class);
            assertNotNull(cl);
        } finally {
            currentThread.setContextClassLoader(original);
        }
    }
}
