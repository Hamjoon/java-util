import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.net.URI;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DeepEquals_deepEquals_2_Test {

    /**
     * Shared options map used by several test cases.
     */
    private Map<String, Object> options;

    class Node {

        Node next;

        final String label;

        Node(String label) {
            this.label = label;
        }
    }

    /**
     * Simple linked node used for circular‑reference tests.
     */
//     class Node {

        Node next;

        final String label;

        final int value;

        Node(String label) {
            this.label = label;
            this.value = 0;
        }

        Node(int value) {
            this.label = Integer.toString(value);
            this.value = value;
        }
    }

    /**
     * Simple POJO without a custom {@code equals} implementation.
     */
    private static final class SimplePojo {

        private final int id;

        private final String name;

        SimplePojo(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /**
     * Simple POJO with a custom {@code equals} implementation (already present in the file).
     */
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        /**
         * Custom equals that only checks the name field.
         */
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

//     class Node {

        Node next;

        final String label;

        Node(String label) {
            this.label = label;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        options = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the options map does not leak state between tests.
        options.clear();
    }

    static Stream<Arguments> nullAndIdentityProvider() {
        Object sameInstance = new Object();
        return Stream.of(Arguments.of("Both null → true", null, null, true), Arguments.of("One null, one non‑null → false", null, "non‑null string", false), Arguments.of("Same instance → true", sameInstance, sameInstance, true));
    }

//     static Stream<Arguments> primitiveNumberStringProvider() {
//         return Stream.of(Arguments.of("Integer vs String without option → false", Integer.valueOf(42), "42", Collections.emptyMap(), false), Arguments.of("Integer vs String with option → true", Integer.valueOf(42), "42", Map.of(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true), true), Arguments.of("BigDecimal different scale → false", new BigDecimal("1.0"), new BigDecimal("1.00"), Collections.emptyMap(), false));
//     }

    static Stream<Arguments> collectionEqualityProvider() {
        return Stream.of(Arguments.of("Two List implementations with same ordered elements → true", List.of(1, 2, 3), new ArrayList<>(List.of(1, 2, 3)), true), Arguments.of("Two Set implementations with identical content → true", Set.of(1, 2, 3), new HashSet<>(Set.of(3, 2, 1)), true), Arguments.of("Lists differing by one element → false", List.of(1, 2, 3), List.of(1, 2, 4), false), Arguments.of("Two Map implementations with same key‑value pairs → true", Map.of("x", 1, "y", 2), new HashMap<>(Map.of("y", 2, "x", 1)), true), Arguments.of("Maps with same key but different values → false", Map.of("x", 1), Map.of("x", 2), false));
    }

    static Stream<Arguments> arrayEqualityProvider() {
        return Stream.of(Arguments.of("Primitive int arrays with identical contents → true", new int[] { 1, 2, 3 }, new int[] { 1, 2, 3 }, true), Arguments.of("Object Integer arrays differing in one element → false", new Integer[] { 1, 2, 3 }, new Integer[] { 1, 2, 4 }, false), Arguments.of("Nested arrays (primitive inside Object array) → true", new Object[] { new int[] { 1, 2 }, "a" }, new Object[] { new int[] { 1, 2 }, "a" }, true));
    }

//     static Stream<Arguments> customObjectProvider() {
//         Person p1 = new Person("Alice", 30);
//         Person p2 = new Person("Alice", 40);
//         SimplePojo sp1 = new SimplePojo(5, "test");
//         SimplePojo sp2 = new SimplePojo(6, "test");
//         return Stream.of(Arguments.of("Person overrides equals (name only) → true", p1, p2, Collections.emptyMap(), true), Arguments.of("Person with IGNORE_CUSTOM_EQUALS → false (age differs)", p1, p2, Map.of(DeepEquals.IGNORE_CUSTOM_EQUALS, true), false), Arguments.of("SimplePojo without custom equals, same fields → true", sp1, new SimplePojo(5, "test"), Collections.emptyMap(), true), Arguments.of("SimplePojo fields differ → false", sp1, sp2, Collections.emptyMap(), false));
//     }

    static Stream<Arguments> specialImmutableProvider() {
        return Stream.of(Arguments.of("Two Date instances with same instant → true", new Date(1633024800000L), new Date(1633024800000L), true), Arguments.of("Identical UUID objects → true", UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), true), Arguments.of("URIs differing by trailing slash → false", URI.create("http://example.com"), URI.create("http://example.com/"), false), Arguments.of("AtomicInteger with same value → true", new AtomicInteger(5), new AtomicInteger(5), true), Arguments.of("AtomicBoolean with different values → false", new AtomicBoolean(true), new AtomicBoolean(false), false));
    }

    static Stream<Arguments> nullElementsInCollectionsProvider() {
        return Stream.of(Arguments.of("Lists with null elements at same positions → true", List.of(null, "a"), List.of(null, "a"), true), Arguments.of("Lists with same elements but different order (null vs \"a\") → false", List.of(null, "a"), List.of("a", null), false));
    }

    /**
     * Basic sanity check – two identical strings are deep‑equal.
     */
//     @Test
//     void testDeepEqualsSimpleStrings() {
//         assertTrue(DeepEquals.deepEquals("hello", "hello", options));
//         assertTrue(DeepEquals.deepEquals("hello", "hello"));
//     }

    /**
     * Verify that the {@code ALLOW_STRINGS_TO_MATCH_NUMBERS} option works.
     */
//     @Test
//     void testAllowStringsToMatchNumbersOption() {
//         // Without the option the comparison must fail.
//         assertFalse(DeepEquals.deepEquals("10", 10, options));
//         // Enable the option – the comparison should succeed.
//         options.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, true);
//         assertTrue(DeepEquals.deepEquals("10", 10, options));
//     }

    /**
     * When a class provides its own {@code equals} method, DeepEquals can be instructed
     * to ignore it and compare fields instead.  This test confirms that behaviour.
     */
//     @Test
//     void testIgnoreCustomEqualsOption() {
//         Person p1 = new Person("Jim Bob", 27);
//         Person p2 = new Person("Jim Bob", 34);
//         // By default DeepEquals will delegate to Person.equals() → true.
//         assertTrue(DeepEquals.deepEquals(p1, p2));
//         // Tell DeepEquals to ignore Person's custom equals implementation.
//         Set<Class<?>> ignoreSet = new HashSet<>();
//         ignoreSet.add(DeepEquals_deepEquals_2_Test.Person.class);
//         options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignoreSet);
//         // Now the comparison must fail because the ages differ.
//         assertFalse(DeepEquals.deepEquals(p1, p2, options));
//         // The diff description should be present in the options map.
//         String diff = (String) options.get(DeepEquals.DIFF);
//         assertNotNull(diff);
//         assertTrue(diff.contains(".age"));
//     }

    /**
     * Verify that the diff information is correctly populated when objects differ.
     */
//     @Test
//     void testDiffOutputWhenNotEqual() {
//         Person p1 = new Person("Alice", 30);
//         Person p2 = new Person("Alice", 31);
//         // Force field‑by‑field comparison (ignore custom equals).
//         Set<Class<?>> ignoreSet = new HashSet<>();
//         ignoreSet.add(DeepEquals_deepEquals_2_Test.Person.class);
//         options.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignoreSet);
//         boolean result = DeepEquals.deepEquals(p1, p2, options);
//         assertFalse(result, "Objects with different ages should not be deep equal");
//         // The options map must contain a non‑empty diff description.
//         Object diffObj = options.get(DeepEquals.DIFF);
//         assertNotNull(diffObj, "Diff entry should be present in options map");
//         String diff = diffObj.toString();
//         assertTrue(diff.contains(".age"), "Diff should reference the differing field 'age'");
//         assertTrue(diff.contains("30"), "Diff should show the expected value");
//         assertTrue(diff.contains("31"), "Diff should show the found value");
//     }

    /**
     * Ensure that circular references do not cause a StackOverflowError and are handled correctly.
     */
//     @Test
//     void testCircularReferenceHandling() {
//         Node a = new Node(1);
//         Node b = new Node(1);
//         // circular reference to itself
//         a.next = a;
//         b.next = b;
//         assertTrue(DeepEquals.deepEquals(a, b, options));
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nullAndIdentityProvider")
//     void testNullAndIdentityHandling(String description, Object a, Object b, Boolean expected) {
//         boolean result = DeepEquals.deepEquals(a, b, options);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("primitiveNumberStringProvider")
//     void testPrimitiveNumberStringMatching(String description, Object a, Object b, Map<String, Object> opts, Boolean expected) {
//         if (opts != null) {
//             options.putAll(opts);
//         }
//         boolean result = DeepEquals.deepEquals(a, b, options);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("collectionEqualityProvider")
//     void testCollectionEquality(String description, Object a, Object b, Boolean expected) {
//         boolean result = DeepEquals.deepEquals(a, b, options);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("arrayEqualityProvider")
//     void testArrayEquality(String description, Object a, Object b, Boolean expected) {
//         boolean result = DeepEquals.deepEquals(a, b, options);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("customObjectProvider")
//     void testCustomObjects(String description, Object a, Object b, Map<String, Object> opts, Boolean expected) {
//         if (opts != null) {
//             options.putAll(opts);
//         }
//         boolean result = DeepEquals.deepEquals(a, b, options);
//         assertEquals(expected, result, description);
//     }

//     @Test
//     void testCyclicReferenceDifferentShape() {
//         class Node {
// 
//             Node next;
// 
//             final String label;
// 
//             Node(String label) {
//                 this.label = label;
//             }
//         }
//         Node a1 = new Node("A");
//         Node b1 = new Node("B");
//         a1.next = b1;
//         b1.next = a1;
//         Node a2 = new Node("A");
//         Node b2 = new Node("B");
//         a2.next = b2;
//         b2.next = a2;
//         assertTrue(DeepEquals.deepEquals(a1, a2, options));
//     }

//     @Test
//     void testDiffCollectionOptionPopulatesPath() {
//         // Provide a mutable list that will receive the diff path.
//         List<String> diffList = new ArrayList<>();
//         options.put(DeepEquals.DIFF, diffList);
//         // Lists differ at index 1.
//         List<Integer> left = List.of(1, 2, 3);
//         List<Integer> right = List.of(1, 4, 3);
//         boolean result = DeepEquals.deepEquals(left, right, options);
//         assertFalse(result, "Lists with a mismatching element must return false");
//         // The diff list should contain at least one entry describing the mismatch.
//         assertFalse(diffList.isEmpty(), "Diff list should be populated with the mismatch path");
//         // Simple sanity check – the entry should reference index 1.
//         assertTrue(diffList.get(0).contains("[1]") || diffList.get(0).contains("1"), "Diff entry should reference the mismatching index");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("specialImmutableProvider")
//     void testSpecialImmutableTypes(String description, Object a, Object b, Boolean expected) {
//         boolean result = DeepEquals.deepEquals(a, b, options);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nullElementsInCollectionsProvider")
//     void testNullElementsInsideCollections(String description, Object a, Object b, Boolean expected) {
//         boolean result = DeepEquals.deepEquals(a, b, options);
//         assertEquals(expected, result, description);
//     }

//     @Test
//     void testNullOptionsMapThrowsNPE() {
//         Map<String, Object> nullMap = null;
//         Integer fiveA = Integer.valueOf(5);
//         Integer fiveB = Integer.valueOf(5);
//         assertThrows(NullPointerException.class, () -> DeepEquals.deepEquals(fiveA, fiveB, nullMap), "Passing a null options map should result in NullPointerException");
//     }
}