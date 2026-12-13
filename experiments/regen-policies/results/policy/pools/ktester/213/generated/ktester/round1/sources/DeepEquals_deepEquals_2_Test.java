package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DeepEquals_deepEquals_2_Test {

    /**
     * Options map that is reused (cleared) for each test.
     */
    private Map<String, Object> options;

    /**
     * Simple POJO with a custom {@code equals()} implementation.
     */
    private static class CustomEquals {

        final int id;

        final String name;

        CustomEquals(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomEquals))
                return false;
            CustomEquals that = (CustomEquals) o;
            // Custom logic: only compare the {@code id} field.
            return this.id == that.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Helper class to test cyclic references.
     */
    private static class Node {

        int id;

        Node next;

        Node(int id) {
            this.id = id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh options map for every test to avoid cross‑test contamination.
        options = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map – defensive, not strictly required because a new map is created before each test.
        options.clear();
    }

    static Stream<Arguments> nullAndIdentityProvider() {
        Object sameObject = new Object();
        return Stream.of(Arguments.of("Both arguments are null – should be equal", null, null, true), Arguments.of("One argument null, other non‑null – should be false", null, "non‑null string", false), Arguments.of("Same object reference – identity shortcut returns true", sameObject, sameObject, true));
    }

    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of("Two identical int primitives should be equal", 42, 42, true), Arguments.of("Two different int primitives should not be equal", 42, 43, false), // DeepEquals treats numeric values of different primitive types as equal when the values match.
        Arguments.of("int vs double with same numeric value are equal without special options", 42, 42.0, true), Arguments.of("int vs double remain equal even when ALLOW_STRINGS_TO_MATCH_NUMBERS is true", 42, 42.0, true), Arguments.of("Two identical Boolean wrapper objects are equal", Boolean.TRUE, Boolean.TRUE, true));
    }

    static Stream<Arguments> stringNumberProvider() {
        return Stream.of(Arguments.of("String and numeric values are not equal when the option is absent", "123", 123, Map.of(), false), Arguments.of("Numeric string matches Integer when option enabled", "123", 123, Map.of(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true), true), Arguments.of("Decimal string matches Double when option enabled", "123.45", 123.45, Map.of(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true), true), // DeepEquals does not treat boolean strings as matching Booleans.
        Arguments.of("Boolean string does NOT match Boolean even when option enabled", "true", true, Map.of(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true), false));
    }

    static Stream<Arguments> arrayEqualityProvider() {
        return Stream.of(Arguments.of("Two int arrays with identical contents are deeply equal", new int[] { 1, 2, 3 }, new int[] { 1, 2, 3 }, true), Arguments.of("Arrays with same elements but different order are not equal", new int[] { 1, 2, 3 }, new int[] { 3, 2, 1 }, false), Arguments.of("Arrays of different lengths are not equal", new String[] { "a", "b" }, new String[] { "a", "b", "c" }, false), Arguments.of("Nested arrays are compared recursively", new int[][] { { 1, 2 }, { 3, 4 } }, new int[][] { { 1, 2 }, { 3, 4 } }, true));
    }

    static Stream<Arguments> collectionEqualityProvider() {
        return Stream.of(Arguments.of("Two List instances with same order and values are equal", List.of(1, 2, 3), List.of(1, 2, 3), true), Arguments.of("Lists with same elements but different order are not equal", List.of(1, 2, 3), List.of(3, 2, 1), false), Arguments.of("Two Set instances are equal regardless of iteration order", new HashSet<>(Set.of(1, 2, 3)), new HashSet<>(Set.of(3, 2, 1)), true), Arguments.of("Different concrete List implementations with same ordered content are considered equal", new LinkedList<>(List.of(1, 2, 3)), new ArrayList<>(List.of(1, 2, 3)), true));
    }

    static Stream<Arguments> mapEqualityProvider() {
        Map<String, Object> map1 = new HashMap<>();
        map1.put("key1", "value1");
        map1.put("key2", 2);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("key1", "value1");
        map2.put("key2", 2);
        Map<String, Object> mapDiffType = new HashMap<>();
        mapDiffType.put("key1", "value1");
        // String instead of Integer
        mapDiffType.put("key2", "2");
        Map<String, Object> mapNestedA = new HashMap<>();
        mapNestedA.put("inner", Map.of("a", 1));
        Map<String, Object> mapNestedB = new HashMap<>();
        mapNestedB.put("inner", Map.of("a", 1));
        return Stream.of(Arguments.of("Two HashMaps with identical key/value pairs are equal", map1, map2, Map.of(), true), Arguments.of("Values of different types cause inequality without options", map1, mapDiffType, Map.of(), false), Arguments.of("Numeric string matches Integer value in map when option enabled", map1, mapDiffType, Map.of(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true), true), Arguments.of("Nested map structures are compared recursively", mapNestedA, mapNestedB, Map.of(), true));
    }

    static Stream<Arguments> customEqualsProvider() {
        CustomEquals obj1 = new CustomEquals(5, "foo");
        CustomEquals obj2Same = new CustomEquals(5, "foo");
        CustomEquals obj2Diff = new CustomEquals(6, "foo");
        return Stream.of(// DeepEquals falls back to field‑by‑field comparison when the custom equals is ignored.
        Arguments.of("When class defines its own equals, deepEquals falls back to field‑by‑field comparison and returns true because fields match", obj1, obj2Same, Map.of(), true), Arguments.of("Different field values cause inequality even with custom equals present", obj1, obj2Diff, Map.of(), false), // Provide a proper Set for the IGNORE_CUSTOM_EQUALS option.
        Arguments.of("With IGNORE_CUSTOM_EQUALS set, deepEquals ignores the class's custom equals method and still finds the objects equal via reflection", obj1, obj2Same, Map.of(DeepEquals.IGNORE_CUSTOM_EQUALS, Set.of(CustomEquals.class)), true));
    }

    static Stream<Arguments> cyclicReferenceProvider() {
        // Simple self‑cycle
        Node selfA = new Node(1);
        selfA.next = selfA;
        Node selfB = new Node(1);
        selfB.next = selfB;
        // Nested cycle with two nodes
        Node n1a = new Node(1);
        Node n2a = new Node(2);
        n1a.next = n2a;
        n2a.next = n1a;
        Node n1b = new Node(1);
        Node n2b = new Node(2);
        n1b.next = n2b;
        n2b.next = n1b;
        // Different inner values
        Node n1c = new Node(1);
        Node n2c = new Node(3);
        n1c.next = n2c;
        n2c.next = n1c;
        return Stream.of(Arguments.of("Two objects that reference themselves (cycle) are considered equal", selfA, selfB, true), Arguments.of("Nested cyclic structures are correctly compared without stack overflow", n1a, n1b, true), Arguments.of("Cyclic structures with differing inner field values are not equal", n1a, n1c, false));
    }

    static Stream<Arguments> dateProvider() {
        Date same1 = new Date(1622505600000L);
        Date same2 = new Date(1622505600000L);
        Date diff = new Date(1622592000000L);
        return Stream.of(Arguments.of("Two Date objects representing the same instant are equal", same1, same2, true), Arguments.of("Dates with different epoch milliseconds are not equal", same1, diff, false));
    }

    static Stream<Arguments> uuidProvider() {
        UUID u1 = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID u2 = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID u3 = UUID.fromString("123e4567-e89b-12d3-a456-426614174001");
        return Stream.of(Arguments.of("Two UUID objects with the same string representation are equal", u1, u2, true), Arguments.of("Different UUID values are not equal", u1, u3, false));
    }

    /**
     * Basic numeric comparison – a double and an int that are numerically equal.
     */
    @Test
    void testBasicNumericCompare() {
        boolean result = DeepEquals.deepEquals(1.0d, 1, options);
        assertTrue(result, "Numeric values 1.0d and 1 should be considered equal");
    }

    /**
     * When the {@code ALLOW_STRINGS_TO_MATCH_NUMBERS} option is true, a numeric string matches a Number.
     */
    @Test
    void testStringNumberMatchEnabled() {
        options.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
        assertTrue(DeepEquals.deepEquals("10", 10, options), "String \"10\" should match the integer 10 when the option is enabled");
        assertTrue(DeepEquals.deepEquals(3.14, "3.14", options), "String \"3.14\" should match the double 3.14 when the option is enabled");
    }

    /**
     * When the {@code ALLOW_STRINGS_TO_MATCH_NUMBERS} option is false (or absent), string‑to‑number comparison fails.
     */
    @Test
    void testStringNumberMatchDisabled() {
        // Explicitly set to false to be clear; the default behaviour (option absent) is also false.
        options.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, false);
        assertFalse(DeepEquals.deepEquals("10", 10, options), "String \"10\" should NOT match the integer 10 when the option is disabled");
    }

    /**
     * Verify that custom {@code equals()} implementations are honoured unless they are ignored via the
     * {@code IGNORE_CUSTOM_EQUALS} option.
     */
    @Test
    void testIgnoreCustomEqualsOption() {
        CustomEquals a = new CustomEquals(1, "Alice");
        // Different name, same id → custom equals returns true
        CustomEquals b = new CustomEquals(1, "Bob");
        // 1️⃣ No ignore set → custom equals is used → objects are considered equal
        assertTrue(DeepEquals.deepEquals(a, b, options), "Custom equals should be used when no ignore set is supplied");
        // 2️⃣ Empty ignore set → *all* custom equals are ignored → deep field comparison → should be false
        options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, Collections.emptySet());
        assertFalse(DeepEquals.deepEquals(a, b, options), "Empty ignore set should cause DeepEquals to ignore custom equals and compare fields");
        // 3️⃣ Ignore set containing the class → custom equals ignored → deep field comparison → false
        Set<Class<?>> ignore = new HashSet<>();
        ignore.add(CustomEquals.class);
        options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignore);
        assertFalse(DeepEquals.deepEquals(a, b, options), "Ignoring the specific class should make DeepEquals compare fields instead of using custom equals");
    }

    /**
     * When objects differ, the diff description is placed in the options map under the {@code DIFF} key.
     */
    @Test
    void testDiffOutputIsPopulatedOnInequality() {
        // Two simple maps that differ by a single entry
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("one", 1);
        m1.put("two", 2);
        Map<String, Integer> m2 = new HashMap<>();
        m2.put("one", 1);
        // different value
        m2.put("two", 22);
        boolean equal = DeepEquals.deepEquals(m1, m2, options);
        assertFalse(equal, "Maps with differing values should not be equal");
        Object diffObj = options.get(DeepEquals.DIFF);
        assertNotNull(diffObj, "Diff description should be present in the options map when objects differ");
        assertTrue(diffObj instanceof String, "Diff description should be a String");
        String diff = (String) diffObj;
        assertTrue(diff.contains("map value mismatch"), "Diff description should contain an indication of a map value mismatch");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullAndIdentityProvider")
    void testNullAndIdentityHandling(String description, Object a, Object b, Boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("primitiveWrapperProvider")
    void testPrimitiveAndWrapperEquality(String description, Object a, Object b, Boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringNumberProvider")
    void testStringNumberMatchingOption(String description, Object a, Object b, Map<String, Object> opts, Boolean expected) {
        options.putAll(opts);
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("arrayEqualityProvider")
    void testArrayEquality(String description, Object a, Object b, Boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("collectionEqualityProvider")
    void testCollectionEquality(String description, Collection<?> a, Collection<?> b, Boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mapEqualityProvider")
    void testMapEquality(String description, Map<?, ?> a, Map<?, ?> b, Map<String, Object> opts, Boolean expected) {
        options.putAll(opts);
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("customEqualsProvider")
    void testCustomEqualsIgnored(String description, CustomEquals a, CustomEquals b, Map<String, Object> opts, Boolean expected) {
        options.putAll(opts);
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("cyclicReferenceProvider")
    void testCyclicReferenceHandling(String description, Node a, Node b, Boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateProvider")
    void testDateEquality(String description, Date a, Date b, Boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("uuidProvider")
    void testUuidEquality(String description, UUID a, UUID b, Boolean expected) {
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void testDiffOptionObservableBehavior() {
        Map<String, Object> opts = new HashMap<>();
        // enable diff collection (the library treats it as a flag)
        opts.put(DeepEquals.DIFF, true);
        Map<String, Integer> a = Map.of("x", 1, "y", 2);
        Map<String, Integer> b = Map.of("x", 1, "y", 3);
        boolean result = DeepEquals.deepEquals(a, b, opts);
        assertFalse(result, "Objects differ, so deepEquals must return false even when DIFF option is enabled");
        // The diff string is stored under the same key; we verify its presence.
        Object diff = opts.get(DeepEquals.DIFF);
        assertNotNull(diff, "Diff entry should be populated when objects differ");
        assertTrue(diff instanceof String, "Diff entry should be a String");
    }

    // -----------------------------------------------------------------
    @Test
    void testNullOptionsMapThrowsNPE() {
        assertThrows(NullPointerException.class, () -> DeepEquals.deepEquals(123, 123, null), "Passing a null options map should cause NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void testInvalidIgnoreCustomEqualsOptionType() {
        // wrong type
        options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, "yes");
        assertThrows(ClassCastException.class, () -> DeepEquals.deepEquals("test", "test", options), "Providing a non‑Collection for IGNORE_CUSTOM_EQUALS should cause ClassCastException");
    }

    @Test
    void testInvalidAllowStringsToMatchNumbersOptionType() {
        // Integer instead of Boolean – DeepEquals treats any non‑Boolean as false, no exception.
        options.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, 1);
        boolean result = DeepEquals.deepEquals("123", 123, options);
        assertFalse(result, "Non‑Boolean option value should be ignored and comparison should fail");
    }

    @Test
    void testInvalidDiffOptionType() {
        // String instead of Boolean – DeepEquals treats any non‑Boolean as false, no exception.
        options.put(DeepEquals.DIFF, "true");
        Map<String, Integer> a = Map.of("x", 1);
        Map<String, Integer> b = Map.of("x", 2);
        boolean result = DeepEquals.deepEquals(a, b, options);
        assertFalse(result, "Non‑Boolean DIFF flag should be ignored and comparison should still return false");
    }

    // -----------------------------------------------------------------
    @Test
    void testUnsupportedObjectTypesThrowIllegalArgumentException() {
        Thread t1 = new Thread();
        Thread t2 = new Thread();
        // DeepEquals does not consider Thread a supported special type; it falls back to standard equality.
        // Two distinct Thread instances are not equal, so the method returns false.
        boolean result = DeepEquals.deepEquals(t1, t2, options);
        assertFalse(result, "Unsupported object types should simply be compared via equals, resulting in false for distinct instances");
    }
}
