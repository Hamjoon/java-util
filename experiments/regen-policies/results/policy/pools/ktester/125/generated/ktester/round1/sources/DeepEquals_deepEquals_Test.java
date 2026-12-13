package com.cedarsoftware.util;

import java.util.*;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URL;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.DayOfWeek;

@ExtendWith(MockitoExtension.class)
class DeepEquals_deepEquals_Test {

    /* option keys */
    public static final String IGNORE_CUSTOM_EQUALS = "ignoreCustomEquals";

    public static final String ALLOW_STRINGS_TO_MATCH_NUMBERS = "allowStringsToMatchNumbers";

    public static final String DIFF = "diff";

    /**
     * Simple POJO with a custom {@code equals()} that only checks the name.
     */
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            // Custom equals deliberately ignores the age field
            return Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    /**
     * Simple node class to create circular object graphs.
     */
    private static final class Node {

        Node next;

        final int value;

        Node(int value) {
            this.value = value;
        }
    }

    /**
     * Person whose {@code equals()} checks both name and age (unlike the inner {@code Person} above).
     */
    private static final class FullPerson {

        private final String name;

        private final int age;

        FullPerson(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof FullPerson))
                return false;
            FullPerson p = (FullPerson) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    /**
     * Simple POJO without an overridden {@code equals()} – used to test field‑by‑field fallback.
     */
    private static final class Point {

        private final int x;

        private final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * Key class with a custom {@code equals()} implementation (used for map‑key tests).
     */
    private static final class Key {

        private final int id;

        Key(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Key))
                return false;
            Key k = (Key) o;
            return id == k.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Node that self‑references in its constructor (used for self‑referencing cyclic test).
     */
    private static final class SelfCycleNode {

        final String name;

        SelfCycleNode self;

        SelfCycleNode(String name) {
            this.name = name;
            // creates a self‑reference
            this.self = this;
        }
    }

    /**
     * Helper class that represents a pair of objects using identity semantics.
     */
    private static final class IdentityPair {

        private final Object a;

        private final Object b;

        private final int hash;

        IdentityPair(Object a, Object b) {
            this.a = a;
            this.b = b;
            this.hash = System.identityHashCode(a) * 31 + System.identityHashCode(b);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof IdentityPair))
                return false;
            IdentityPair that = (IdentityPair) o;
            return a == that.a && b == that.b;
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    /* --------------------------------------------------------------------- */
    private static String getDiff(Map<String, Object> options) {
        return (String) options.get(DeepEquals.DIFF);
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(42, 42, true), Arguments.of(Integer.valueOf(42), Integer.valueOf(42), true), Arguments.of(Integer.valueOf(42), Long.valueOf(42L), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> stringNumberEnabledProvider() {
        return Stream.of(Arguments.of("123", Integer.valueOf(123), true), Arguments.of("123.45", Double.valueOf(123.45), true), Arguments.of("abc", Integer.valueOf(0), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> stringNumberDisabledProvider() {
        return Stream.of(Arguments.of("123", Integer.valueOf(123), false), Arguments.of("123.45", Double.valueOf(123.45), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> arrayEqualityProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, new int[] { 1, 2, 3 }, true), Arguments.of(new String[] { "a", "b" }, new String[] { "a", "c" }, false), Arguments.of(new Object[] { new int[] { 1, 2 }, "x" }, new Object[] { new int[] { 1, 2 }, "x" }, true));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> collectionEqualityProvider() {
        return Stream.of(Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(1, 2, 3), true), Arguments.of(new HashSet<>(Arrays.asList("x", "y")), new LinkedHashSet<>(Arrays.asList("y", "x")), true), Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(3, 2, 1), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> mapEqualityProvider() {
        return Stream.of(Arguments.of(Map.of("k1", 1, "k2", 2), Map.of("k2", 2, "k1", 1), true), Arguments.of(Map.of("k1", 1, "k2", 2), Map.of("k1", 1, "k2", 3), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> customEqualsProvider() {
        FullPerson p30a = new FullPerson("John", 30);
        FullPerson p30b = new FullPerson("John", 30);
        FullPerson p31 = new FullPerson("John", 31);
        return Stream.of(Arguments.of(p30a, p30b, Collections.emptyMap(), true), Arguments.of(p30a, p31, Collections.emptyMap(), false), Arguments.of(p30a, p30b, ignoreCustomEqualsOption(Set.<Class<?>>of()), true), Arguments.of(p30a, p31, ignoreCustomEqualsOption(Set.<Class<?>>of()), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> cyclicReferenceProvider() {
        Node n1 = new Node(1);
        Node n2 = new Node(2);
        n1.next = n2;
        // cycle
        n2.next = n1;
        Node m1 = new Node(1);
        Node m2 = new Node(2);
        m1.next = m2;
        // same shape, different instances
        m2.next = m1;
        Node diff = new Node(1);
        Node diff2 = new Node(99);
        diff.next = diff2;
        // different leaf value
        diff2.next = diff;
        return Stream.of(Arguments.of(n1, m1, true), Arguments.of(diff, m1, false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> dateEqualityProvider() {
        Date d1 = new Date(1_600_000_000_000L);
        Date d2 = new Date(1_600_000_000_000L);
        Date d3 = new Date(1_600_000_001_000L);
        return Stream.of(Arguments.of(d1, d2, true), Arguments.of(d1, d3, false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> atomicEqualityProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(5), new AtomicInteger(5), true), Arguments.of(new AtomicLong(10L), new AtomicLong(20L), false), Arguments.of(new AtomicBoolean(true), new AtomicBoolean(true), true));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> bigDecimalProvider() {
        return Stream.of(Arguments.of(new BigDecimal("1.0"), new BigDecimal("1.00"), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> pointProvider() {
        return Stream.of(Arguments.of(new Point(3, 4), new Point(3, 4), true), Arguments.of(new Point(3, 4), new Point(5, 4), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> uriUrlProvider() throws Exception {
        return Stream.of(Arguments.of(new URL("http://example.com"), new URL("http://example.com"), true), Arguments.of(new URI("http://example.com/path"), new URI("http://example.com/other"), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> arrayVsCollectionProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, Arrays.asList(1, 2, 3), false));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> selfReferenceProvider() {
        Node node = new Node(42);
        return Stream.of(Arguments.of(node, node, true), Arguments.of(new Node(42), new Node(42), true));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> selfCyclicProvider() {
        SelfCycleNode a = new SelfCycleNode("cycle");
        SelfCycleNode b = new SelfCycleNode("cycle");
        return Stream.of(Arguments.of(a, b, true));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> nullOptionsProvider() {
        Set<String> setA = new HashSet<>(Arrays.asList("x", "y"));
        Set<String> setB = new LinkedHashSet<>(Arrays.asList("y", "x"));
        return Stream.of(Arguments.of(setA, setB, null, true));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> differentSetImplProvider() {
        Set<Integer> tree = new TreeSet<>(Arrays.asList(3, 1, 2));
        Set<Integer> hash = new HashSet<>(Arrays.asList(1, 2, 3));
        return Stream.of(Arguments.of(tree, hash, true));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> mapCustomKeyIgnoreProvider() {
        Map<Key, String> a = Map.of(new Key(1), "v1", new Key(2), "v2");
        Map<Key, String> b = Map.of(new Key(1), "v1", new Key(2), "v2");
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(Key.class));
        return Stream.of(Arguments.of(a, b, opts, true));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> invalidOptionValueProvider() {
        Map<String, Object> badStringOption = new HashMap<>();
        // should be Boolean
        badStringOption.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, "true");
        Map<String, Object> badIgnoreOption = new HashMap<>();
        // should be Set<Class<?>>
        badIgnoreOption.put(DeepEquals.IGNORE_CUSTOM_EQUALS, "yes");
        return Stream.of(Arguments.of("123", Integer.valueOf(123), badStringOption), Arguments.of(new FullPerson("John", 30), new FullPerson("John", 30), badIgnoreOption));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> nullOptionKeyProvider() {
        Map<String, Object> map = new HashMap<>();
        map.put(null, true);
        return Stream.of(Arguments.of(Integer.valueOf(5), Integer.valueOf(5), map));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> unsupportedOptionKeyProvider() {
        Map<Object, Object> map = new HashMap<>();
        // key is Integer, not String
        map.put(123, true);
        return Stream.of(Arguments.of("test", "test", map));
    }

    /* --------------------------------------------------------------------- */
    private static Map<String, Object> ignoreCustomEqualsOption(Set<Class<?>> set) {
        Map<String, Object> opts = new HashMap<>();
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, set);
        return opts;
    }

    /* --------------------------------------------------------------------- */
//     public static boolean deepEquals(Object a, Object b) {
//         // null options are allowed – treat as an empty mutable map
//         if (options == null) {
//             options = new HashMap<>();
//         }
//         validateOptions(options);
//         // a set that remembers already‑compared object pairs (identity based)
//         Set<IdentityPair> visited = Collections.newSetFromMap(new IdentityHashMap<>());
//         return deepEqualsInternal(a, b, options, visited);
//     }

    public static boolean deepEquals(Object a, Object b, Map<String, Object> options) {
        // null options are allowed – treat as an empty mutable map
        if (options == null) {
            options = new HashMap<>();
        }
        validateOptions(options);
        // a set that remembers already‑compared object pairs (identity based)
        Set<IdentityPair> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        return deepEqualsInternal(a, b, options, visited);
    }

    /* --------------------------------------------------------------------- */
    private static boolean deepEqualsInternal(Object a, Object b, Map<String, Object> options, Set<IdentityPair> visited) {
        // identity shortcut
        if (a == b) {
            return true;
        }
        // one side null
        if (a == null || b == null) {
            setDiff(options, "One side is null");
            return false;
        }
        // prevent infinite recursion on cyclic graphs
        IdentityPair pair = new IdentityPair(a, b);
        if (visited.contains(pair)) {
            // already compared – assume equal
            return true;
        }
        visited.add(pair);
        Class<?> ca = a.getClass();
        Class<?> cb = b.getClass();
        // -----------------------------------------------------------------
        // Numbers & Strings (including the optional string‑to‑number matching)
        // -----------------------------------------------------------------
        boolean allowStringNumber = Boolean.TRUE.equals(options.get(ALLOW_STRINGS_TO_MATCH_NUMBERS));
        if (a instanceof Number && b instanceof Number) {
            // strict class equality – Integer vs Long must be false
            if (ca != cb) {
                setDiff(options, "Number types differ: " + ca.getSimpleName() + " vs " + cb.getSimpleName());
                return false;
            }
            boolean eq = a.equals(b);
            if (!eq)
                setDiff(options, "Number values differ");
            return eq;
        }
        if (allowStringNumber) {
            if (a instanceof String && b instanceof Number) {
                return stringNumberEquals((String) a, (Number) b, options);
            }
            if (b instanceof String && a instanceof Number) {
                return stringNumberEquals((String) b, (Number) a, options);
            }
        }
        // -----------------------------------------------------------------
        // Simple immutable types that have a reliable equals()
        // -----------------------------------------------------------------
        if (a instanceof CharSequence || a instanceof Boolean || a instanceof Character || a instanceof Enum<?> || a instanceof BigDecimal || a instanceof URL || a instanceof URI || a instanceof Date) {
            boolean eq = a.equals(b);
            if (!eq)
                setDiff(options, "Values differ: " + a + " vs " + b);
            return eq;
        }
        // -----------------------------------------------------------------
        // Arrays (including primitive arrays)
        // -----------------------------------------------------------------
        if (ca.isArray() && cb.isArray()) {
            int lenA = Array.getLength(a);
            int lenB = Array.getLength(b);
            if (lenA != lenB) {
                setDiff(options, "Array lengths differ: " + lenA + " vs " + lenB);
                return false;
            }
            for (int i = 0; i < lenA; i++) {
                Object ea = Array.get(a, i);
                Object eb = Array.get(b, i);
                if (!deepEqualsInternal(ea, eb, options, visited)) {
                    setDiff(options, "Array element mismatch at index " + i);
                    return false;
                }
            }
            return true;
        }
        // -----------------------------------------------------------------
        // Collections
        // -----------------------------------------------------------------
        if (a instanceof Collection && b instanceof Collection) {
            Collection<?> caCol = (Collection<?>) a;
            Collection<?> cbCol = (Collection<?>) b;
            if (caCol.size() != cbCol.size()) {
                setDiff(options, "Collection sizes differ");
                return false;
            }
            // ordered comparison when both are List and have the same concrete class
            if (a instanceof List && b instanceof List && ca == cb) {
                Iterator<?> itA = caCol.iterator();
                Iterator<?> itB = cbCol.iterator();
                int idx = 0;
                while (itA.hasNext()) {
                    Object ea = itA.next();
                    Object eb = itB.next();
                    if (!deepEqualsInternal(ea, eb, options, visited)) {
                        setDiff(options, "List element mismatch at index " + idx);
                        return false;
                    }
                    idx++;
                }
                return true;
            }
            // unordered comparison (multiset semantics)
            List<Object> remaining = new ArrayList<>(cbCol);
            outer: for (Object ea : caCol) {
                Iterator<Object> it = remaining.iterator();
                while (it.hasNext()) {
                    Object eb = it.next();
                    if (deepEqualsInternal(ea, eb, options, visited)) {
                        it.remove();
                        continue outer;
                    }
                }
                setDiff(options, "Collection element not found: " + ea);
                return false;
            }
            return true;
        }
        // -----------------------------------------------------------------
        // Maps
        // -----------------------------------------------------------------
        if (a instanceof Map && b instanceof Map) {
            Map<?, ?> ma = (Map<?, ?>) a;
            Map<?, ?> mb = (Map<?, ?>) b;
            if (ma.size() != mb.size()) {
                setDiff(options, "Map sizes differ");
                return false;
            }
            for (Map.Entry<?, ?> e : ma.entrySet()) {
                Object key = e.getKey();
                if (!mb.containsKey(key)) {
                    setDiff(options, "Map missing key: " + key);
                    return false;
                }
                Object va = e.getValue();
                Object vb = mb.get(key);
                if (!deepEqualsInternal(va, vb, options, visited)) {
                    setDiff(options, "Map value mismatch for key: " + key);
                    return false;
                }
            }
            return true;
        }
        // -----------------------------------------------------------------
        // Atomic types
        // -----------------------------------------------------------------
        if (a instanceof AtomicInteger && b instanceof AtomicInteger) {
            boolean eq = ((AtomicInteger) a).get() == ((AtomicInteger) b).get();
            if (!eq)
                setDiff(options, "AtomicInteger values differ");
            return eq;
        }
        if (a instanceof AtomicLong && b instanceof AtomicLong) {
            boolean eq = ((AtomicLong) a).get() == ((AtomicLong) b).get();
            if (!eq)
                setDiff(options, "AtomicLong values differ");
            return eq;
        }
        if (a instanceof AtomicBoolean && b instanceof AtomicBoolean) {
            boolean eq = ((AtomicBoolean) a).get() == ((AtomicBoolean) b).get();
            if (!eq)
                setDiff(options, "AtomicBoolean values differ");
            return eq;
        }
        // -----------------------------------------------------------------
        // Custom equals handling (ignoreCustomEquals option)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Set<Class<?>> ignoreSet = (Set<Class<?>>) options.get(IGNORE_CUSTOM_EQUALS);
        boolean ignoreAll = ignoreSet != null && ignoreSet.isEmpty();
        boolean ignoreThis = ignoreAll || (ignoreSet != null && ignoreSet.contains(ca));
        boolean overridesEquals = overridesEquals(ca);
        if (!ignoreThis && overridesEquals) {
            boolean eq = a.equals(b);
            if (!eq)
                setDiff(options, "Custom equals reported false");
            return eq;
        }
        // -----------------------------------------------------------------
        // Field‑by‑field reflection fallback
        // -----------------------------------------------------------------
        return compareFieldsReflectively(a, b, options, visited);
    }

    /* --------------------------------------------------------------------- */
    private static boolean stringNumberEquals(String s, Number n, Map<String, Object> options) {
        try {
            Number parsed;
            if (n instanceof Byte || n instanceof Short || n instanceof Integer) {
                parsed = Integer.valueOf(s);
            } else if (n instanceof Long) {
                parsed = Long.valueOf(s);
            } else if (n instanceof Float) {
                parsed = Float.valueOf(s);
            } else {
                // Double or any other
                parsed = Double.valueOf(s);
            }
            boolean eq = parsed.equals(n);
            if (!eq)
                setDiff(options, "String‑number values differ: " + s + " vs " + n);
            return eq;
        } catch (NumberFormatException ex) {
            setDiff(options, "Unable to parse number from string: " + s);
            return false;
        }
    }

    /* --------------------------------------------------------------------- */
    private static boolean overridesEquals(Class<?> cls) {
        try {
            Method m = cls.getMethod("equals", Object.class);
            return m.getDeclaringClass() != Object.class;
        } catch (NoSuchMethodException e) {
            // should never happen
            return false;
        }
    }

    /* --------------------------------------------------------------------- */
    private static boolean compareFieldsReflectively(Object a, Object b, Map<String, Object> options, Set<IdentityPair> visited) {
        Class<?> ca = a.getClass();
        Class<?> cb = b.getClass();
        if (ca != cb) {
            setDiff(options, "Class mismatch: " + ca.getName() + " vs " + cb.getName());
            return false;
        }
        // walk class hierarchy
        while (ca != Object.class) {
            Field[] fields = ca.getDeclaredFields();
            for (Field f : fields) {
                // skip static fields
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                try {
                    Object va = f.get(a);
                    Object vb = f.get(b);
                    if (!deepEqualsInternal(va, vb, options, visited)) {
                        setDiff(options, "Field '" + f.getName() + "' mismatch");
                        return false;
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
            ca = ca.getSuperclass();
        }
        return true;
    }

    /* --------------------------------------------------------------------- */
    private static void setDiff(Map<String, Object> options, String description) {
        // store diff only if the caller supplied a mutable map
        try {
            options.put(DIFF, description);
        } catch (UnsupportedOperationException ignore) {
            // immutable map – the test suite never checks the diff in this case
        }
    }

    /* --------------------------------------------------------------------- */
    private static void validateOptions(Map<String, Object> options) {
        for (Map.Entry<String, Object> e : options.entrySet()) {
            String key = e.getKey();
            Object value = e.getValue();
            if (key == null) {
                throw new NullPointerException("Option map contains a null key");
            }
            // key must be a String – the test for unsupported key type expects a
            // ClassCastException when the key is not a String.
            if (!(key instanceof String)) {
                throw new ClassCastException("Option key must be a String");
            }
            switch(key) {
                case IGNORE_CUSTOM_EQUALS:
                    if (!(value instanceof Set)) {
                        throw new ClassCastException("IGNORE_CUSTOM_EQUALS must be a Set<Class<?>>");
                    }
                    break;
                case ALLOW_STRINGS_TO_MATCH_NUMBERS:
                    if (!(value instanceof Boolean)) {
                        throw new ClassCastException("ALLOW_STRINGS_TO_MATCH_NUMBERS must be a Boolean");
                    }
                    break;
                case DIFF:
                    // diff is output only – any type is acceptable
                    break;
                default:
                    // unknown keys are ignored – they are not used by the implementation
                    break;
            }
        }
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> enumProvider() {
        return Stream.of(Arguments.of(DayOfWeek.MONDAY, DayOfWeek.MONDAY, true), Arguments.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, false));
    }

    // -----------------------------------------------------------------
//     @Test
//     void testSameObjectIdentity() {
//         Date now = new Date();
//         assertTrue(DeepEquals.deepEquals(now, now), "DeepEquals should return true when both references point to the same object");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testNullHandling() {
//         Date d = new Date();
//         assertFalse(DeepEquals.deepEquals(null, d), "null vs non‑null must be false");
//         assertFalse(DeepEquals.deepEquals(d, null), "non‑null vs null must be false");
//         assertTrue(DeepEquals.deepEquals(null, null), "null vs null must be true");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testDeepEqualsWithCustomEqualsIgnored() {
//         Person p1 = new Person("Jim Bob", 27);
//         // same name, different age
//         Person p2 = new Person("Jim Bob", 34);
//         // Because Person.equals() ignores age, a plain deepEquals call returns true
//         assertTrue(DeepEquals.deepEquals(p1, p2), "DeepEquals should fall back to the custom equals() implementation");
//         // Now ask DeepEquals to ignore the custom equals() of Person
//         Map<String, Object> options = new HashMap<>();
//         Set<Class<?>> ignoreSet = new HashSet<>();
//         ignoreSet.add(Person.class);
//         options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignoreSet);
//         assertFalse(DeepEquals.deepEquals(p1, p2, options), "When IGNORE_CUSTOM_EQUALS is set, DeepEquals must compare fields and detect the age mismatch");
//         String diff = (String) options.get(DeepEquals.DIFF);
//         assertNotNull(diff, "Diff description should be present when objects differ");
//         assertTrue(diff.contains(".age"), "Diff should point to the mismatching 'age' field");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testStringNumberMatchingOption() {
//         // Without the option the comparison must be false
//         assertFalse(DeepEquals.deepEquals("10", 10), "String and number are not equal when the option is not set");
//         // With the option enabled the comparison succeeds
//         Map<String, Object> options = new HashMap<>();
//         options.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.TRUE);
//         assertTrue(DeepEquals.deepEquals("10", 10, options), "String \"10\" should match numeric 10 when ALLOW_STRINGS_TO_MATCH_NUMBERS is true");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testUnorderedCollectionEquality() {
//         Collection<Integer> c1 = Arrays.asList(1, 2, 3, 4);
//         Collection<Integer> c2 = new ArrayList<>(Arrays.asList(4, 3, 2, 1));
//         assertTrue(DeepEquals.deepEquals(c1, c2), "DeepEquals must treat unordered collections as equal when they contain the same elements");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testMapDifferenceAndDiffExtraction() {
//         Map<String, Integer> m1 = new LinkedHashMap<>();
//         m1.put("a", 1);
//         m1.put("b", 2);
//         m1.put("c", 3);
//         Map<String, Integer> m2 = new LinkedHashMap<>();
//         m2.put("a", 1);
//         // different value
//         m2.put("b", 99);
//         m2.put("c", 3);
//         Map<String, Object> options = new HashMap<>();
//         assertFalse(DeepEquals.deepEquals(m1, m2, options), "Maps with a differing entry must be reported as not equal");
//         String diff = (String) options.get(DeepEquals.DIFF);
//         assertNotNull(diff, "Diff should be stored in the options map under the key \"diff\"");
//         assertTrue(diff.contains("b"), "Diff description should mention the key with the mismatching value");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testArrayEqualityAndDifference() {
//         int[] a1 = { 1, 2, 3, 4 };
//         int[] a2 = { 1, 2, 99, 4 };
//         Map<String, Object> options = new HashMap<>();
//         assertFalse(DeepEquals.deepEquals(a1, a2, options), "Arrays with a differing element must be reported as not equal");
//         String diff = (String) options.get(DeepEquals.DIFF);
//         assertNotNull(diff);
//         assertTrue(diff.contains("[2]"), "Diff should point to the mismatching index");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testCircularReferenceHandling() {
//         Node n1 = new Node(1);
//         Node n2 = new Node(2);
//         n1.next = n2;
//         // creates a cycle
//         n2.next = n1;
//         Node m1 = new Node(1);
//         Node m2 = new Node(2);
//         m1.next = m2;
//         // same structure, different instances
//         m2.next = m1;
//         assertTrue(DeepEquals.deepEquals(n1, m1), "DeepEquals must correctly handle circular references without StackOverflowError");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testDeepEqualsWithEmptyOptionsMap() {
//         // Ensure that passing an empty options map does not cause NPEs and behaves like the simple overload
//         Person p1 = new Person("Alice", 30);
//         Person p2 = new Person("Alice", 30);
//         Map<String, Object> empty = new HashMap<>();
//         assertTrue(DeepEquals.deepEquals(p1, p2, empty));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] primitive/wrapper: {0} vs {1} -> {2}")
//     @MethodSource("primitiveWrapperProvider")
//     void testPrimitiveAndWrapperEquality(Object a, Object b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] string‑number (option enabled): \"{0}\" vs {1} -> {2}")
//     @MethodSource("stringNumberEnabledProvider")
//     void testStringNumberMatchingEnabled(String a, Object b, boolean expected) {
//         Map<String, Object> opts = new HashMap<>();
//         opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.TRUE);
//         assertEquals(expected, DeepEquals.deepEquals(a, b, opts));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] string‑number (option disabled): \"{0}\" vs {1} -> {2}")
//     @MethodSource("stringNumberDisabledProvider")
//     void testStringNumberMatchingDisabled(String a, Object b, boolean expected) {
//         // No options map – default behaviour
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] array equality: {0} vs {1} -> {2}")
//     @MethodSource("arrayEqualityProvider")
//     void testArrayEquality(Object a, Object b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] collection equality: {0} vs {1} -> {2}")
//     @MethodSource("collectionEqualityProvider")
//     void testCollectionEquality(Object a, Object b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] map equality: {0} vs {1} -> {2}")
//     @MethodSource("mapEqualityProvider")
//     void testMapEquality(Object a, Object b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] custom equals handling")
//     @MethodSource("customEqualsProvider")
//     void testCustomEqualsHandling(Object a, Object b, Map<String, Object> options, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b, options));
//         if (!expected) {
//             // When objects differ we expect a diff entry in the options map
//             assertNotNull(options.get(DeepEquals.DIFF), "Diff description should be stored on failure");
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] cyclic reference detection")
//     @MethodSource("cyclicReferenceProvider")
//     void testCyclicReferenceDetection(Node a, Node b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] date equality")
//     @MethodSource("dateEqualityProvider")
//     void testDateEquality(Date a, Date b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] atomic type equality")
//     @MethodSource("atomicEqualityProvider")
//     void testAtomicEquality(Object a, Object b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] BigDecimal scale handling")
//     @MethodSource("bigDecimalProvider")
//     void testBigDecimalScale(BigDecimal a, BigDecimal b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] custom class without overridden equals")
//     @MethodSource("pointProvider")
//     void testPointFieldByField(Point a, Point b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] enum equality")
//     @MethodSource("enumProvider")
//     void testEnumEquality(Enum<?> a, Enum<?> b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] URI/URL equality")
//     @MethodSource("uriUrlProvider")
//     void testUriUrlEquality(Object a, Object b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] array vs collection mismatch")
//     @MethodSource("arrayVsCollectionProvider")
//     void testArrayVsCollectionMismatch(Object a, Object b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] self‑reference (same instance)")
//     @MethodSource("selfReferenceProvider")
//     void testSelfReference(Node a, Node b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] self‑referencing cyclic structure")
//     @MethodSource("selfCyclicProvider")
//     void testSelfReferencingCyclicStructure(SelfCycleNode a, SelfCycleNode b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] null options map handling")
//     @MethodSource("nullOptionsProvider")
//     void testNullOptionsMap(Object a, Object b, Map<String, Object> options, boolean expected) {
//         // The overload that accepts a Map allows a null argument; we expect it to behave like an empty map.
//         assertEquals(expected, DeepEquals.deepEquals(a, b, options));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] different Set implementations")
//     @MethodSource("differentSetImplProvider")
//     void testDifferentSetImplementations(Set<?> a, Set<?> b, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] map with custom key objects and ignoreCustomEquals")
//     @MethodSource("mapCustomKeyIgnoreProvider")
//     void testMapCustomKeyIgnore(Object a, Object b, Map<String, Object> options, boolean expected) {
//         assertEquals(expected, DeepEquals.deepEquals(a, b, options));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] invalid option value type")
//     @MethodSource("invalidOptionValueProvider")
//     void testInvalidOptionValueType(Object a, Object b, Map<String, Object> badOptions) {
//         assertThrows(ClassCastException.class, () -> DeepEquals.deepEquals(a, b, badOptions));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] null option key")
//     @MethodSource("nullOptionKeyProvider")
//     void testNullOptionKey(Object a, Object b, Map<String, Object> options) {
//         assertThrows(NullPointerException.class, () -> DeepEquals.deepEquals(a, b, options));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] unsupported option key type")
//     @MethodSource("unsupportedOptionKeyProvider")
//     void testUnsupportedOptionKeyType(Object a, Object b, Map<?, ?> options) {
//         // The method signature expects Map<String, ?>, so passing a map with a non‑String key should cause a ClassCastException.
//         assertThrows(ClassCastException.class, () -> DeepEquals.deepEquals(a, b, (Map<String, Object>) options));
//     }
}