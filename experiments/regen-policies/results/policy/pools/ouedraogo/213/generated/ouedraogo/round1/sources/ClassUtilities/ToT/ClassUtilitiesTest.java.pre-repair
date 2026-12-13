package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities.ClassHierarchyInfo;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassUtilitiesTest {

    private static Converter converter;

    @BeforeClass
    public static void setUpAll() {
        // Converter has a public constructor that takes ConverterOptions
        converter = new Converter(new ConverterOptions());
    }

    @AfterClass
    public static void tearDownAll() {
        // Reset unsafe flag to avoid side‑effects for other tests
        ClassUtilities.setUseUnsafe(false);
    }

    /* --------------------------------------------------------------
     *  Primitive / Wrapper handling
     * -------------------------------------------------------------- */

    @Test
    public void testIsPrimitiveAndWrapperRecognition() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(void.class));
        assertTrue(ClassUtilities.isPrimitive(Void.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(Object.class));
    }

    @Test
    public void testGetPrimitiveFromWrapper() {
        assertEquals(int.class, ClassUtilities.getPrimitiveFromWrapper(Integer.class));
        assertEquals(void.class, ClassUtilities.getPrimitiveFromWrapper(Void.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetPrimitiveFromWrapper_NullArgument() {
        ClassUtilities.getPrimitiveFromWrapper(null);
    }

    @Test
    public void testToPrimitiveWrapperClass() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Void.class, ClassUtilities.toPrimitiveWrapperClass(void.class));
        // Non‑primitive should be returned unchanged
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClass_UnrecognizedPrimitive() {
        // Create a synthetic primitive class (won’t happen in normal code) – we use a wrapper of an array
        // to force the IllegalArgumentException path.
        ClassUtilities.toPrimitiveWrapperClass(int[].class);
    }

    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
    }

    /* --------------------------------------------------------------
     *  Inheritance distance
     * -------------------------------------------------------------- */

    @Test
    public void testComputeInheritanceDistance_Simple() {
        // ArrayList -> List is distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        // List -> Collection is distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(List.class, Collection.class));
        // ArrayList -> Collection is distance 2
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));
        // Same class distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
        // No relation returns -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
    }

    @Test
    public void testComputeInheritanceDistance_WithPrimitives() {
        // Same primitive
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));
        // Primitive vs wrapper – considered same primitive type
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // Different primitives – not compatible
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
    }

    @Test
    public void testComputeInheritanceDistance_NullArguments() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    /* --------------------------------------------------------------
     *  Class final / private constructors
     * -------------------------------------------------------------- */

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class));
    }

    @Test
    public void testAreAllConstructorsPrivate_OnUtilityClass() {
        // ClassUtilities has a private constructor
        assertTrue(ClassUtilities.areAllConstructorsPrivate(ClassUtilities.class));
    }

    @Test
    public void testAreAllConstructorsPrivate_OnRegularClass() {
        assertFalse(ClassUtilities.areAllConstructorsPrivate(String.class));
    }

    /* --------------------------------------------------------------
     *  Permanent class alias handling
     * -------------------------------------------------------------- */

    @Test
    public void testAddAndRemovePermanentClassAlias() {
        ClassUtilities.addPermanentClassAlias(String.class, "myStringAlias");
        assertEquals(String.class, ClassUtilities.forName("myStringAlias", ClassLoader.getSystemClassLoader()));
        ClassUtilities.removePermanentClassAlias("myStringAlias");
        assertNull(ClassUtilities.forName("myStringAlias", ClassLoader.getSystemClassLoader()));
    }

    @Test
    public void testForName_UnknownClassReturnsNull() {
        assertNull(ClassUtilities.forName("com.this.does.not.Exist", ClassLoader.getSystemClassLoader()));
    }

    @Test
    public void testForName_SecurityBlockedNameReturnsNull() {
        // "java.lang.ProcessImpl" is in the blocked name set
        assertNull(ClassUtilities.forName("java.lang.ProcessImpl", ClassLoader.getSystemClassLoader()));
    }

    /* --------------------------------------------------------------
     *  Resource loading
     * -------------------------------------------------------------- */

    @Test
    public void testLoadResourceAsBytes_ExistingClassFile() {
        // Load the bytecode of java.lang.String – it must exist on the classpath
        String resource = "java/lang/String.class";
        byte[] data = ClassUtilities.loadResourceAsBytes(resource);
        assertNotNull(data);
        assertTrue(data.length > 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadResourceAsBytes_NonExistingResource() {
        ClassUtilities.loadResourceAsBytes("non_existent_resource_12345.txt");
    }

    @Test
    public void testLoadResourceAsString_OnKnownTextResource() throws Exception {
        // Create a simple in‑memory resource using the test class's own .class file as a placeholder.
        // The content will be binary, but we only verify that the method returns a non‑empty String.
        String resource = "java/lang/String.class";
        String content = ClassUtilities.loadResourceAsString(resource);
        assertNotNull(content);
        assertFalse(content.isEmpty());
    }

    /* --------------------------------------------------------------
     *  findClosest
     * -------------------------------------------------------------- */

    @Test
    public void testFindClosest_ExactMatchPreferred() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Integer.class, "Integer");
        map.put(Object.class, "Object");
        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("Integer", result);
    }

    @Test
    public void testFindClosest_InheritanceDistanceUsed() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Serializable.class, "Serializable");
        // Integer extends Number, implements Serializable (distance 1 both). Preference: class over interface.
        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("Number", result);
    }

    @Test
    public void testFindClosest_NoMatchReturnsDefault() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(List.class, "List");
        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("default", result);
    }

    /* --------------------------------------------------------------
     *  Lowest common supertypes
     * -------------------------------------------------------------- */

    @Test
    public void testFindLowestCommonSupertypes_ExcludingObject() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        // Expected common supertypes (excluding Object, Serializable, Externalizable, Cloneable):
        // Number and Comparable are the most specific.
        assertThat(result, hasItems(Number.class, Comparable.class));
        assertThat(result, not(hasItem(Object.class)));
    }

    @Test
    public void testFindLowestCommonSupertypesExcluding_CustomExclusion() {
        Set<Class<?>> exclude = Collections.singleton(Number.class);
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Integer.class, Double.class, exclude);
        // Number is excluded, so only Comparable should remain
        assertEquals(Collections.singleton(Comparable.class), result);
    }

    @Test
    public void testFindLowestCommonSupertype_SingleResult() {
        Class<?> supertype = ClassUtilities.findLowestCommonSupertype(ArrayList.class, LinkedList.class);
        // Both extend AbstractList, which is the most specific common class
        assertEquals(AbstractList.class, supertype);
    }

    @Test
    public void testFindLowestCommonSupertype_NoSpecificSupertype() {
        // String and Integer only share Object (which is excluded by the convenience method)
        assertNull(ClassUtilities.findLowestCommonSupertype(String.class, Integer.class));
    }

    /* --------------------------------------------------------------
     *  Enum handling
     * -------------------------------------------------------------- */

    private enum SampleEnum { A, B }

    @Test
    public void testGetClassIfEnum_DetectsEnum() {
        assertEquals(SampleEnum.class, ClassUtilities.getClassIfEnum(SampleEnum.class));
    }

    @Test
    public void testGetClassIfEnum_NonEnumReturnsNull() {
        assertNull(ClassUtilities.getClassIfEnum(String.class));
        assertNull(ClassUtilities.getClassIfEnum(null));
    }

    /* --------------------------------------------------------------
     *  newInstance
     * -------------------------------------------------------------- */

    @Test
    public void testNewInstance_NoArgConstructor() {
        Object o = ClassUtilities.newInstance(converter, Date.class, Collections.emptyList());
        assertTrue(o instanceof Date);
    }

    @Test
    public void testNewInstance_WithMatchingArgument() {
        // ArrayList has a constructor that takes a Collection
        List<String> source = Arrays.asList("one", "two");
        Object o = ClassUtilities.newInstance(converter, ArrayList.class, source);
        assertTrue(o instanceof ArrayList);
        @SuppressWarnings("unchecked")
        ArrayList<String> list = (ArrayList<String>) o;
        assertEquals(source, list);
    }

    @Test
    public void testNewInstance_InnerNonStaticClass() {
        class Inner {
            final String value;
            Inner() { this.value = "inner"; }
        }
        Object o = ClassUtilities.newInstance(converter, Inner.class, Collections.emptyList());
        assertTrue(o instanceof Inner);
        assertEquals("inner", ((Inner) o).value);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_CannotInstantiateInterface() {
        ClassUtilities.newInstance(converter, List.class, Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_AbstractClass() {
        ClassUtilities.newInstance(converter, AbstractList.class, Collections.emptyList());
    }

    @Test(expected = SecurityException.class)
    public void testNewInstance_SecurityBlockedClass() {
        // ProcessBuilder is in the blocked list
        ClassUtilities.newInstance(converter, ProcessBuilder.class, Collections.emptyList());
    }

    /* --------------------------------------------------------------
     *  Class loader utilities
     * -------------------------------------------------------------- */

    @Test
    public void testGetClassLoader_NotNull() {
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull(cl);
    }

    @Test
    public void testGetClassLoader_WithAnchor() {
        ClassLoader cl = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertNotNull(cl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoader_NullAnchor() {
        ClassUtilities.getClassLoader(null);
    }

    /* --------------------------------------------------------------
     *  Deprecated indexOfSmallestValue
     * -------------------------------------------------------------- */

    @Test
    public void testIndexOfSmallestValue_NormalArray() {
        int[] arr = {5, 2, 9, 1, 3};
        assertEquals(3, ClassUtilities.indexOfSmallestValue(arr));
    }

    @Test
    public void testIndexOfSmallestValue_AllNegativeOrEmpty() {
        int[] arr = {-5, -2, -9};
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(arr));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[0]));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
    }

    /* --------------------------------------------------------------
     *  ClassHierarchyInfo caching sanity check
     * -------------------------------------------------------------- */

    @Test
    public void testClassHierarchyInfo_CorrectDepth() {
        ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(ArrayList.class);
        // ArrayList -> AbstractList -> AbstractCollection -> Object : depth = 3
        assertEquals(3, info.getDepth());
        // Distance to Object should be 3
        assertEquals(3, info.getDistanceMap().get(Object.class).intValue());
    }

    @Test
    public void testClassHierarchyInfo_DistanceMapContainsSelf() {
        ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(String.class);
        assertEquals(Integer.valueOf(0), info.getDistanceMap().get(String.class));
    }

    /* --------------------------------------------------------------
     *  Unsafe instantiation (optional)
     * -------------------------------------------------------------- */

    @Test
    public void testUnsafeInstantiationWhenEnabled() {
        // Enable unsafe mode – this should allow instantiation of a class without invoking any constructor.
        ClassUtilities.setUseUnsafe(true);
        // Use a class with a private constructor that throws if called.
        class PrivateNoCtor {
            private PrivateNoCtor() {
                throw new RuntimeException("Should not be called");
            }
        }
        Object o = ClassUtilities.newInstance(converter, PrivateNoCtor.class, Collections.emptyList());
        assertNotNull(o);
        assertTrue(o instanceof PrivateNoCtor);
    }

    @Test
    public void testUnsafeInstantiationWhenDisabledFallsBack() {
        ClassUtilities.setUseUnsafe(false);
        // For a normal class we still get a proper instance via normal constructors.
        Object o = ClassUtilities.newInstance(converter, StringBuilder.class, Collections.emptyList());
        assertTrue(o instanceof StringBuilder);
    }
}
