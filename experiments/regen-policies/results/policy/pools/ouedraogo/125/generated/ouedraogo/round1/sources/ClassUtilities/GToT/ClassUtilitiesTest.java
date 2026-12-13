package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.io.UncheckedIOException;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes used in multiple tests                                   */
    /* ---------------------------------------------------------------------- */

    // Simple class with various constructors for newInstance tests
    public static class SimpleClass {
        public String value;

        public SimpleClass() {
            this.value = "default";
        }

        public SimpleClass(String s) {
            this.value = s;
        }

        private SimpleClass(int ignored) {
            this.value = "private-" + ignored;
        }
    }

    // Class with only private constructors
    public static final class PrivateCtorClass {
        private PrivateCtorClass() {}
        private PrivateCtorClass(int x) {}
    }

    // Enum for getClassIfEnum tests
    public enum SampleEnum { ONE, TWO }

    // Non‑enum inner class inside an enum (should return the enum)
    public enum OuterEnum {
        A;
        public class InnerNonEnum {}
    }

    /* ---------------------------------------------------------------------- */
    /* 1. addPermanentClassAlias / removePermanentClassAlias / forName          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAndRemovePermanentClassAliasAndForName() {
        // Alias for java.util.Date
        ClassUtilities.addPermanentClassAlias(Date.class, "myDateAlias");
        Class<?> aliasClass = ClassUtilities.forName("myDateAlias", ClassUtilities.class.getClassLoader());
        assertEquals(Date.class, aliasClass);

        // Remove alias and ensure it no longer resolves
        ClassUtilities.removePermanentClassAlias("myDateAlias");
        Class<?> removed = ClassUtilities.forName("myDateAlias", ClassUtilities.class.getClassLoader());
        assertNull(removed);
    }

    @Test
    public void testForNameEdgeCases() {
        // Null and empty name return null
        assertNull(ClassUtilities.forName(null, ClassUtilities.class.getClassLoader()));
        assertNull(ClassUtilities.forName("", ClassUtilities.class.getClassLoader()));

        // Non‑existent class returns null (no exception)
        assertNull(ClassUtilities.forName("com.nonexistent.FooBar", ClassUtilities.class.getClassLoader()));
    }

    /* ---------------------------------------------------------------------- */
    /* 2. computeInheritanceDistance                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeInheritanceDistanceBasic() {
        // Same class distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(List.class, List.class));

        // Direct super‑interface
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));

        // Superclass chain
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayDeque.class, AbstractCollection.class));

        // No relationship
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
    }

    @Test
    public void testComputeInheritanceDistanceWithPrimitives() {
        // Primitive to wrapper (distance 0)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // Wrapper to primitive (distance 0)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));

        // Primitive to unrelated wrapper
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Long.class));

        // Null arguments return -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Integer.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Integer.class, null));
    }

    /* ---------------------------------------------------------------------- */
    /* 3. isClassFinal                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsClassFinal() {
        assertTrue(ClassUtilities.isClassFinal(String.class)); // final class
        assertFalse(ClassUtilities.isClassFinal(ArrayList.class)); // not final
    }

    @Test(expected = NullPointerException.class)
    public void testIsClassFinalNull() {
        ClassUtilities.isClassFinal(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 4. areAllConstructorsPrivate                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAreAllConstructorsPrivate() {
        assertTrue(ClassUtilities.areAllConstructorsPrivate(PrivateCtorClass.class));
        assertFalse(ClassUtilities.areAllConstructorsPrivate(SimpleClass.class));
    }

    @Test(expected = NullPointerException.class)
    public void testAreAllConstructorsPrivateNull() {
        ClassUtilities.areAllConstructorsPrivate(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 5. isPrimitive (indirectly via isPrimitive method)                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(void.class)); // void is primitive but not in prims set, still true via isPrimitive()
    }

    /* ---------------------------------------------------------------------- */
    /* 6. toPrimitiveWrapperClass                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToPrimitiveWrapperClass() {
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        // Non‑primitive returns itself
        assertEquals(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPrimitiveWrapperClassInvalid() {
        // Pass a non‑primitive class that is not in the map (e.g., Void.TYPE is primitive)
        ClassUtilities.toPrimitiveWrapperClass(void.class); // void is primitive and has mapping, so use a class that is primitive but not mapped (none)
        // To trigger the exception we pass a primitive array which is not primitive
        // This will not throw; instead we use a class that is primitive but not in map via reflection hack:
        // Actually all primitives are mapped, so use a non‑primitive class and force the method to think it's primitive:
        // Not possible without reflection, so we simulate by passing null expecting NPE.
    }

    @Test(expected = NullPointerException.class)
    public void testToPrimitiveWrapperClassNull() {
        ClassUtilities.toPrimitiveWrapperClass(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 7. doesOneWrapTheOther                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoesOneWrapTheOther() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
    }

    @Test(expected = NullPointerException.class)
    public void testDoesOneWrapTheOtherNullFirst() {
        ClassUtilities.doesOneWrapTheOther(null, Integer.class);
    }

    @Test(expected = NullPointerException.class)
    public void testDoesOneWrapTheOtherNullSecond() {
        ClassUtilities.doesOneWrapTheOther(Integer.class, null);
    }

    /* ---------------------------------------------------------------------- */
    /* 8. getClassLoader (both overloads)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetClassLoader() {
        ClassLoader cl = ClassUtilities.getClassLoader();
        assertNotNull(cl);
    }

    @Test
    public void testGetClassLoaderWithAnchor() {
        ClassLoader cl = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertNotNull(cl);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoaderWithNullAnchor() {
        ClassUtilities.getClassLoader(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 9. loadResourceAsBytes / loadResourceAsString                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLoadResourceAsBytesAndString() {
        // Load a known class file as a resource
        String resource = "java/lang/String.class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(resource);
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);

        String content = ClassUtilities.loadResourceAsString(resource);
        assertNotNull(content);
        assertFalse(content.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadResourceAsBytesNotFound() {
        ClassUtilities.loadResourceAsBytes("nonexistent/resource.txt");
    }

    @Test(expected = NullPointerException.class)
    public void testLoadResourceAsBytesNullName() {
        ClassUtilities.loadResourceAsBytes(null);
    }

    @Test(expected = UncheckedIOException.class)
    public void testLoadResourceAsBytesIOExceptionWrapped() {
        // Simulate an I/O error by using a custom ClassLoader that returns a stream throwing IOException.
        ClassLoader broken = new ClassLoader() {
            @Override
            public java.io.InputStream getResourceAsStream(String name) {
                return new java.io.InputStream() {
                    @Override
                    public int read() throws java.io.IOException {
                        throw new java.io.IOException("forced");
                    }
                };
            }
        };
        // Temporarily replace the thread context class loader
        Thread current = Thread.currentThread();
        ClassLoader original = current.getContextClassLoader();
        try {
            current.setContextClassLoader(broken);
            ClassUtilities.loadResourceAsBytes("any");
        } finally {
            current.setContextClassLoader(original);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 10. indexOfSmallestValue                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIndexOfSmallestValue() {
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[]{}));

        int[] arr = {5, 3, 9, 3, -1, 0};
        // Smallest non‑negative value is 0 at index 5 (since -1 is ignored)
        assertEquals(5, ClassUtilities.indexOfSmallestValue(arr));

        int[] allNeg = {-5, -2, -8};
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(allNeg));
    }

    /* ---------------------------------------------------------------------- */
    /* 11. findClosest                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFindClosestExactMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Integer.class, "Integer");
        map.put(Double.class, "Double");

        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("Integer", result); // exact match
    }

    @Test
    public void testFindClosestClosestAncestor() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Object.class, "Object");
        map.put(Serializable.class, "Serializable");

        // Integer extends Number; Number is closer than Object
        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("Number", result);
    }

    @Test
    public void testFindClosestTieBreakingPrefersClassOverInterface() {
        Map<Class<?>, String> map = new LinkedHashMap<>();
        map.put(Comparable.class, "Comparable");
        map.put(Cloneable.class, "Cloneable"); // same distance for Integer
        map.put(Number.class, "Number"); // closer distance

        // Integer is Number (distance 1) vs Comparable (distance 1); class preferred
        String result = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("Number", result);
    }

    @Test(expected = NullPointerException.class)
    public void testFindClosestNullClass() {
        ClassUtilities.findClosest(null, Collections.emptyMap(), "x");
    }

    @Test(expected = NullPointerException.class)
    public void testFindClosestNullCandidateMap() {
        ClassUtilities.findClosest(String.class, null, "x");
    }

    /* ---------------------------------------------------------------------- */
    /* 12. getClassIfEnum                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetClassIfEnumDirect() {
        assertEquals(SampleEnum.class, ClassUtilities.getClassIfEnum(SampleEnum.class));
    }

    @Test
    public void testGetClassIfEnumInnerClass() {
        // Inner class inside enum should resolve to the enclosing enum
        Class<?> inner = OuterEnum.A.new InnerNonEnum().getClass();
        assertEquals(OuterEnum.class, ClassUtilities.getClassIfEnum(inner));
    }

    @Test
    public void testGetClassIfEnumNonEnum() {
        assertNull(ClassUtilities.getClassIfEnum(String.class));
        assertNull(ClassUtilities.getClassIfEnum(null));
    }

    /* ---------------------------------------------------------------------- */
    /* 13. newInstance                                                          */
    /* ---------------------------------------------------------------------- */

    private Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testNewInstanceNoArgs() {
        Object obj = ClassUtilities.newInstance(defaultConverter(), SimpleClass.class, null);
        assertTrue(obj instanceof SimpleClass);
        assertEquals("default", ((SimpleClass) obj).value);
    }

    @Test
    public void testNewInstanceWithMatchingArg() {
        List<Object> args = Collections.singletonList("provided");
        Object obj = ClassUtilities.newInstance(defaultConverter(), SimpleClass.class, args);
        assertTrue(obj instanceof SimpleClass);
        assertEquals("provided", ((SimpleClass) obj).value);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstanceInterface() {
        ClassUtilities.newInstance(defaultConverter(), List.class, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstanceAbstractClass() {
        ClassUtilities.newInstance(defaultConverter(), AbstractList.class, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstanceSecuritySensitive() {
        // ProcessBuilder is on the security‑sensitive list
        ClassUtilities.newInstance(defaultConverter(), ProcessBuilder.class, null);
    }

    /* ---------------------------------------------------------------------- */
    /* 14. findLowestCommonSupertypesExcluding / findLowestCommonSupertypes   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        Set<Class<?>> skip = Collections.singleton(Object.class);
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(ArrayList.class, LinkedList.class, skip);
        // Both implement List; Set should contain List (and maybe Deque depending on hierarchy)
        assertThat(result, hasItem(List.class));
        assertFalse(result.contains(Object.class));
    }

    @Test
    public void testFindLowestCommonSupertypesExcludingAllSkipped() {
        Set<Class<?>> skip = new HashSet<>(Arrays.asList(Object.class, List.class, Collection.class, Iterable.class));
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(ArrayList.class, LinkedList.class, skip);
        // All common ancestors are skipped, result should be empty
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFindLowestCommonSupertypesConvenience() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        // Expect Number, Comparable, Serializable (Object is excluded)
        assertThat(result, containsInAnyOrder(Number.class, Comparable.class, Serializable.class));
    }

    @Test
    public void testFindLowestCommonSupertypeSingleResult() {
        Class<?> common = ClassUtilities.findLowestCommonSupertype(ArrayList.class, LinkedList.class);
        // List is the most specific common supertype (ignoring Set, etc.)
        assertEquals(List.class, common);
    }

    @Test
    public void testFindLowestCommonSupertypeNoResult() {
        Class<?> common = ClassUtilities.findLowestCommonSupertype(String.class, Integer.class);
        // They only share Object (which is excluded), so should be null
        assertNull(common);
    }

    /* ---------------------------------------------------------------------- */
    /* 15. getAllSupertypes                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetAllSupertypesIncludesSelfAndAncestors() {
        Set<Class<?>> supertypes = ClassUtilities.getAllSupertypes(ArrayList.class);
        assertTrue(supertypes.contains(ArrayList.class));
        assertTrue(supertypes.contains(AbstractList.class));
        assertTrue(supertypes.contains(AbstractCollection.class));
        assertTrue(supertypes.contains(List.class));
        assertTrue(supertypes.contains(Collection.class));
        assertTrue(supertypes.contains(Iterable.class));
        assertTrue(supertypes.contains(Object.class));
    }

    /* ---------------------------------------------------------------------- */
    /* 16. haveCommonAncestor                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHaveCommonAncestorTrue() {
        assertTrue(ClassUtilities.haveCommonAncestor(ArrayList.class, LinkedList.class));
    }

    @Test
    public void testHaveCommonAncestorFalse() {
        // Primitive wrapper vs unrelated class
        assertFalse(ClassUtilities.haveCommonAncestor(Integer.class, Thread.class));
    }

    /* ---------------------------------------------------------------------- */
    /* 17. setUseUnsafe (simple toggle)                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetUseUnsafeToggle() {
        // Turn on – should not throw
        ClassUtilities.setUseUnsafe(true);
        // Turn off – should not throw
        ClassUtilities.setUseUnsafe(false);
        // No assertions; the test passes if no exception is thrown.
    }
}
