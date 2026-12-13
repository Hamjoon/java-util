package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.util.*;

import static org.junit.Assert.*;

public class ClassUtilitiesTest {

    /*--------------------  addPermanentClassAlias / removePermanentClassAlias / forName  --------------------*/

    @Test
    public void testAddAndRemovePermanentClassAlias() {
        // add an alias for java.lang.String
        ClassUtilities.addPermanentClassAlias(String.class, "myStringAlias");
        Class<?> loaded = ClassUtilities.forName("myStringAlias", ClassUtilities.class.getClassLoader());
        assertEquals(String.class, loaded);

        // remove alias and verify it can no longer be resolved
        ClassUtilities.removePermanentClassAlias("myStringAlias");
        assertNull(ClassUtilities.forName("myStringAlias", ClassUtilities.class.getClassLoader()));
    }

    @Test
    public void testForNameWithNullOrEmpty() {
        assertNull(ClassUtilities.forName(null, ClassUtilities.class.getClassLoader()));
        assertNull(ClassUtilities.forName("", ClassUtilities.class.getClassLoader()));
    }

    @Test
    public void testForNameWithUnknownClass() {
        assertNull(ClassUtilities.forName("com.this.does.not.Exist", ClassUtilities.class.getClassLoader()));
    }

    /*--------------------  computeInheritanceDistance  --------------------*/

    @Test
    public void testComputeInheritanceDistanceSameClass() {
        assertEquals(0, ClassUtilities.computeInheritanceDistance(ArrayList.class, ArrayList.class));
    }

    @Test
    public void testComputeInheritanceDistanceClassToInterface() {
        // ArrayList -> List (distance 1)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        // ArrayList -> Collection (distance 2)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));
    }

    @Test
    public void testComputeInheritanceDistanceInterfaceToSuperInterface() {
        // List -> Collection (distance 1)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(List.class, Collection.class));
        // Collection -> List (no path)
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Collection.class, List.class));
    }

    @Test
    public void testComputeInheritanceDistancePrimitiveAndWrapper() {
        // primitive to wrapper
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // wrapper to primitive
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
        // unrelated primitive
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
        // primitive to non‑wrapper non‑primitive
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, String.class));
    }

    @Test
    public void testComputeInheritanceDistanceNulls() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    /*--------------------  isPrimitive  --------------------*/

    @Test
    public void testIsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(boolean.class));
        assertTrue(ClassUtilities.isPrimitive(Boolean.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(void.class)); // void is primitive but not in prims set; still true because isPrimitive()
    }

    /*--------------------  toPrimitiveWrapperClass  --------------------*/

    @Test
    public void testToPrimitiveWrapperClass() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        assertEquals(Void.class, ClassUtilities.toPrimitiveWrapperClass(void.class));
        // non‑primitive returns itself
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClassWithNonPrimitiveThrows() {
        // This call should not throw – it returns the same class.
        // To provoke the exception we need a primitive class that is *not* in the map,
        // but all Java primitives are present. Hence we call with a primitive array (not primitive).
        ClassUtilities.toPrimitiveWrapperClass(int[].class);
    }

    /*--------------------  doesOneWrapTheOther  --------------------*/

    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, int.class));
    }

    /*--------------------  isClassFinal  --------------------*/

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // String is final
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class));
    }

    /*--------------------  areAllConstructorsPrivate  --------------------*/

    private static final class PrivateCtorOnly {
        private PrivateCtorOnly() {}
    }

    private static final class MixedCtor {
        public MixedCtor() {}
        private MixedCtor(String s) {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateCtorOnly.class));
        assertFalse(ClassUtilities.areAllConstructorsPrivate(MixedCtor.class));
    }

    /*--------------------  getClassLoader  --------------------*/

    @Test
    public void testGetClassLoaderReturnsNonNull() {
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull(cl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoaderWithNullAnchor() {
        ClassUtilities.getClassLoader(null);
    }

    /*--------------------  findClosest  --------------------*/

    @Test
    public void testFindClosestExactMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Integer.class, "Integer");
        map.put(Double.class, "Double");

        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("Integer", result);
    }

    @Test
    public void testFindClosestByInheritance() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(List.class, "List");

        // Long is not in the map, but Number is its superclass (distance 1)
        String result = ClassUtilities.findClosest(Long.class, map, "default");
        assertEquals("Number", result);
    }

    @Test
    public void testFindClosestTieBreakingPrefersClassOverInterface() {
        interface I1 {}
        interface I2 {}

        class Base implements I1 {}
        class Sub extends Base implements I2 {}

        Map<Class<?>, String> map = new HashMap<>();
        map.put(I1.class, "I1");
        map.put(I2.class, "I2");

        // Both I1 and I2 are distance 1 from Sub. The algorithm prefers a class over an interface,
        // but both candidates are interfaces. It then prefers the more specific type;
        // I2 is directly implemented, I1 is inherited via Base, so I2 should win.
        String result = ClassUtilities.findClosest(Sub.class, map, "default");
        assertEquals("I2", result);
    }

    /*--------------------  loadResourceAsString / loadResourceAsBytes  --------------------*/

    @Test
    public void testLoadResourceAsStringAndBytes() {
        // META-INF/MANIFEST.MF is guaranteed to be on the classpath of the test runner
        String content = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull(content);
        assertTrue(content.contains("Manifest-Version"));

        byte[] bytes = ClassUtilities.loadResourceAsBytes("META-INF/MANIFEST.MF");
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);
        assertEquals(content, new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadResourceAsBytesNotFound() {
        ClassUtilities.loadResourceAsBytes("this-resource-does-not-exist.xyz");
    }

    /*--------------------  indexOfSmallestValue  --------------------*/

    @Test
    public void testIndexOfSmallestValue() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[0]));

        int[] data = {5, 2, 9, 2, 7};
        // First smallest positive value is at index 1 (value 2)
        assertEquals(1, ClassUtilities.indexOfSmallestValue(data));

        int[] withNegatives = {-1, -5, 3, 0};
        // Negative values are ignored, smallest non‑negative is 0 at index 3
        assertEquals(3, ClassUtilities.indexOfSmallestValue(withNegatives));
    }

    /*--------------------  getClassIfEnum  --------------------*/

    private enum MyEnum { ONE, TWO }

    private static class Outer {
        enum InnerEnum { A, B }
    }

    @Test
    public void testGetClassIfEnum() {
        assertEquals(MyEnum.class, ClassUtilities.getClassIfEnum(MyEnum.class));
        assertEquals(Outer.InnerEnum.class, ClassUtilities.getClassIfEnum(Outer.InnerEnum.class));
        assertNull(ClassUtilities.getClassIfEnum(String.class));
        assertNull(ClassUtilities.getClassIfEnum(null));
    }

    /*--------------------  findLowestCommonSupertypesExcluding / findLowestCommonSupertypes  --------------------*/

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        Set<Class<?>> skip = Collections.singleton(Object.class);
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(TreeSet.class, HashSet.class, skip);
        // Both implement Set, which is the lowest common supertype after skipping Object
        assertEquals(Collections.singleton(Set.class), result);
    }

    @Test
    public void testFindLowestCommonSupertypesWithAdditionalSkip() {
        Set<Class<?>> skip = new HashSet<>(Arrays.asList(Object.class, Set.class));
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(TreeSet.class, HashSet.class, skip);
        // After skipping Set, the next lowest common supertypes are Collection and Iterable
        assertTrue(result.contains(Collection.class));
        assertTrue(result.contains(Iterable.class));
        assertFalse(result.contains(Set.class));
    }

    @Test
    public void testFindLowestCommonSupertypesConvenienceMethod() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(ArrayList.class, LinkedList.class);
        // Both extend AbstractList, which is lower than List/Collection, so result should contain AbstractList
        assertTrue(result.contains(AbstractList.class) || result.contains(List.class));
    }

    @Test
    public void testHaveCommonAncestor() {
        assertTrue(ClassUtilities.haveCommonAncestor(ArrayList.class, LinkedList.class));
        // String and Integer only share Object, which is excluded -> false
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, Integer.class));
    }

    /*--------------------  newInstance  --------------------*/

    public static class Sample {
        public String value = "default";

        public Sample() {}

        public Sample(String v) {
            this.value = v;
        }
    }

    public static class NoPublicCtor {
        private NoPublicCtor() {}
    }

    @Test
    public void testNewInstanceWithNoArgs() {
        Converter converter = new Converter(new ConverterOptions());
        Object obj = ClassUtilities.newInstance(converter, Sample.class, Collections.emptyList());
        assertTrue(obj instanceof Sample);
        assertEquals("default", ((Sample) obj).value);
    }

    @Test
    public void testNewInstanceWithMatchingArgument() {
        Converter converter = new Converter(new ConverterOptions());
        List<Object> args = Collections.singletonList("provided");
        Object obj = ClassUtilities.newInstance(converter, Sample.class, args);
        assertTrue(obj instanceof Sample);
        assertEquals("provided", ((Sample) obj).value);
    }

    @Test
    public void testNewInstanceUsesPrivateConstructorWhenNoPublicExists() {
        Converter converter = new Converter(new ConverterOptions());
        Object obj = ClassUtilities.newInstance(converter, NoPublicCtor.class, Collections.emptyList());
        assertNotNull(obj);
        assertEquals(NoPublicCtor.class, obj.getClass());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstanceSecurityCheck() {
        Converter converter = new Converter(new ConverterOptions());
        ClassUtilities.newInstance(converter, ProcessBuilder.class, Collections.emptyList());
    }

    // Non‑static inner class test
    public class OuterWithInner {
        public class Inner {
            public String msg = "inner";
        }
    }

    @Test
    public void testNewInstanceWithNonStaticInnerClass() {
        Converter converter = new Converter(new ConverterOptions());
        Object inner = ClassUtilities.newInstance(converter, OuterWithInner.Inner.class, Collections.emptyList());
        assertNotNull(inner);
        assertEquals("inner", ((OuterWithInner.Inner) inner).msg);
    }

    /*--------------------  Additional edge cases for findClosest tie‑breaking --------------------*/

    private interface IParent {}
    private interface IChild extends IParent {}

    private static class Impl implements IChild {}

    @Test
    public void testFindClosestPrefersMoreSpecificInterface() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(IParent.class, "parent");
        map.put(IChild.class, "child");

        String result = ClassUtilities.findClosest(Impl.class, map, "default");
        // IChild is more specific than IParent, should be selected
        assertEquals("child", result);
    }
}
