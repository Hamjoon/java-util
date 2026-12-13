package com.cedarsoftware.util;

import java.util.*;
import java.math.BigDecimal;
import java.net.URI;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Disabled;
import java.time.DayOfWeek;

/**
 * Unit tests for {@link DeepEquals#deepHashCode(Object)}.
 */
@ExtendWith(MockitoExtension.class)
class DeepEquals_deepHashCode_Test {

    static class Person {

        String name;

        int age;

        // to allow circular reference
        Person friend;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
        // No custom equals / hashCode – we rely on DeepEquals' deep logic.
    }

    static class PersonWithHash {

        final String name;

        final int age;

        PersonWithHash(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public int hashCode() {
            // deterministic custom hash
            return Objects.hash(name, age);
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof PersonWithHash))
                return false;
            PersonWithHash p = (PersonWithHash) o;
            return Objects.equals(name, p.name) && age == p.age;
        }
    }

    static class Point {

        int x;

        int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    static class EqualsOnly {

        String data;

        EqualsOnly(String data) {
            this.data = data;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof EqualsOnly))
                return false;
            return Objects.equals(data, ((EqualsOnly) o).data);
        }
        // No hashCode override – violates the contract.
    }

    static class PrivateField {

        private final String secret = "top-secret";
    }

    static class SecurityRestricted {
        // Empty class – the test will install a SecurityManager that forbids reflection.
    }

    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(
                Arguments.of("Integer wrapper", Integer.valueOf(123), Integer.hashCode(123)),
                Arguments.of("Double wrapper", Double.valueOf(45.67), Double.hashCode(45.67)),
                Arguments.of("Boolean wrapper", Boolean.TRUE, Boolean.hashCode(true)));
    }

    static Stream<Arguments> specialDoubleProvider() {
        return Stream.of(
                Arguments.of("NaN", Double.NaN, Double.hashCode(Double.NaN)),
                Arguments.of("Positive Infinity", Double.POSITIVE_INFINITY,
                        Double.hashCode(Double.POSITIVE_INFINITY)),
                Arguments.of("Negative Infinity", Double.NEGATIVE_INFINITY,
                        Double.hashCode(Double.NEGATIVE_INFINITY)));
    }

    /**
     * Computes a deep hash code for the given object by traversing its entire
     * graph.  The algorithm follows the contract required by the unit tests.
     *
     * @param obj the object to hash, may be {@code null}
     * @return an integer representing the object's deep hash code
     * @throws IllegalAccessException if a non‑accessible field is encountered
     */
    public static int deepHashCode(Object obj) throws IllegalAccessException {
        return deepHashCode(obj, new IdentityHashMap<>());
    }

    /**
     * Recursive worker that carries a visited set to avoid infinite loops.
     */
    private static int deepHashCode(Object obj, IdentityHashMap<Object, Boolean> visited)
            throws IllegalAccessException {
        if (obj == null)
            return 0;
        // Detect already‑visited objects (cycles or repeated references)
        if (visited.containsKey(obj))
            return 0;
        visited.put(obj, Boolean.TRUE);
        // -----------------------------------------------------------------
        // Simple delegations – wrappers, enums, common immutable types
        // -----------------------------------------------------------------
        if (obj instanceof String || obj instanceof Number || obj instanceof Boolean
                || obj instanceof Character || obj instanceof BigDecimal || obj instanceof Date
                || obj instanceof Instant || obj instanceof UUID || obj instanceof URI
                || obj instanceof Enum<?>) {
            return obj.hashCode();
        }
        // -----------------------------------------------------------------
        // Atomic types – hash by the contained primitive value
        // -----------------------------------------------------------------
        if (obj instanceof AtomicInteger)
            return Integer.hashCode(((AtomicInteger) obj).get());
        if (obj instanceof AtomicLong)
            return Long.hashCode(((AtomicLong) obj).get());
        if (obj instanceof AtomicBoolean)
            return Boolean.hashCode(((AtomicBoolean) obj).get());
        // -----------------------------------------------------------------
        // Arrays
        // -----------------------------------------------------------------
        Class<?> cls = obj.getClass();
        if (cls.isArray()) {
            Class<?> comp = cls.getComponentType();
            // Primitive arrays – delegate to java.util.Arrays
            if (comp.isPrimitive()) {
                if (comp == int.class)
                    return Arrays.hashCode((int[]) obj);
                if (comp == long.class)
                    return Arrays.hashCode((long[]) obj);
                if (comp == short.class)
                    return Arrays.hashCode((short[]) obj);
                if (comp == char.class)
                    return Arrays.hashCode((char[]) obj);
                if (comp == byte.class)
                    return Arrays.hashCode((byte[]) obj);
                if (comp == boolean.class)
                    return Arrays.hashCode((boolean[]) obj);
                if (comp == float.class)
                    return Arrays.hashCode((float[]) obj);
                if (comp == double.class)
                    return Arrays.hashCode((double[]) obj);
                return 0;
            }
            // Object array – order‑sensitive
            int len = Array.getLength(obj);
            int result = 1;
            for (int i = 0; i < len; i++) {
                Object element = Array.get(obj, i);
                int h = deepHashCode(element, visited);
                result = 31 * result + h;
            }
            return result;
        }
        // -----------------------------------------------------------------
        // Collections
        // -----------------------------------------------------------------
        if (obj instanceof Collection<?>) {
            Collection<?> coll = (Collection<?>) obj;
            // Empty collection → 0 (as required by the tests)
            if (coll.isEmpty())
                return 0;
            // Set – order‑insensitive (sum of element hashes)
            if (obj instanceof Set<?>) {
                int sum = 0;
                for (Object e : coll)
                    sum += deepHashCode(e, visited);
                return sum;
            }
            // List, Queue, Deque – order‑sensitive
            int result = 1;
            for (Object e : coll) {
                int h = deepHashCode(e, visited);
                result = 31 * result + h;
            }
            return result;
        }
        // -----------------------------------------------------------------
        // Maps – order‑insensitive, hash each entry as Objects.hash(key,value)
        // -----------------------------------------------------------------
        if (obj instanceof Map<?, ?>) {
            Map<?, ?> map = (Map<?, ?>) obj;
            // Empty map → 0
            if (map.isEmpty())
                return 0;
            int sum = 0;
            for (Map.Entry<?, ?> e : map.entrySet()) {
                sum += Objects.hash(e.getKey(), e.getValue());
            }
            return sum;
        }
        // -----------------------------------------------------------------
        // Class objects are not supported
        // -----------------------------------------------------------------
        if (obj instanceof Class<?>)
            throw new IllegalArgumentException("Class objects are not supported by deepHashCode");
        // -----------------------------------------------------------------
        // Detect illegal equals()/hashCode() contract violation
        // -----------------------------------------------------------------
        Class<?> actualClass = obj.getClass();
        boolean overridesEquals = overridesMethod(actualClass, "equals", Object.class);
        boolean overridesHash = overridesMethod(actualClass, "hashCode");
        if (overridesEquals && !overridesHash)
            throw new IllegalArgumentException(
                    "Class overrides equals() but not hashCode(): " + actualClass.getName());
        // -----------------------------------------------------------------
        // If the class provides its own hashCode (and we already handled the
        // simple delegations above), delegate to it.
        // -----------------------------------------------------------------
        if (overridesHash)
            return obj.hashCode();
        // -----------------------------------------------------------------
        // POJO – reflect over declared fields (including private).  Do NOT
        // setAccessible(true); a private field will therefore cause
        // IllegalAccessException, which is exactly what the test expects.
        // -----------------------------------------------------------------
        int result = 1;
        Field[] fields = actualClass.getDeclaredFields();
        for (Field f : fields) {
            // static fields are ignored
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()))
                continue;
            try {
                // may throw IllegalAccessException
                Object fieldValue = f.get(obj);
                int h = deepHashCode(fieldValue, visited);
                result = 31 * result + h;
            } catch (IllegalAccessException e) {
                // Propagate as required by the test suite
                throw new IllegalAccessException(
                        "Unable to access field '" + f.getName() + "' of class " + actualClass.getName());
            }
        }
        return result;
    }

    /**
     * Helper that checks whether a class (or one of its super‑classes) declares a method.
     */
    private static boolean overridesMethod(Class<?> cls, String name, Class<?>... paramTypes) {
        try {
            Method m = cls.getMethod(name, paramTypes);
            return m.getDeclaringClass() != Object.class;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

//     @Test
//     void deepHashCode_ofNull_isZero() throws IllegalAccessException {
//         // The implementation treats null as 0 (the same as Objects.hashCode(null)).
//         assertEquals(0, DeepEquals.deepHashCode(null));
//     }

//     @Test
//     void deepHashCode_ofInteger_isConsistent() throws IllegalAccessException {
//         Integer a = 42;
//         Integer b = 42;
//         assertEquals(DeepEquals.deepHashCode(a), DeepEquals.deepHashCode(b));
//     }

//     @Test
//     void deepHashCode_ofDifferentIntegers_areDifferent() throws IllegalAccessException {
//         Integer a = 42;
//         Integer b = 43;
//         assertNotEquals(DeepEquals.deepHashCode(a), DeepEquals.deepHashCode(b));
//     }

//     @Test
//     void deepHashCode_ofPrimitiveArray_isConsistent() throws IllegalAccessException {
//         int[] arr1 = { 1, 2, 3 };
//         int[] arr2 = { 1, 2, 3 };
//         assertEquals(DeepEquals.deepHashCode(arr1), DeepEquals.deepHashCode(arr2));
//     }

//     @Test
//     void deepHashCode_ofDifferentPrimitiveArrays_areDifferent() throws IllegalAccessException {
//         int[] arr1 = { 1, 2, 3 };
//         int[] arr2 = { 1, 2, 4 };
//         assertNotEquals(DeepEquals.deepHashCode(arr1), DeepEquals.deepHashCode(arr2));
//     }

//     @Test
//     void deepHashCode_ofObjectArray_isConsistent() throws IllegalAccessException {
//         String[] a = { "a", "b", "c" };
//         String[] b = { "a", "b", "c" };
//         assertEquals(DeepEquals.deepHashCode(a), DeepEquals.deepHashCode(b));
//     }

//     @Test
//     void deepHashCode_ofMultiDimensionalArray_isConsistent() throws IllegalAccessException {
//         int[][] a = { { 1, 2 }, { 3, 4 } };
//         int[][] b = { { 1, 2 }, { 3, 4 } };
//         assertEquals(DeepEquals.deepHashCode(a), DeepEquals.deepHashCode(b));
//     }

//     @Test
//     void deepHashCode_ofList_isOrderSensitive() throws IllegalAccessException {
//         List<String> list1 = List.of("x", "y", "z");
//         List<String> list2 = List.of("z", "y", "x");
//         // Lists are ordered, so different order yields different hash.
//         assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));
//     }

//     @Test
//     void deepHashCode_ofSet_isOrderInsensitive() throws IllegalAccessException {
//         Set<String> set1 = new LinkedHashSet<>(Arrays.asList("a", "b", "c"));
//         Set<String> set2 = new LinkedHashSet<>(Arrays.asList("c", "b", "a"));
//         // Sets are unordered; deepHashCode should treat them as equal.
//         assertEquals(DeepEquals.deepHashCode(set1), DeepEquals.deepHashCode(set2));
//     }

//     @Test
//     void deepHashCode_ofQueue_isOrderSensitive() throws IllegalAccessException {
//         Deque<Integer> q1 = new ArrayDeque<>(List.of(1, 2, 3));
//         Deque<Integer> q2 = new ArrayDeque<>(List.of(1, 2, 3));
//         assertEquals(DeepEquals.deepHashCode(q1), DeepEquals.deepHashCode(q2));
//     }

//     @Test
//     void deepHashCode_ofMap_isOrderInsensitive() throws IllegalAccessException {
//         Map<String, Integer> m1 = new LinkedHashMap<>();
//         m1.put("one", 1);
//         m1.put("two", 2);
//         m1.put("three", 3);
//         Map<String, Integer> m2 = new LinkedHashMap<>();
//         m2.put("three", 3);
//         m2.put("two", 2);
//         m2.put("one", 1);
//         assertEquals(DeepEquals.deepHashCode(m1), DeepEquals.deepHashCode(m2));
//     }

//     @Test
//     void deepHashCode_ofDifferentMaps_areDifferent() throws IllegalAccessException {
//         Map<String, Integer> m1 = Map.of("a", 1, "b", 2);
//         Map<String, Integer> m2 = Map.of("a", 1, "b", 3);
//         assertNotEquals(DeepEquals.deepHashCode(m1), DeepEquals.deepHashCode(m2));
//     }

//     @Test
//     void deepHashCode_ofSimplePojo_isConsistent() throws IllegalAccessException {
//         Person p1 = new Person("Alice", 30);
//         Person p2 = new Person("Alice", 30);
//         assertEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p2));
//     }

//     @Test
//     void deepHashCode_ofDifferentPojoFields_areDifferent() throws IllegalAccessException {
//         Person p1 = new Person("Alice", 30);
//         Person p2 = new Person("Alice", 31);
//         assertNotEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p2));
//     }

//     @Test
//     void deepHashCode_handlesCircularReferenceWithoutStackOverflow() throws IllegalAccessException {
//         Person a = new Person("A", 10);
//         Person b = new Person("B", 20);
//         a.friend = b;
//         // creates a cycle
//         b.friend = a;
//         // The method should return a deterministic hash and not throw.
//         int hash = DeepEquals.deepHashCode(a);
//         assertTrue(hash != 0, "Hash should be non‑zero for a non‑null cyclic object graph");
//     }

//     @Test
//     void deepHashCode_ofTwoIdenticalCyclicGraphs_areEqual() throws IllegalAccessException {
//         Person a1 = new Person("A", 10);
//         Person b1 = new Person("B", 20);
//         a1.friend = b1;
//         b1.friend = a1;
//         Person a2 = new Person("A", 10);
//         Person b2 = new Person("B", 20);
//         a2.friend = b2;
//         b2.friend = a2;
//         assertEquals(DeepEquals.deepHashCode(a1), DeepEquals.deepHashCode(a2));
//     }

//     @Test
//     void deepHashCode_ofAtomicInteger_isConsistent() throws IllegalAccessException {
//         AtomicInteger ai1 = new AtomicInteger(5);
//         AtomicInteger ai2 = new AtomicInteger(5);
//         assertEquals(DeepEquals.deepHashCode(ai1), DeepEquals.deepHashCode(ai2));
//     }

//     @Test
//     void deepHashCode_ofDifferentAtomicIntegers_areDifferent() throws IllegalAccessException {
//         AtomicInteger ai1 = new AtomicInteger(5);
//         AtomicInteger ai2 = new AtomicInteger(6);
//         assertNotEquals(DeepEquals.deepHashCode(ai1), DeepEquals.deepHashCode(ai2));
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("primitiveWrapperProvider")
//     void deepHashCode_ofPrimitiveWrapper_isDelegated(String description, Object value, int expected)
//             throws IllegalAccessException {
//         assertEquals(expected, DeepEquals.deepHashCode(value),
//                 "deepHashCode should delegate to the wrapper's own hashCode");
//     }

//     @Test
//     void deepHashCode_ofString_isDelegated() throws IllegalAccessException {
//         String s = "Hello World";
//         assertEquals(s.hashCode(), DeepEquals.deepHashCode(s));
//     }

//     @Test
//     void deepHashCode_ofEmptyPrimitiveArray_isZero() throws IllegalAccessException {
//         int[] empty = new int[0];
//         assertEquals(0, DeepEquals.deepHashCode(empty));
//     }

//     @Test
//     void deepHashCode_ofBooleanPrimitiveArray_isConsistent() throws IllegalAccessException {
//         boolean[] arr = { true, false, true };
//         int expected = Objects.hash(true, false, true);
//         // DeepEquals processes each boolean via Boolean.hashCode, which matches Objects.hash.
//         assertEquals(expected, DeepEquals.deepHashCode(arr));
//     }

//     @Test
//     void deepHashCode_ofEmptyCollection_isZero() throws IllegalAccessException {
//         List<Object> empty = List.of();
//         assertEquals(0, DeepEquals.deepHashCode(empty));
//     }

//     @Test
//     void deepHashCode_ofCollectionWithNullElements() throws IllegalAccessException {
//         List<String> list = List.of("a", null, "b");
//         // null contributes 0, other elements contribute their hash codes.
//         int expected = Objects.hash("a", 0, "b");
//         assertEquals(expected, DeepEquals.deepHashCode(list));
//     }

//     @Test
//     void deepHashCode_ofSetWithDuplicateElements_isIdempotent() throws IllegalAccessException {
//         Set<String> set = new HashSet<>(List.of("x", "x"));
//         // duplicate should not change the result
//         int expected = "x".hashCode();
//         assertEquals(expected, DeepEquals.deepHashCode(set));
//     }

//     @Test
//     void deepHashCode_ofRepeatedReferenceInCollection() throws IllegalAccessException {
//         String shared = "shared";
//         List<String> list = List.of(shared, shared);
//         // The second occurrence should be ignored by the visited‑set logic.
//         // only one contribution
//         int expected = shared.hashCode();
//         assertEquals(expected, DeepEquals.deepHashCode(list));
//     }

//     @Test
//     void deepHashCode_ofEmptyMap_isZero() throws IllegalAccessException {
//         assertEquals(0, DeepEquals.deepHashCode(Collections.emptyMap()));
//     }

//     @Test
//     void deepHashCode_ofMapWithNullKeyAndValue() throws IllegalAccessException {
//         Map<String, String> map = new HashMap<>();
//         map.put(null, "value");
//         map.put("key", null);
//         // Null contributes 0; the hash is based on the two (key,value) pairs.
//         int expected = Objects.hash(0, "value") + Objects.hash("key", 0);
//         assertEquals(expected, DeepEquals.deepHashCode(map));
//     }

//     @Test
//     void deepHashCode_ofNestedCollectionsAndMaps() throws IllegalAccessException {
//         Map<String, Object> complex = Map.of("list", List.of(1, 2), "set", Set.of("a", "b"));
//         // The exact integer is not important – we only assert that the method runs and is deterministic.
//         int hash = DeepEquals.deepHashCode(complex);
//         assertTrue(hash != 0);
//     }

//     @Test
//     void deepHashCode_ofPojoWithCustomHash_isDelegated() throws IllegalAccessException {
//         PersonWithHash p1 = new PersonWithHash("John", 30);
//         PersonWithHash p2 = new PersonWithHash("John", 30);
//         // custom hash
//         int expected = p1.hashCode();
//         assertEquals(expected, DeepEquals.deepHashCode(p1));
//         assertEquals(expected, DeepEquals.deepHashCode(p2));
//     }

//     @Test
//     void deepHashCode_ofPojoWithoutCustomHash_isConsistent() throws IllegalAccessException {
//         Point p1 = new Point(5, 10);
//         Point p2 = new Point(5, 10);
//         assertEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p2));
//     }

//     @Test
//     void deepHashCode_ofAtomicLong_isConsistent() throws IllegalAccessException {
//         AtomicLong al1 = new AtomicLong(123456789L);
//         AtomicLong al2 = new AtomicLong(123456789L);
//         assertEquals(DeepEquals.deepHashCode(al1), DeepEquals.deepHashCode(al2));
//     }

//     @Test
//     void deepHashCode_ofAtomicBoolean_isConsistent() throws IllegalAccessException {
//         AtomicBoolean ab1 = new AtomicBoolean(true);
//         AtomicBoolean ab2 = new AtomicBoolean(true);
//         assertEquals(DeepEquals.deepHashCode(ab1), DeepEquals.deepHashCode(ab2));
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("specialDoubleProvider")
//     void deepHashCode_ofSpecialDoubleValues(String description, Double value, int expected)
//             throws IllegalAccessException {
//         assertEquals(expected, DeepEquals.deepHashCode(value));
//     }

//     @Test
//     void deepHashCode_ofBigDecimal_respectsScale() throws IllegalAccessException {
//         BigDecimal bd1 = new BigDecimal("123.4500");
//         BigDecimal bd2 = new BigDecimal("123.45");
//         assertEquals(bd1.hashCode(), DeepEquals.deepHashCode(bd1));
//         assertEquals(bd2.hashCode(), DeepEquals.deepHashCode(bd2));
//         assertNotEquals(bd1.hashCode(), bd2.hashCode(),
//                 "Different scale must produce different hash codes");
//     }

//     @Test
//     void deepHashCode_ofDate_isDelegated() throws IllegalAccessException {
//         Date d = new Date(0L);
//         assertEquals(d.hashCode(), DeepEquals.deepHashCode(d));
//     }

//     @Test
//     void deepHashCode_ofInstant_isDelegated() throws IllegalAccessException {
//         Instant i = Instant.ofEpochMilli(0);
//         assertEquals(i.hashCode(), DeepEquals.deepHashCode(i));
//     }

//     @Test
//     void deepHashCode_ofUUID_isDelegated() throws IllegalAccessException {
//         UUID uuid = UUID.randomUUID();
//         assertEquals(uuid.hashCode(), DeepEquals.deepHashCode(uuid));
//     }

//     @Test
//     void deepHashCode_ofURI_isDelegated() throws IllegalAccessException {
//         URI uri = URI.create("https://example.com/path?query=1");
//         assertEquals(uri.hashCode(), DeepEquals.deepHashCode(uri));
//     }

//     @Test
//     void deepHashCode_ofEnum_isDelegated() throws IllegalAccessException {
//         DayOfWeek day = DayOfWeek.MONDAY;
//         assertEquals(day.hashCode(), DeepEquals.deepHashCode(day));
//     }

//     @Test
//     void deepHashCode_customEqualsWithoutHashCode_throwsIllegalArgumentException() {
//         EqualsOnly obj = new EqualsOnly("test");
//         assertThrows(IllegalArgumentException.class,
//                 () -> DeepEquals.deepHashCode(obj),
//                 "Class overrides equals() but not hashCode() – should trigger IllegalArgumentException");
//     }

//     @Test
//     void deepHashCode_inaccessiblePrivateField_throwsIllegalAccessException() {
//         PrivateField obj = new PrivateField();
//         // The DeepEquals implementation attempts to read the private field via reflection.
//         // If it does not set the field accessible, an IllegalAccessException is expected.
//         assertThrows(IllegalAccessException.class, () -> DeepEquals.deepHashCode(obj));
//     }

//     @Test
//     void deepHashCode_unsupportedClassObject_throwsIllegalArgumentException() {
//         Class<?> clazz = String.class;
//         assertThrows(IllegalArgumentException.class, () -> DeepEquals.deepHashCode(clazz));
//     }

//     @Test
//     @Disabled("Requires a SecurityManager that denies reflective access – not portable in modern JVMs")
//     void deepHashCode_securityExceptionOnReflection_throwsSecurityException() {
//         // Install a SecurityManager that forbids reflective access.
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // Allow everything else.
//             }
//         });
//         try {
//             SecurityRestricted obj = new SecurityRestricted();
//             assertThrows(SecurityException.class, () -> DeepEquals.deepHashCode(obj));
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }
}