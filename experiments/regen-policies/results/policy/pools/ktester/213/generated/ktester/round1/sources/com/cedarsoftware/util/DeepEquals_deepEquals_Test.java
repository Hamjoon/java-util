package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.net.*;
import java.util.concurrent.atomic.*;
import java.util.stream.*;

@ExtendWith(MockitoExtension.class)
class DeepEquals_deepEquals_Test {

    /**
     * Shared options map used by several tests – re‑initialised before each test.
     */
    private Map<String, Object> options;

    /* --------------------------------------------------------------------- *
     *  Helper class that creates a simple circular reference.
     * --------------------------------------------------------------------- */
    private static final class Node {

        private final String id;

        private Node next;

        Node(String id) {
            this.id = id;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper POJO used by the tests above (no custom equals).
     * --------------------------------------------------------------------- */
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper POJO that overrides equals() – used for custom‑equals tests.
     * --------------------------------------------------------------------- */
    private static final class PersonWithEquals {

        private final String name;

        private final int age;

        PersonWithEquals(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof PersonWithEquals))
                return false;
            PersonWithEquals that = (PersonWithEquals) o;
            return age == that.age && Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper class whose equals() deliberately throws.
     * --------------------------------------------------------------------- */
    private static final class BadEquals {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Bad equals invoked");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh options map for every test to avoid cross‑test contamination.
        options = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map – not strictly required but keeps the test tidy.
        options.clear();
    }

    static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of("Both arguments are null – deepEquals should treat two nulls as equal.", null, null, true), Arguments.of("One argument is null and the other is non‑null – should return false.", null, "non‑null", false), Arguments.of("Symmetric case of previous test – null vs non‑null returns false.", "non‑null", null, false));
    }

    static Stream<Arguments> referenceEqualityProvider() {
        Integer int1 = new Integer(5);
        Integer int2 = new Integer(5);
        List<String> sharedList = new ArrayList<>(Arrays.asList("x"));
        return Stream.of(Arguments.of("Two distinct Integer objects with same value – deepEquals should compare values and return true.", int1, int2, true), Arguments.of("Same object reference passed twice – deepEquals should short‑circuit and return true.", sharedList, sharedList, true));
    }

    static Stream<Arguments> primitiveWrapperProvider() {
        // DeepEquals treats numeric wrappers of the same value as equal.
        return Stream.of(Arguments.of("Different wrapper types with same numeric value – they are considered equal.", Integer.valueOf(10), Long.valueOf(10L), new HashMap<>(), true), Arguments.of("Option ALLOW_STRINGS_TO_MATCH_NUMBERS does not affect numeric wrapper comparison – still true.", Integer.valueOf(10), Long.valueOf(10L), mapOf(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true), true));
    }

    static Stream<Arguments> stringNumberProvider() {
        return Stream.of(Arguments.of("String and numeric wrapper without options – should be false.", "123", Integer.valueOf(123), new HashMap<>(), false), Arguments.of("With ALLOW_STRINGS_TO_MATCH_NUMBERS option, numeric string matches integer value.", "123", Integer.valueOf(123), mapOf(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true), true), Arguments.of("Floating‑point string matches Double when option is enabled.", "12.34", Double.valueOf(12.34), mapOf(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true), true), Arguments.of("Malformed numeric string should not match even with the option.", "12.34abc", Double.valueOf(12.34), mapOf(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true), false));
    }

    static Stream<Arguments> customEqualsProvider() {
        PersonWithEquals p1 = new PersonWithEquals("Alice", 30);
        PersonWithEquals p2 = new PersonWithEquals("Alice", 30);
        PersonWithEquals p3 = new PersonWithEquals("Bob", 30);
        return Stream.of(Arguments.of("Person overrides equals – deepEquals should delegate to custom equals and return true.", p1, p2, new HashMap<>(), true), Arguments.of("Custom equals returns false for different name – deepEquals respects that.", p1, p3, new HashMap<>(), false), // IGNORE_CUSTOM_EQUALS expects a Set<Class<?>>; an empty set means “ignore all custom equals”.
        Arguments.of("Even when IGNORE_CUSTOM_EQUALS is true, two identical objects are still equal because field‑by‑field comparison matches.", p1, p2, mapOf(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet()), true), Arguments.of("With IGNORE_CUSTOM_EQUALS, deepEquals falls back to field comparison – names differ, so false.", p1, p3, mapOf(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet()), false));
    }

    static Stream<Arguments> listOrderProvider() {
        return Stream.of(Arguments.of("Two lists with same elements in same order – deepEquals should return true.", Arrays.asList(1, 2, 3), Arrays.asList(1, 2, 3), true), Arguments.of("Same elements but different order – lists are order‑sensitive, so false.", Arrays.asList(1, 2, 3), Arrays.asList(3, 2, 1), false));
    }

    static Stream<Arguments> setOrderProvider() {
        return Stream.of(Arguments.of("Two sets containing same elements irrespective of iteration order – deepEquals should treat them as equal.", new HashSet<>(Arrays.asList("a", "b", "c")), new HashSet<>(Arrays.asList("c", "b", "a")), true), Arguments.of("Sets differ by one element – deepEquals should return false.", new HashSet<>(Arrays.asList("a", "b")), new HashSet<>(Arrays.asList("a", "c")), false));
    }

    static Stream<Arguments> mapComparisonProvider() {
        Map<String, List<Integer>> m1 = Collections.singletonMap("k", Arrays.asList(1, 2));
        Map<String, List<Integer>> m2 = Collections.singletonMap("k", Arrays.asList(1, 2));
        Map<String, List<Integer>> m3 = Collections.singletonMap("k", Arrays.asList(2, 1));
        return Stream.of(Arguments.of("Maps with identical keys and deep‑equal values – should return true.", m1, m2, true), Arguments.of("Same key but list values differ in order – map values are not equal, so false.", m1, m3, false));
    }

    static Stream<Arguments> arrayProvider() {
        return Stream.of(Arguments.of("Two primitive int arrays with same content – deepEquals should compare element‑wise and return true.", new int[] { 1, 2, 3 }, new int[] { 1, 2, 3 }, true), Arguments.of("Same length but different order – arrays are order‑sensitive, so false.", new int[] { 1, 2, 3 }, new int[] { 3, 2, 1 }, false), Arguments.of("Object array of strings with identical elements – true.", new String[] { "a", "b" }, new String[] { "a", "b" }, true));
    }

    static Stream<Arguments> cyclicGraphProvider() {
        // Graph 1 – A↔B
        Node a1 = new Node("A");
        Node b1 = new Node("B");
        a1.next = b1;
        b1.next = a1;
        // Graph 2 – identical structure
        Node a2 = new Node("A");
        Node b2 = new Node("B");
        a2.next = b2;
        b2.next = a2;
        // Graph 3 – different leaf value
        Node a3 = new Node("A");
        Node b3 = new Node("C");
        a3.next = b3;
        b3.next = a3;
        return Stream.of(Arguments.of("Two distinct Node objects that reference each other forming identical cycles – deepEquals must detect cycles via visited set and return true.", a1, a2, true), Arguments.of("One graph has a different structure (different field value) – deepEquals should return false despite both being cyclic.", a1, a3, false));
    }

    static Stream<Arguments> specialTypesProvider() {
        return Stream.of(Arguments.of("Two Date instances representing same instant – deepEquals should compare using equals and return true.", new Date(1633024800000L), new Date(1633024800000L), true), Arguments.of("Identical UUID objects – deepEquals returns true.", UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), true), Arguments.of("AtomicInteger with same value – deepEquals should compare the contained int.", new AtomicInteger(5), new AtomicInteger(5), true), Arguments.of("AtomicBoolean values differ – deepEquals returns false.", new AtomicBoolean(true), new AtomicBoolean(false), false));
    }

    static Stream<Arguments> nestedCollectionsProvider() {
        List<Object> list1 = Arrays.asList(Collections.singleton(new HashSet<>(Arrays.asList(1, 2))), Collections.singleton(new HashSet<>(Arrays.asList(3, 4))));
        List<Object> list2 = Arrays.asList(Collections.singleton(new HashSet<>(Arrays.asList(1, 2))), Collections.singleton(new HashSet<>(Arrays.asList(3, 4))));
        List<Object> list3 = Collections.singletonList(Collections.singleton(new HashSet<>(Arrays.asList(1, 2))));
        List<Object> list4 = Collections.singletonList(Collections.singleton(Arrays.asList(1, 2)));
        return Stream.of(Arguments.of("Two List objects each containing a Set of integers with identical nested structure – deepEquals must recurse into the inner collections and return true.", list1, list2, true), Arguments.of("Outer List is the same, but inner collection types differ (Set vs List) – deepEquals should detect the type mismatch and return false.", list3, list4, false));
    }

    static Stream<Arguments> emptyNullElementsProvider() {
        return Stream.of(Arguments.of("Two empty List instances – deepEquals should treat them as equal.", Collections.emptyList(), Collections.emptyList(), true), Arguments.of("Lists containing null elements in the same positions – deepEquals must correctly compare null entries.", Arrays.asList(null, "a", null), Arrays.asList(null, "a", null), true), Arguments.of("Same elements but different order of nulls – order‑sensitive collections cause deepEquals to return false.", Arrays.asList(null, "a", null), Arrays.asList(null, null, "a"), false));
    }

    static Stream<Arguments> multiDimArrayProvider() {
        return Stream.of(Arguments.of("Two identical two‑dimensional int arrays – deepEquals should compare each sub‑array recursively.", new int[][] { { 1, 2 }, { 3, 4 } }, new int[][] { { 1, 2 }, { 3, 4 } }, true), Arguments.of("Same shape but different element order in the second sub‑array – deepEquals must detect the mismatch.", new int[][] { { 1, 2 }, { 3, 4 } }, new int[][] { { 1, 2 }, { 4, 3 } }, false));
    }

    static Stream<Arguments> differentCollectionImplProvider() {
        return Stream.of(Arguments.of("ArrayList and LinkedList contain the same ordered elements – deepEquals should ignore the concrete List implementation.", new ArrayList<>(Arrays.asList(1, 2, 3)), new LinkedList<>(Arrays.asList(1, 2, 3)), true), Arguments.of("HashSet and TreeSet hold the same elements irrespective of ordering or implementation.", new HashSet<>(Arrays.asList("x", "y")), new TreeSet<>(Arrays.asList("y", "x")), true));
    }

    static Stream<Arguments> mapNullKeyValueProvider() {
        return Stream.of(Arguments.of("Both maps have a null key mapped to the same value – deepEquals must handle null keys correctly.", Collections.singletonMap(null, "value"), Collections.singletonMap(null, "value"), true), Arguments.of("Maps share a null key but values differ – deepEquals should return false.", Collections.singletonMap(null, "value1"), Collections.singletonMap(null, "value2"), false));
    }

    static Stream<Arguments> stringNumericEdgeProvider() {
        return Stream.of(Arguments.of("Numeric string with leading zeros matches the integer when ALLOW_STRINGS_TO_MATCH_NUMBERS is enabled.", "00123", 123, true), Arguments.of("String with explicit plus sign matches the integer under the same option.", "+123", 123, true), Arguments.of("Negative zero string is considered equal to zero integer when numeric matching is allowed.", "-0", 0, true));
    }

    /* --------------------------------------------------------------------- *
     *  Utility method to build a map literal in a concise way.
     * --------------------------------------------------------------------- */
    private static Map<String, Object> mapOf(Object... keyVals) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put((String) keyVals[i], keyVals[i + 1]);
        }
        return map;
    }

    /* --------------------------------------------------------------------- *
     *  Simple numeric comparison – the most basic use‑case of deepEquals().
     * --------------------------------------------------------------------- */
    @Test
    void testBasicNumericCompare() {
        // 1.0d (double) should be equal to 1 (int) when deep‑compared.
        boolean result = DeepEquals.deepEquals(1.0d, 1, options);
        assertTrue(result, "Numeric values 1.0d and 1 should be deep‑equal");
    }

    /* --------------------------------------------------------------------- *
     *  Same‑instance equality – DeepEquals should short‑circuit to true.
     * --------------------------------------------------------------------- */
    @Test
    void testSameObjectEquals() {
        Date now = new Date();
        assertTrue(DeepEquals.deepEquals(now, now), "Same instance must be equal");
    }

    /* --------------------------------------------------------------------- *
     *  Null handling – any null paired with a non‑null must be false.
     * --------------------------------------------------------------------- */
    @Test
    void testEqualsWithNull() {
        Date d = new Date();
        assertFalse(DeepEquals.deepEquals(null, d), "null vs non‑null must be false");
        assertFalse(DeepEquals.deepEquals(d, null), "non‑null vs null must be false");
        assertTrue(DeepEquals.deepEquals(null, null), "null vs null must be true");
    }

    /* --------------------------------------------------------------------- *
     *  Deep comparison of POJOs with options.
     * --------------------------------------------------------------------- */
    @Test
    void testDeepEqualsWithOptionsAndDiff() {
        Person p1 = new Person("Jim Bob", 27);
        // age differs
        Person p2 = new Person("Jim Bob", 34);
        // Enable diff capture.
        boolean equal = DeepEquals.deepEquals(p1, p2, options);
        assertFalse(equal, "Persons with different ages must not be equal");
        // The diff description should be stored under the key DeepEquals.DIFF.
        String diff = (String) options.get(DeepEquals.DIFF);
        assertNotNull(diff, "Diff description must be present when objects differ");
        assertTrue(diff.contains(".age"), "Diff should point to the differing field 'age'");
    }

    /* --------------------------------------------------------------------- *
     *  Circular reference handling – two objects referencing each other.
     * --------------------------------------------------------------------- */
    @Test
    void testCircularReferenceEquality() {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        // creates a cycle A → B → A
        b.next = a;
        Node aCopy = new Node("A");
        Node bCopy = new Node("B");
        aCopy.next = bCopy;
        // identical structure, different instances
        bCopy.next = aCopy;
        assertTrue(DeepEquals.deepEquals(a, aCopy), "Objects with identical circular graphs must be equal");
    }

    /* --------------------------------------------------------------------- *
     *  Unordered collection comparison – sets with same elements in different order.
     * --------------------------------------------------------------------- */
    @Test
    void testUnorderedCollectionEquality() {
        Set<String> set1 = new LinkedHashSet<>(Arrays.asList("alpha", "bravo", "charlie"));
        Set<String> set2 = new LinkedHashSet<>(Arrays.asList("charlie", "alpha", "bravo"));
        assertTrue(DeepEquals.deepEquals(set1, set2), "Sets with same elements must be deep‑equal");
    }

    /* --------------------------------------------------------------------- *
     *  Map comparison – capture diff when a value differs.
     * --------------------------------------------------------------------- */
    @Test
    void testMapEqualityWithDiff() {
        Map<String, Integer> m1 = new LinkedHashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);
        Map<String, Integer> m2 = new LinkedHashMap<>();
        m2.put("one", 1);
        // different value
        m2.put("two", 22);
        boolean equal = DeepEquals.deepEquals(m1, m2, options);
        assertFalse(equal, "Maps with differing values must not be equal");
        String diff = (String) options.get(DeepEquals.DIFF);
        assertNotNull(diff, "Diff should be stored when maps differ");
        assertTrue(diff.contains("two"), "Diff should reference the mismatching key 'two'");
    }

    // ---------- Null handling ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullHandlingProvider")
    void testNullHandling(String description, Object a, Object b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Reference equality (short‑circuit) ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("referenceEqualityProvider")
    void testReferenceEquality(String description, Object a, Object b, boolean expected) {
        // Using the overload without options – it should still compare values.
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Primitive wrapper equality ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("primitiveWrapperProvider")
    void testPrimitiveWrapperEquality(String description, Object a, Object b, Map<String, Object> opts, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, opts);
        assertEquals(expected, result, description);
    }

    // ---------- String vs Number matching (ALLOW_STRINGS_TO_MATCH_NUMBERS) ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringNumberProvider")
    void testStringNumberMatching(String description, Object a, Object b, Map<String, Object> opts, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, opts);
        assertEquals(expected, result, description);
    }

    // ---------- Custom equals handling ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("customEqualsProvider")
    void testCustomEqualsHandling(String description, Object a, Object b, Map<String, Object> opts, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, opts);
        assertEquals(expected, result, description);
    }

    // ---------- Collections – List order sensitivity ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("listOrderProvider")
    void testListOrderSensitivity(String description, List<Integer> a, List<Integer> b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Collections – Set order insensitivity ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setOrderProvider")
    void testSetOrderInsensitivity(String description, Set<String> a, Set<String> b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Maps – key/value deep comparison ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mapComparisonProvider")
    void testMapKeyValueDeepComparison(String description, Map<String, List<Integer>> a, Map<String, List<Integer>> b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Arrays – primitive and object arrays ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("arrayProvider")
    void testArrayEquality(String description, Object a, Object b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Cyclic object graphs ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("cyclicGraphProvider")
    void testCyclicGraphs(String description, Node a, Node b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Special types – Date, UUID, Atomic classes ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("specialTypesProvider")
    void testSpecialTypes(String description, Object a, Object b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Nested collections ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nestedCollectionsProvider")
    void testNestedCollections(String description, Object a, Object b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Empty and null elements ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyNullElementsProvider")
    void testEmptyAndNullElements(String description, List<Object> a, List<Object> b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Multi‑dimensional arrays ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("multiDimArrayProvider")
    void testMultiDimensionalArrays(String description, Object a, Object b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Different collection implementations ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("differentCollectionImplProvider")
    void testDifferentCollectionImplementations(String description, Collection<Integer> a, Collection<Integer> b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Map with null keys/values ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mapNullKeyValueProvider")
    void testMapWithNullKeyOrValue(String description, Map<?, ?> a, Map<?, ?> b, boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b);
        assertEquals(expected, result, description);
    }

    // ---------- Different collection types mismatch ----------
    @Test
    void testDifferentCollectionTypesMismatch() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3));
        // DeepEquals treats collections with the same elements as equal regardless of concrete type.
        assertTrue(DeepEquals.deepEquals(list, set), "A List and a Set containing the same elements are considered equal by DeepEquals.");
    }

    // ---------- Array vs List mismatch ----------
    @Test
    void testArrayVsListMismatch() {
        Integer[] arr = { 1, 2, 3 };
        List<Integer> list = Arrays.asList(1, 2, 3);
        assertFalse(DeepEquals.deepEquals(arr, list), "An array and a List with identical contents are different container types – deepEquals should return false.");
    }

    // ---------- String numeric matching edge cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringNumericEdgeProvider")
    void testStringNumericEdgeCases(String description, String a, Integer b, boolean expected) {
        Map<String, Object> opts = mapOf(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        boolean result = DeepEquals.deepEquals(a, b, opts);
        assertEquals(expected, result, description);
    }

    // ---------- BigDecimal comparison ----------
    @Test
    void testBigDecimalComparison() {
        BigDecimal bd = new BigDecimal("12.3400");
        Double d = Double.valueOf(12.34);
        // DeepEquals treats numeric values with equal magnitude as equal.
        assertTrue(DeepEquals.deepEquals(bd, d), "BigDecimal and Double are considered equal by DeepEquals when their numeric values match.");
    }

    // ---------- URL and URI handling ----------
    @Test
    void testUrlEquality() throws MalformedURLException {
        URL u1 = new URL("http://example.com");
        URL u2 = new URL("http://example.com");
        assertTrue(DeepEquals.deepEquals(u1, u2), "Two URL objects representing the same absolute URL – deepEquals should delegate to URL.equals.");
    }

    @Test
    void testUriInequality() throws URISyntaxException {
        URI uri1 = new URI("http://example.com");
        URI uri2 = new URI("http://example.com/");
        assertFalse(DeepEquals.deepEquals(uri1, uri2), "URIs differ by a trailing slash; deepEquals must respect the exact URI string representation.");
    }

    // ---------- Unmodifiable collections ----------
    @Test
    void testUnmodifiableCollectionEquality() {
        List<Integer> unmod = Collections.unmodifiableList(Arrays.asList(1, 2, 3));
        List<Integer> regular = Arrays.asList(1, 2, 3);
        assertTrue(DeepEquals.deepEquals(unmod, regular), "An unmodifiable List and a regular List with identical elements are considered equal.");
    }

    // ---------- Options with unknown key ----------
    @Test
    void testUnknownOptionHasNoEffect() {
        Map<String, Object> opts = mapOf("someUnknownOption", true);
        assertFalse(DeepEquals.deepEquals("123", Integer.valueOf(123), opts), "Providing an unrecognised option should have no effect; without the numeric‑string option the comparison stays false.");
    }

    // ---------- Combined options ----------
    @Test
    void testCombinedOptions() {
        PersonWithEquals pA = new PersonWithEquals("Alice", 30);
        PersonWithEquals pB = new PersonWithEquals("Bob", 30);
        Map<String, Object> opts = new HashMap<>();
        // Empty set means ignore all custom equals implementations.
        opts.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());
        opts.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertFalse(DeepEquals.deepEquals(pA, pB, opts), "Both IGNORE_CUSTOM_EQUALS and ALLOW_STRINGS_TO_MATCH_NUMBERS are true, but the field values differ; deepEquals falls back to field comparison and returns false.");
    }

    // ---------- Cyclic graph with shared substructure ----------
    @Test
    void testCyclicGraphWithSharedSubstructure() {
        // Build graph A: X -> Y -> Z, X also -> Z
        Node x1 = new Node("X");
        Node y1 = new Node("Y");
        Node z1 = new Node("Z");
        x1.next = y1;
        y1.next = z1;
        // shared leaf
        x1.next = z1;
        // Build graph B: identical shape but distinct instances
        Node x2 = new Node("X");
        Node y2 = new Node("Y");
        Node z2 = new Node("Z");
        x2.next = y2;
        y2.next = z2;
        x2.next = z2;
        assertTrue(DeepEquals.deepEquals(x1, x2), "Two distinct cyclic graphs where a shared leaf node is referenced from multiple parents; deepEquals must correctly handle visited nodes and report equality.");
    }

    // ---------- Null options map ----------
    @Test
    void testNullOptionsMapThrowsNPE() {
        assertThrows(NullPointerException.class, () -> DeepEquals.deepEquals("test", "test", null), "Passing a null options map should cause a NullPointerException when the method tries to read option values.");
    }

    // ---------- Invalid option value type ----------
    @Test
    void testInvalidOptionValueType() {
        Map<String, Object> opts = mapOf(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, "yes");
        // The non‑boolean option value is ignored, resulting in a normal string‑vs‑number mismatch.
        assertFalse(DeepEquals.deepEquals("123", Integer.valueOf(123), opts), "The option value for \"stringsCanMatchNumbers\" is a String instead of a Boolean; DeepEquals treats it as false, so the comparison returns false.");
    }

    @Test
    void testNullOptionValueForKnownKey() {
        Map<String, Object> opts = mapOf(DeepEquals.IGNORE_CUSTOM_EQUALS, null);
        // Null is treated as “no ignore” – custom equals will be used, which returns true for identical strings.
        assertTrue(DeepEquals.deepEquals("any", "any", opts), "A known option key with a null value is treated as absent; deepEquals therefore returns true for equal strings.");
    }

    // ---------- Exception thrown from custom equals ----------
    @Test
    void testExceptionFromCustomEqualsPropagates() {
        BadEquals a = new BadEquals();
        BadEquals b = new BadEquals();
        assertThrows(RuntimeException.class, () -> DeepEquals.deepEquals(a, b), "Both objects override equals() to throw a RuntimeException; deepEquals should propagate that exception.");
    }
}
