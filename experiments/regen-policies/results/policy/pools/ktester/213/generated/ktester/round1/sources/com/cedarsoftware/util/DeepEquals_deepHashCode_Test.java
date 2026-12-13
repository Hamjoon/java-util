import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URL;
import java.security.Permission;
import java.time.DayOfWeek;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DeepEquals_deepHashCode_Test {

    /**
     * Simple POJO – does NOT override hashCode().
     */
    static class SimplePojo {

        int i;

        String s;

        SimplePojo(int i, String s) {
            this.i = i;
            this.s = s;
        }
    }

    /**
     * POJO that overrides hashCode().
     */
    static class CustomHashPojo {

        int i;

        String s;

        CustomHashPojo(int i, String s) {
            this.i = i;
            this.s = s;
        }

        @Override
        public int hashCode() {
            return Objects.hash(i, s);
        }
    }

    /**
     * Iterable that throws a RuntimeException from iterator().next().
     */
    static class FaultyIterable implements Iterable<Object> {

        @Override
        public Iterator<Object> iterator() {
            return new Iterator<Object>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public Object next() {
                    throw new RuntimeException("Faulty iterator");
                }
            };
        }
    }

    /**
     * POJO with a private field – used to test SecurityException handling.
     */
    static class PrivateFieldPojo {

        private final int value;

        PrivateFieldPojo(int value) {
            this.value = value;
        }
    }

    /**
     * Simple node class used to create circular object graphs.
     */
    private static class Node {

        String name;

        Node next;

        Node(String name) {
            this.name = name;
        }

        void link(Node other) {
            this.next = other;
        }
    }

    /**
     * Helper classes used by the parameterised tests.
     */
    static class DeepEqualsTestHelper {

        /**
         * Simple POJO – does NOT override hashCode().
         */
        static class SimplePojo {

            int i;

            String s;

            SimplePojo(int i, String s) {
                this.i = i;
                this.s = s;
            }
        }

        /**
         * POJO that overrides hashCode().
         */
        static class CustomHashPojo {

            int i;

            String s;

            CustomHashPojo(int i, String s) {
                this.i = i;
                this.s = s;
            }

            @Override
            public int hashCode() {
                return Objects.hash(i, s);
            }
        }

        /**
         * POJO whose hashCode() throws an exception.
         */
        static class FaultyHashPojo {

            @Override
            public int hashCode() {
                throw new IllegalStateException("Faulty hashCode");
            }
        }

        /**
         * Iterable that throws a RuntimeException from iterator().next().
         */
        static class FaultyIterable implements Iterable<Object> {

            @Override
            public Iterator<Object> iterator() {
                return new Iterator<Object>() {

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public Object next() {
                        throw new RuntimeException("Faulty iterator");
                    }
                };
            }
        }

        /**
         * Map that throws a RuntimeException from entrySet().
         */
        static class FaultyMap implements Map<Object, Object> {

            @Override
            public Set<Entry<Object, Object>> entrySet() {
                throw new RuntimeException("Faulty map");
            }

            // Minimal implementations for the remaining Map methods
            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public Object get(Object key) {
                return null;
            }

            @Override
            public Object put(Object key, Object value) {
                return null;
            }

            @Override
            public Object remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<?, ?> m) {
                // no‑op
            }

            @Override
            public void clear() {
                // no‑op
            }

            @Override
            public Set<Object> keySet() {
                return Collections.emptySet();
            }

            @Override
            public Collection<Object> values() {
                return Collections.emptyList();
            }
        }

        /**
         * POJO with a private field – used to test SecurityException handling.
         */
        static class PrivateFieldPojo {

            private final int value;

            PrivateFieldPojo(int value) {
                this.value = value;
            }
        }
    }

    /**
     * Simple POJO – does NOT override hashCode().
     */
//     static class SimplePojo {

        int i;

        String s;

        SimplePojo(int i, String s) {
            this.i = i;
            this.s = s;
        }
    }

    /**
     * POJO that overrides hashCode().
     */
//     static class CustomHashPojo {

        int i;

        String s;

        CustomHashPojo(int i, String s) {
            this.i = i;
            this.s = s;
        }

        @Override
        public int hashCode() {
            return Objects.hash(i, s);
        }
    }

    /**
     * POJO whose hashCode() throws an exception.
     */
    static class FaultyHashPojo {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Faulty hashCode");
        }
    }

    /**
     * Iterable that throws a RuntimeException from iterator().next().
     */
//     static class FaultyIterable implements Iterable<Object> {

        @Override
        public Iterator<Object> iterator() {
            return new Iterator<Object>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public Object next() {
                    throw new RuntimeException("Faulty iterator");
                }
            };
        }
    }

    /**
     * Map that throws a RuntimeException from entrySet().
     */
    static class FaultyMap implements Map<Object, Object> {

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            throw new RuntimeException("Faulty map");
        }

        // Minimal implementations for the remaining Map methods
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public Object get(Object key) {
            return null;
        }

        @Override
        public Object put(Object key, Object value) {
            return null;
        }

        @Override
        public Object remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<?, ?> m) {
            // no‑op
        }

        @Override
        public void clear() {
            // no‑op
        }

        @Override
        public Set<Object> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<Object> values() {
            return Collections.emptyList();
        }
    }

    /**
     * POJO with a private field – used to test SecurityException handling.
     */
//     static class PrivateFieldPojo {

        private final int value;

        PrivateFieldPojo(int value) {
            this.value = value;
        }
    }

    /**
     * Simple POJO – does NOT override hashCode().
     */
//     static class SimplePojo {

        int i;

        String s;

        SimplePojo(int i, String s) {
            this.i = i;
            this.s = s;
        }
    }

    /**
     * POJO that overrides hashCode().
     */
//     static class CustomHashPojo {

        int i;

        String s;

        CustomHashPojo(int i, String s) {
            this.i = i;
            this.s = s;
        }

        @Override
        public int hashCode() {
            return Objects.hash(i, s);
        }
    }

    /**
     * POJO whose hashCode() throws an exception.
     */
//     static class FaultyHashPojo {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Faulty hashCode");
        }
    }

    /**
     * Iterable that throws a RuntimeException from iterator().next().
     */
//     static class FaultyIterable implements Iterable<Object> {

        @Override
        public Iterator<Object> iterator() {
            return new Iterator<Object>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public Object next() {
                    throw new RuntimeException("Faulty iterator");
                }
            };
        }
    }

    /**
     * Map that throws a RuntimeException from entrySet().
     */
//     static class FaultyMap implements Map<Object, Object> {

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            throw new RuntimeException("Faulty map");
        }

        // Minimal implementations for the remaining Map methods
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public Object get(Object key) {
            return null;
        }

        @Override
        public Object put(Object key, Object value) {
            return null;
        }

        @Override
        public Object remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<?, ?> m) {
            // no‑op
        }

        @Override
        public void clear() {
            // no‑op
        }

        @Override
        public Set<Object> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<Object> values() {
            return Collections.emptyList();
        }
    }

    /**
     * POJO with a private field – used to test SecurityException handling.
     */
//     static class PrivateFieldPojo {

        private final int value;

        PrivateFieldPojo(int value) {
            this.value = value;
        }
    }

    /**
     * POJO with a private field – used to test SecurityException handling.
     */
    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of((Object) null));
    }

    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(42), Objects.hashCode(Integer.valueOf(42))), Arguments.of(Boolean.TRUE, Objects.hashCode(Boolean.TRUE)));
    }

    static Stream<Arguments> stringAndNumberProvider() {
        return Stream.of(Arguments.of("123", Objects.hashCode("123")), Arguments.of(new BigDecimal("123.00"), Objects.hashCode(new BigDecimal("123.00"))));
    }

//     static Stream<Arguments> primitiveArrayProvider() {
//         return Stream.of(Arguments.of((Object) (new int[] { 1, 2, 3 }), Arrays.deepHashCode(new int[] { 1, 2, 3 })), Arguments.of((Object) (new String[] { "a", "b", "c" }), Arrays.deepHashCode(new String[] { "a", "b", "c" })), Arguments.of((Object) (new Object[] { null, Integer.valueOf(5), "x" }), Arrays.deepHashCode(new Object[] { null, Integer.valueOf(5), "x" })));
//     }

    static Stream<Arguments> multiDimArrayProvider() {
        return Stream.of(Arguments.of((Object) (new int[][] { new int[] { 1, 2 }, new int[] { 3, 4 } }), Arrays.deepHashCode(new int[][] { new int[] { 1, 2 }, new int[] { 3, 4 } })), Arguments.of((Object) (new String[][] { new String[] { "a", "b" }, new String[] { "c" } }), Arrays.deepHashCode(new String[][] { new String[] { "a", "b" }, new String[] { "c" } })));
    }

    static Stream<Arguments> listProvider() {
        return Stream.of(Arguments.of(Arrays.asList(1, 2, 3), Objects.hash(1, 2, 3)), Arguments.of(new LinkedList<>(), 0));
    }

    static Stream<Arguments> setProvider() {
        Set<String> setA = new HashSet<>(Arrays.asList("x", "y"));
        Set<String> setB = new LinkedHashSet<>(Arrays.asList("y", "x"));
        return Stream.of(Arguments.of(setA, setB));
    }

    static Stream<Arguments> mapProvider() {
        Map<String, Object> mapA = new LinkedHashMap<>();
        mapA.put("k", "v");
        Map<String, Object> mapB = new HashMap<>();
        mapB.put("b", 2);
        mapB.put("a", 1);
        Map<String, Object> mapC = new LinkedHashMap<>();
        mapC.put("a", 1);
        mapC.put("b", 2);
        return Stream.of(Arguments.of(mapA, mapA), Arguments.of(mapB, mapC));
    }

    static Stream<Arguments> customObjectProvider() {
        return Stream.of(Arguments.of(new DeepEqualsTestHelper.SimplePojo(5, "test"), Objects.hash(5, "test")), Arguments.of(new DeepEqualsTestHelper.CustomHashPojo(10, "abc"), new DeepEqualsTestHelper.CustomHashPojo(10, "abc").hashCode()));
    }

    static Stream<Arguments> cyclicGraphProvider() {
        Node a1 = new Node("A");
        Node b1 = new Node("B");
        a1.link(b1);
        b1.link(a1);
        Node a2 = new Node("A");
        Node b2 = new Node("B");
        a2.link(b2);
        b2.link(a2);
        return Stream.of(Arguments.of(a1, a2));
    }

    static Stream<Arguments> enumProvider() {
        return Stream.of(Arguments.of(DayOfWeek.MONDAY, Objects.hashCode(DayOfWeek.MONDAY)));
    }

    static Stream<Arguments> dateProvider() {
        Date date = new Date(1630454400000L);
        return Stream.of(Arguments.of(date, Objects.hashCode(date)));
    }

    static Stream<Arguments> uuidProvider() {
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        return Stream.of(Arguments.of(uuid, Objects.hashCode(uuid)));
    }

    static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(7), Objects.hashCode(new AtomicInteger(7))), Arguments.of(new AtomicBoolean(true), Objects.hashCode(new AtomicBoolean(true))));
    }

    static Stream<Arguments> uriUrlProvider() {
        return Stream.of(Arguments.of(URI.create("https://example.com/path?query=1"), Objects.hashCode(URI.create("https://example.com/path?query=1"))), Arguments.of(url("https://example.com"), Objects.hashCode(url("https://example.com"))));
    }

    static Stream<Arguments> dequeProvider() {
        Deque<Integer> deque = new ArrayDeque<>(Arrays.asList(1, 2, 3));
        return Stream.of(Arguments.of(deque, Objects.hash(1, 2, 3)));
    }

    static Stream<Arguments> faultyHashPojoProvider() {
        return Stream.of(Arguments.of(new DeepEqualsTestHelper.FaultyHashPojo()));
    }

    static Stream<Arguments> faultyArrayProvider() {
        DeepEqualsTestHelper.FaultyHashPojo[] arr = new DeepEqualsTestHelper.FaultyHashPojo[] { new DeepEqualsTestHelper.FaultyHashPojo(), new DeepEqualsTestHelper.FaultyHashPojo() };
        return Stream.of(Arguments.of(arr));
    }

    static Stream<Arguments> faultyIterableProvider() {
        return Stream.of(Arguments.of(new DeepEqualsTestHelper.FaultyIterable()));
    }

    static Stream<Arguments> faultyMapProvider() {
        return Stream.of(Arguments.of(new DeepEqualsTestHelper.FaultyMap()));
    }

    static Stream<Arguments> privateFieldPojoProvider() {
        return Stream.of(Arguments.of(new DeepEqualsTestHelper.PrivateFieldPojo(42)));
    }

    /* --------------------------------------------------------------------- */
    private static URL url(String spec) {
        try {
            return new URL(spec);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//     @Test
//     void testPrimitiveAndStringHashCodes() {
//         int intHash = DeepEquals.deepHashCode(42);
//         int longHash = DeepEquals.deepHashCode(42L);
//         int doubleHash = DeepEquals.deepHashCode(42.0);
//         int stringHash = DeepEquals.deepHashCode("Hello");
//         assertNotEquals(0, intHash);
//         assertNotEquals(0, longHash);
//         assertNotEquals(0, doubleHash);
//         assertNotEquals(0, stringHash);
//         assertEquals(intHash, DeepEquals.deepHashCode(Integer.valueOf(42)));
//         assertEquals(stringHash, DeepEquals.deepHashCode(new String("Hello")));
//     }

//     @Test
//     void testCollectionHashConsistency() {
//         List<Object> list1 = new ArrayList<>();
//         list1.add(1);
//         list1.add("two");
//         list1.add(Arrays.asList("nested", 3));
//         List<Object> list2 = new ArrayList<>();
//         list2.add(1);
//         list2.add("two");
//         list2.add(Arrays.asList("nested", 3));
//         int hash1 = DeepEquals.deepHashCode(list1);
//         int hash2 = DeepEquals.deepHashCode(list2);
//         assertEquals(hash1, hash2, "Identical collections must have identical deep hash codes");
//     }

//     @Test
//     void testMapHashConsistency() {
//         Map<String, Object> map1 = new LinkedHashMap<>();
//         map1.put("a", 1);
//         map1.put("b", "two");
//         map1.put("c", Arrays.asList(3, "four"));
//         Map<String, Object> map2 = new LinkedHashMap<>();
//         map2.put("a", 1);
//         map2.put("b", "two");
//         map2.put("c", Arrays.asList(3, "four"));
//         int hash1 = DeepEquals.deepHashCode(map1);
//         int hash2 = DeepEquals.deepHashCode(map2);
//         assertEquals(hash1, hash2, "Identical maps must have identical deep hash codes");
//     }

//     @Test
//     void testCircularReferenceHashDoesNotOverflow() {
//         Node nodeA1 = new Node("A");
//         Node nodeB1 = new Node("B");
//         nodeA1.link(nodeB1);
//         nodeB1.link(nodeA1);
//         Node nodeA2 = new Node("A");
//         Node nodeB2 = new Node("B");
//         nodeA2.link(nodeB2);
//         nodeB2.link(nodeA2);
//         int hash1 = DeepEquals.deepHashCode(nodeA1);
//         int hash2 = DeepEquals.deepHashCode(nodeA2);
//         assertEquals(hash1, hash2, "Structurally identical circular graphs must produce the same deep hash code");
//     }

//     @Test
//     void testDifferentObjectsYieldDifferentHashCodes() {
//         List<Integer> list1 = Arrays.asList(1, 2, 3);
//         List<Integer> list2 = Arrays.asList(1, 2, 4);
//         int hash1 = DeepEquals.deepHashCode(list1);
//         int hash2 = DeepEquals.deepHashCode(list2);
//         assertNotEquals(hash1, hash2, "Different collections should produce different deep hash codes");
//     }

//     @ParameterizedTest(name = "[{index}] Null input returns 0")
//     @MethodSource("nullInputProvider")
//     void testNullInput(Object input) {
//         assertEquals(0, DeepEquals.deepHashCode(input), "When the argument is null the method should return 0");
//     }

//     @ParameterizedTest(name = "[{index}] Primitive wrapper ''{0}''")
//     @MethodSource("primitiveWrapperProvider")
//     void testPrimitiveWrappers(Object input, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(input), "Primitive wrapper hash should delegate to Objects.hashCode");
//     }

//     @ParameterizedTest(name = "[{index}] String / Number ''{0}''")
//     @MethodSource("stringAndNumberProvider")
//     void testStringAndNumber(Object input, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(input), "String and BigDecimal should use their own hashCode implementations");
//     }

//     @ParameterizedTest(name = "[{index}] Array ''{0}''")
//     @MethodSource("primitiveArrayProvider")
//     void testArrays(Object array, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(array), "Arrays should be hashed via Arrays.deepHashCode (or equivalent)");
//     }

//     @ParameterizedTest(name = "[{index}] Multi‑dimensional array ''{0}''")
//     @MethodSource("multiDimArrayProvider")
//     void testMultiDimensionalArrays(Object array, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(array), "Nested arrays must be traversed recursively");
//     }

//     @ParameterizedTest(name = "[{index}] List ''{0}''")
//     @MethodSource("listProvider")
//     void testLists(List<?> list, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(list), "List hash must depend on order and element hashes");
//     }

//     @Test
//     void testSetHashOrderIndependence() {
//         Set<String> set1 = new HashSet<>(Arrays.asList("x", "y"));
//         Set<String> set2 = new LinkedHashSet<>(Arrays.asList("y", "x"));
//         int h1 = DeepEquals.deepHashCode(set1);
//         int h2 = DeepEquals.deepHashCode(set2);
//         assertEquals(h1, h2, "Sets with identical elements must produce the same hash irrespective of insertion order");
//     }

//     @ParameterizedTest(name = "[{index}] Map hash")
//     @MethodSource("mapProvider")
//     void testMaps(Map<String, Object> mapA, Map<String, Object> mapB) {
//         int hA = DeepEquals.deepHashCode(mapA);
//         int hB = DeepEquals.deepHashCode(mapB);
//         assertEquals(hA, hB, "Maps with identical entries must have identical deep hash codes");
//     }

//     @ParameterizedTest(name = "[{index}] Custom POJO ''{0}''")
//     @MethodSource("customObjectProvider")
//     void testCustomObjects(Object pojo, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(pojo), "Custom POJOs should either use field‑based hash or defer to overridden hashCode");
//     }

//     @ParameterizedTest(name = "[{index}] Cyclic graph")
//     @MethodSource("cyclicGraphProvider")
//     void testCyclicObjectGraph(Node a, Node aCopy) {
//         int h1 = DeepEquals.deepHashCode(a);
//         int h2 = DeepEquals.deepHashCode(aCopy);
//         assertEquals(h1, h2, "Cyclic graphs must be handled without StackOverflow and produce deterministic hashes");
//     }

//     @ParameterizedTest(name = "[{index}] Enum ''{0}''")
//     @MethodSource("enumProvider")
//     void testEnum(Object enumConstant, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(enumConstant), "Enum constants should be hashed using their default hashCode");
//     }

//     @ParameterizedTest(name = "[{index}] Date")
//     @MethodSource("dateProvider")
//     void testDate(Object date, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(date), "Date's hashCode should be used directly");
//     }

//     @ParameterizedTest(name = "[{index}] UUID")
//     @MethodSource("uuidProvider")
//     void testUUID(Object uuid, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(uuid), "UUID's built‑in hashCode should be returned");
//     }

//     @ParameterizedTest(name = "[{index}] Atomic types")
//     @MethodSource("atomicProvider")
//     void testAtomicTypes(Object atomic, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(atomic), "Atomic wrappers should be hashed based on their contained value");
//     }

//     @ParameterizedTest(name = "[{index}] URI / URL")
//     @MethodSource("uriUrlProvider")
//     void testUriUrl(Object obj, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(obj), "URI and URL should use their own hashCode implementations");
//     }

//     @ParameterizedTest(name = "[{index}] Deque")
//     @MethodSource("dequeProvider")
//     void testDeque(Object deque, int expected) {
//         assertEquals(expected, DeepEquals.deepHashCode(deque), "Deque should be hashed like an ordered collection");
//     }

//     @Test
//     void testFaultyHashPojoPropagation() {
//         DeepEqualsTestHelper.FaultyHashPojo pojo = new DeepEqualsTestHelper.FaultyHashPojo();
//         assertThrows(IllegalStateException.class, () -> DeepEquals.deepHashCode(pojo), "DeepHashCode must propagate exceptions from a faulty hashCode implementation");
//     }

//     @ParameterizedTest(name = "[{index}] Faulty array element")
//     @MethodSource("faultyArrayProvider")
//     void testFaultyArrayElement(Object array) {
//         assertThrows(IllegalStateException.class, () -> DeepEquals.deepHashCode(array), "Exception thrown by an element's hashCode must propagate");
//     }

//     @ParameterizedTest(name = "[{index}] Faulty iterable")
//     @MethodSource("faultyIterableProvider")
//     void testFaultyIterable(Object iterable) {
//         assertThrows(RuntimeException.class, () -> DeepEquals.deepHashCode(iterable), "RuntimeException from iterator.next() must propagate");
//     }

//     @ParameterizedTest(name = "[{index}] Faulty map")
//     @MethodSource("faultyMapProvider")
//     void testFaultyMap(Object map) {
//         assertThrows(RuntimeException.class, () -> DeepEquals.deepHashCode(map), "RuntimeException from map.entrySet().iterator() must propagate");
//     }

//     @Test
//     void testSecurityExceptionOnPrivateFieldAccess() {
//         SecurityManager original = System.getSecurityManager();
//         try {
//             System.setSecurityManager(new SecurityManager() {
// 
//                 @Override
//                 public void checkPermission(Permission perm) {
//                     // allow everything else
//                 }
// 
//                 @Override
//                 public void checkPermission(Permission perm, Object context) {
//                     // allow everything else
//                 }
// 
//                 // Do not use @Override here to avoid compilation issues on newer JDKs
//                 public void checkMemberAccess(Class<?> clazz, int which) {
//                     throw new SecurityException("Reflective access denied");
//                 }
//             });
//             DeepEqualsTestHelper.PrivateFieldPojo pojo = new DeepEqualsTestHelper.PrivateFieldPojo(42);
//             assertThrows(SecurityException.class, () -> DeepEquals.deepHashCode(pojo), "DeepHashCode should propagate SecurityException when field access is denied");
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }
}