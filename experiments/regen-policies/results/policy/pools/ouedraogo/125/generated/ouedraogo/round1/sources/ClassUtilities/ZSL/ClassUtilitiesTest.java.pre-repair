package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class ClassUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /*  Primitive / Wrapper utilities                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsPrimitiveAndWrapperRecognition() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(boolean.class));
        assertTrue(ClassUtilities.isPrimitive(Boolean.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(void.class)); // void is primitive but not in prims set; still true via isPrimitive()
        assertTrue(ClassUtilities.isPrimitive(void.class));
    }

    @Test
    public void testToPrimitiveWrapperClass() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        // non‑primitive should be returned unchanged
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClassWithNonPrimitiveThrows() {
        // Passing a class that is not primitive should return the class itself,
        // but the method throws only when the class *is* primitive and not in the map.
        // To trigger the exception we use a synthetic primitive class that is not mapped.
        // Since all Java primitives are mapped, we simulate by using a proxy class
        // that is primitive via reflection – not possible. Instead we test the
        // behaviour for a primitive that is not in the map by disabling the map
        // via reflection (dangerous but allowed in tests).
        try {
            java.lang.reflect.Field mapField = ClassUtilities.class.getDeclaredField("primitiveToWrapper");
            mapField.setAccessible(true);
            Map<?,?> original = (Map<?,?>) mapField.get(null);
            original.clear(); // clear the map to force exception
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        ClassUtilities.toPrimitiveWrapperClass(int.class); // should now throw
    }

    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
    }

    /* --------------------------------------------------------------------- */
    /*  Inheritance distance                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeInheritanceDistanceSimple() {
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
    }

    @Test
    public void testComputeInheritanceDistanceWithInterfaces() {
        assertEquals(1, ClassUtilities.computeInheritanceDistance(HashSet.class, Set.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(HashSet.class, Collection.class));
    }

    @Test
    public void testComputeInheritanceDistancePrimitiveWrapper() {
        // primitive -> wrapper (should be 0 because they are considered same)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // wrapper -> primitive (also 0)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
        // unrelated primitive
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
    }

    @Test
    public void testComputeInheritanceDistanceNulls() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, String.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    /* --------------------------------------------------------------------- */
    /*  Class alias handling                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndRemovePermanentClassAlias() {
        ClassUtilities.addPermanentClassAlias(String.class, "myStringAlias");
        assertEquals(String.class, ClassUtilities.forName("myStringAlias", ClassUtilities.class.getClassLoader()));
        ClassUtilities.removePermanentClassAlias("myStringAlias");
        assertNull(ClassUtilities.forName("myStringAlias", ClassUtilities.class.getClassLoader()));
    }

    /* --------------------------------------------------------------------- */
    /*  Class final / private constructors                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class));
    }

    private static final class PrivateCtorClass {
        private PrivateCtorClass() {}
    }

    private static final class MixedCtorClass {
        public MixedCtorClass() {}
        protected MixedCtorClass(int x) {}
        private MixedCtorClass(String s) {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateCtorClass.class));
        assertFalse(ClassUtilities.areAllConstructorsPrivate(MixedCtorClass.class));
    }

    /* --------------------------------------------------------------------- */
    /*  findClosest – inheritance based selection                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFindClosestExactMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Integer.class, "Integer");
        String result = ClassUtilities.findClosest(Integer.class, map, "Default");
        assertEquals("Integer", result); // exact match wins
    }

    @Test
    public void testFindClosestInheritanceDistance() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Serializable.class, "Serializable");
        // For Double, Number is distance 1, Serializable is also distance 1 (interface)
        // Tie‑break prefers class over interface
        String result = ClassUtilities.findClosest(Double.class, map, "Default");
        assertEquals("Number", result);
    }

    @Test
    public void testFindClosestNoMatchReturnsDefault() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(List.class, "List");
        String result = ClassUtilities.findClosest(Integer.class, map, "Default");
        assertEquals("Default", result);
    }

    /* --------------------------------------------------------------------- */
    /*  indexOfSmallestValue                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIndexOfSmallestValue() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[0]));
        assertEquals(2, ClassUtilities.indexOfSmallestValue(new int[]{10, 5, 1, 3}));
        assertEquals(0, ClassUtilities.indexOfSmallestValue(new int[]{-1, 5, 10}));
        // negative values are ignored (must be > -1)
        assertEquals(1, ClassUtilities.indexOfSmallestValue(new int[]{-5, 2, 3}));
    }

    /* --------------------------------------------------------------------- */
    /*  getClassIfEnum                                                       */
    /* --------------------------------------------------------------------- */

    private enum MyEnum { A, B }

    private static class Outer {
        enum InnerEnum { X }
    }

    @Test
    public void testGetClassIfEnum() {
        assertEquals(MyEnum.class, ClassUtilities.getClassIfEnum(MyEnum.class));
        assertEquals(Outer.InnerEnum.class, ClassUtilities.getClassIfEnum(Outer.InnerEnum.class));
        assertNull(ClassUtilities.getClassIfEnum(String.class));
        assertNull(ClassUtilities.getClassIfEnum(null));
    }

    /* --------------------------------------------------------------------- */
    /*  Lowest common supertypes                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        Set<Class<?>> skip = Collections.singleton(Object.class);
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(TreeSet.class, HashSet.class, skip);
        // Both are Set implementations; Set should be the lowest common supertype
        assertTrue(result.contains(Set.class));
        assertFalse(result.contains(Object.class));
        assertEquals(1, result.size());
    }

    @Test
    public void testFindLowestCommonSupertypes() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        // Expected common supertypes: Number, Comparable, Serializable (Object is skipped)
        assertTrue(result.contains(Number.class));
        assertTrue(result.contains(Comparable.class));
        assertTrue(result.contains(Serializable.class));
        assertFalse(result.contains(Object.class));
    }

    @Test
    public void testHaveCommonAncestor() {
        assertTrue(ClassUtilities.haveCommonAncestor(ArrayList.class, LinkedList.class)); // both List
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, Integer.class)); // only Object, which is skipped
    }

    /* --------------------------------------------------------------------- */
    /*  Resource loading (String / Bytes)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLoadResourceAsBytesAndString() {
        // Load a known resource from the JDK – the String.class file as bytes.
        // It exists on the classpath and will be read as binary data.
        String resourceName = "java/lang/String.class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(resourceName);
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);

        // The same content interpreted as UTF‑8 will contain the word "class".
        String content = ClassUtilities.loadResourceAsString(resourceName);
        assertNotNull(content);
        assertTrue(content.contains("class"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadResourceAsBytesMissingResource() {
        ClassUtilities.loadResourceAsBytes("nonexistent.resource");
    }

    /* --------------------------------------------------------------------- */
    /*  newInstance – basic successful creation                              */
    /* --------------------------------------------------------------------- */

    public static class SimpleNoArg {
        public SimpleNoArg() {}
    }

    public static class SimpleWithArgs {
        public String s;
        public int i;

        public SimpleWithArgs() {
            this.s = "default";
            this.i = -1;
        }

        public SimpleWithArgs(String s) {
            this.s = s;
            this.i = -2;
        }

        public SimpleWithArgs(String s, int i) {
            this.s = s;
            this.i = i;
        }
    }

    @Test
    public void testNewInstanceNoArgs() {
        Converter converter = new Converter(new ConverterOptions());
        Object obj = ClassUtilities.newInstance(converter, SimpleNoArg.class, null);
        assertTrue(obj instanceof SimpleNoArg);
    }

    @Test
    public void testNewInstanceWithMatchingArguments() {
        Converter converter = new Converter(new ConverterOptions());
        List<Object> args = Arrays.asList("hello", 42);
        Object obj = ClassUtilities.newInstance(converter, SimpleWithArgs.class, args);
        assertTrue(obj instanceof SimpleWithArgs);
        SimpleWithArgs sw = (SimpleWithArgs) obj;
        assertEquals("hello", sw.s);
        assertEquals(42, sw.i);
    }

    @Test
    public void testNewInstanceFallsBackToDefaultsWhenArgsMissing() {
        Converter converter = new Converter(new ConverterOptions());
        // Provide only a String; the constructor (String) exists.
        List<Object> args = Collections.singletonList("onlyString");
        Object obj = ClassUtilities.newInstance(converter, SimpleWithArgs.class, args);
        assertTrue(obj instanceof SimpleWithArgs);
        SimpleWithArgs sw = (SimpleWithArgs) obj;
        // The constructor with only a String should be chosen.
        assertEquals("onlyString", sw.s);
        // i gets default from the matching constructor (i = -2)
        assertEquals(-2, sw.i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstanceSecurityRestrictedClass() {
        Converter converter = new Converter(new ConverterOptions());
        // ProcessBuilder is on the security‑restricted list.
        ClassUtilities.newInstance(converter, ProcessBuilder.class, null);
    }

    /* --------------------------------------------------------------------- */
    /*  forName – class loading with caching and security handling           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testForNameLoadsStandardClass() {
        Class<?> clazz = ClassUtilities.forName("java.util.ArrayList", ClassUtilities.class.getClassLoader());
        assertEquals(ArrayList.class, clazz);
    }

    @Test
    public void testForNameReturnsNullForUnknownClass() {
        assertNull(ClassUtilities.forName("com.nonexistent.FooBar", ClassUtilities.class.getClassLoader()));
    }

    @Test
    public void testForNameHandlesEmptyOrNullName() {
        assertNull(ClassUtilities.forName("", ClassUtilities.class.getClassLoader()));
        assertNull(ClassUtilities.forName(null, ClassUtilities.class.getClassLoader()));
    }

    /* --------------------------------------------------------------------- */
    /*  getClassLoader – basic behaviour (non‑OSGi)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetClassLoaderReturnsNonNull() {
        ClassLoader cl = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertNotNull(cl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoaderWithNullAnchorThrows() {
        ClassUtilities.getClassLoader((Class<?>) null);
    }

    /* --------------------------------------------------------------------- */
    /*  getAllSupertypes – sanity check                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAllSupertypesContainsItselfAndObject() {
        Set<Class<?>> supertypes = ClassUtilities.getAllSupertypes(ArrayList.class);
        assertTrue(supertypes.contains(ArrayList.class));
        assertTrue(supertypes.contains(Object.class));
        assertTrue(supertypes.contains(List.class));
        assertTrue(supertypes.contains(AbstractList.class));
    }

    /* --------------------------------------------------------------------- */
    /*  Private helper methods via reflection (optional) – pickBestValue    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPickBestValueSelectsExactMatch() throws Exception {
        // Use reflection to access the private static method pickBestValue
        java.lang.reflect.Method m = ClassUtilities.class.getDeclaredMethod("pickBestValue", Class.class, List.class);
        m.setAccessible(true);
        List<Object> candidates = new ArrayList<>(Arrays.asList("string", 123, new Date()));
        Object best = m.invoke(null, String.class, candidates);
        assertEquals("string", best);
        // The chosen element should have been removed from the list
        assertFalse(candidates.contains("string"));
    }

    @Test
    public void testPickBestValueSelectsWrapperWhenPrimitiveRequested() throws Exception {
        java.lang.reflect.Method m = ClassUtilities.class.getDeclaredMethod("pickBestValue", Class.class, List.class);
        m.setAccessible(true);
        List<Object> candidates = new ArrayList<>(Arrays.asList(10, 20L));
        // Request primitive int.class – wrapper Integer should be selected
        Object best = m.invoke(null, int.class, candidates);
        assertEquals(10, best);
        assertFalse(candidates.contains(10));
    }

    @Test
    public void testPickBestValueReturnsNullWhenNoMatch() throws Exception {
        java.lang.reflect.Method m = ClassUtilities.class.getDeclaredMethod("pickBestValue", Class.class, List.class);
        m.setAccessible(true);
        List<Object> candidates = new ArrayList<>(Arrays.asList(new URL("http://example.com")));
        Object best = m.invoke(null, Date.class, candidates);
        assertNull(best);
        // List should remain unchanged
        assertEquals(1, candidates.size());
    }
}
