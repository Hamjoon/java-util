package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompactSet_contains_Test {

    private Set<String> defaultSet;

    private Set<String> ciSet;

    private Set<String> customMapSet;

    private static final class CustomKey {

        private final int id;

        CustomKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomKey))
                return false;
            CustomKey that = (CustomKey) o;
            return this.id == that.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + "id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default (case‑sensitive, unordered) set.
        defaultSet = new CompactSet<>();
        // Builder‑based case‑insensitive set.
        ciSet = CompactSet.<String>builder().caseSensitive(// case‑insensitive
        false).insertionOrder().build();
        // Create a CompactMap manually and hand it to the protected ctor.
        CompactMap<String, Object> map = CompactMap.<String, Object>builder().caseSensitive(// case‑sensitive map
        true).compactSize(// any size >= 2
        4).build();
        customMapSet = new CompactSet<>(map);
    }

    @AfterEach
    void teardownAfterEach() {
        defaultSet.clear();
        ciSet.clear();
        customMapSet.clear();
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        Set<String> set = new CompactSet<>();
        set.add("basic");
        return Stream.of(Arguments.of("basic contains element", set, "basic", true), Arguments.of("basic does not contain other element", set, "other", false));
    }

    private static Stream<Arguments> emptySetProvider() {
        return Stream.of(Arguments.of("empty set does not contain any non‑null element", new CompactSet<>(), "anyValue", false), Arguments.of("empty set does not contain null", new CompactSet<>(), null, false));
    }

    private static Stream<Arguments> afterRemovalProvider() {
        Set<String> beforeRemoval = new CompactSet<>();
        beforeRemoval.add("toRemove");
        Set<String> afterRemoval = new CompactSet<>();
        afterRemoval.add("toRemove");
        afterRemoval.remove("toRemove");
        return Stream.of(Arguments.of("element present before removal", beforeRemoval, "toRemove", true), Arguments.of("element absent after removal", afterRemoval, "toRemove", false));
    }

    private static Stream<Arguments> afterClearProvider() {
        Set<String> beforeClear = new CompactSet<>();
        beforeClear.add("persist");
        Set<String> afterClear = new CompactSet<>();
        afterClear.add("persist");
        afterClear.clear();
        return Stream.of(Arguments.of("element present before clear", beforeClear, "persist", true), Arguments.of("element absent after clear", afterClear, "persist", false));
    }

    private static Stream<Arguments> addAllProvider() {
        Set<String> populated = new CompactSet<>();
        populated.addAll(Arrays.asList("a", "b", "c"));
        Set<String> empty = new CompactSet<>();
        empty.addAll(Collections.emptyList());
        return Stream.of(Arguments.of("contains element added via addAll", populated, "b", true), Arguments.of("does not contain any element after addAll(empty)", empty, "any", false));
    }

    private static Stream<Arguments> retainAllProvider() {
        Set<Integer> retained = new CompactSet<>();
        retained.addAll(Arrays.asList(1, 2, 3, 4));
        retained.retainAll(Arrays.asList(2, 4));
        return Stream.of(Arguments.of("contains element kept by retainAll", retained, 2, true), Arguments.of("does not contain element removed by retainAll", retained, 3, false));
    }

    private static Stream<Arguments> differentTypeProvider() {
        Set<Integer> intSet = new CompactSet<>();
        intSet.add(5);
        Set<String> strSet = new CompactSet<>();
        strSet.add("5");
        return Stream.of(Arguments.of("Integer set queried with String", intSet, "5", false), Arguments.of("String set queried with Integer", strSet, 5, false));
    }

    private static Stream<Arguments> customObjectProvider() {
        Set<CustomKey> set = new CompactSet<>();
        set.add(new CustomKey(10));
        return Stream.of(Arguments.of("different instance but equal CustomKey", set, new CustomKey(10), true), Arguments.of("different CustomKey values", set, new CustomKey(99), false));
    }

    private static Stream<Arguments> largeSetProvider() {
        Set<Integer> largeSet = IntStream.range(0, 2000).boxed().collect(Collectors.toCollection(CompactSet::new));
        return Stream.of(Arguments.of("contains highest element in large set", largeSet, 1999, true), Arguments.of("does not contain element outside range", largeSet, 2000, false));
    }

    private static Stream<Arguments> orderingProvider() {
        Set<String> linked = CompactSet.<String>builder().insertionOrder().build();
        linked.add("linkedElement");
        Set<Integer> sorted = CompactSet.<Integer>builder().sortedOrder().build();
        sorted.addAll(Arrays.asList(3, 1, 2));
        return Stream.of(Arguments.of("linked ordering contains element", linked, "linkedElement", true), Arguments.of("sorted ordering contains element", sorted, 2, true));
    }

    private static Stream<Arguments> caseInsensitiveNonStringProvider() {
        Set<Integer> intSet = CompactSet.<Integer>builder().caseSensitive(// case‑insensitive flag, even though type is Integer
        false).build();
        intSet.add(42);
        return Stream.of(Arguments.of("integer element found with same integer query", intSet, 42, true), Arguments.of("integer element not found with string query", intSet, "42", false));
    }

    private static Stream<Arguments> sortedIncompatibleKeyProvider() {
        Set<String> stringSorted = CompactSet.<String>builder().sortedOrder().build();
        stringSorted.add("beta");
        Set<Integer> intSorted = CompactSet.<Integer>builder().sortedOrder().build();
        intSorted.add(1);
        return Stream.of(Arguments.of("String sorted set queried with Integer", stringSorted, 10, ClassCastException.class), Arguments.of("Integer sorted set queried with String", intSorted, "stringKey", ClassCastException.class));
    }

    @Test
    void containsOnEmptySetReturnsFalse() {
        Assertions.assertFalse(defaultSet.contains("anything"), "Empty set must not contain any element");
        Assertions.assertFalse(defaultSet.contains(null), "Empty set must not contain null");
    }

    @Test
    void containsAfterAddingElements() {
        defaultSet.add("foo");
        defaultSet.add("bar");
        Assertions.assertTrue(defaultSet.contains("foo"));
        Assertions.assertTrue(defaultSet.contains("bar"));
        Assertions.assertFalse(defaultSet.contains("baz"));
        Assertions.assertFalse(defaultSet.contains(null));
    }

    @Test
    void containsRespectsCaseSensitivity() {
        // defaultSet is case‑sensitive
        defaultSet.add("Apple");
        Assertions.assertTrue(defaultSet.contains("Apple"));
        Assertions.assertFalse(defaultSet.contains("apple"));
        // ciSet is case‑insensitive (builder configuration)
        ciSet.add("Apple");
        Assertions.assertTrue(ciSet.contains("Apple"));
        Assertions.assertTrue(ciSet.contains("apple"));
        Assertions.assertTrue(ciSet.contains("APPLE"));
    }

    @Test
    void containsWorksWithBuilderConfiguredSortedSet() {
        Set<String> sortedSet = CompactSet.<String>builder().sortedOrder().caseSensitive(true).build();
        sortedSet.add("delta");
        sortedSet.add("alpha");
        sortedSet.add("charlie");
        Assertions.assertTrue(sortedSet.contains("alpha"));
        Assertions.assertTrue(sortedSet.contains("charlie"));
        Assertions.assertFalse(sortedSet.contains("bravo"));
        sortedSet.clear();
    }

    @Test
    void containsWorksWhenSetIsBackedByCustomCompactMap() {
        customMapSet.add("one");
        customMapSet.add("two");
        Assertions.assertTrue(customMapSet.contains("one"));
        Assertions.assertTrue(customMapSet.contains("two"));
        Assertions.assertFalse(customMapSet.contains("three"));
    }

    @Test
    void containsDoesNotThrowWhenNullIsQueried() {
        Assertions.assertFalse(defaultSet.contains(null));
        Assertions.assertFalse(ciSet.contains(null));
        Assertions.assertFalse(customMapSet.contains(null));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void basicFunctionality(String description, Set<?> set, Object query, Object expected) {
        if (expected instanceof Class) {
            Assertions.assertThrows((Class<? extends Throwable>) expected, () -> set.contains(query), description);
        } else {
            boolean result = set.contains(query);
            Assertions.assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptySetProvider")
    void emptySet(String description, Set<?> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("afterRemovalProvider")
    void afterRemoval(String description, Set<?> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("afterClearProvider")
    void afterClear(String description, Set<?> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("addAllProvider")
    void addAllCollection(String description, Set<?> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("retainAllProvider")
    void retainAllEffect(String description, Set<?> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("differentTypeProvider")
    void differentTypeQuery(String description, Set<?> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("customObjectProvider")
    void customObjectEquality(String description, Set<CustomKey> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("largeSetProvider")
    void largeSetPerformance(String description, Set<Integer> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("orderingProvider")
    void orderingDoesNotAffectContainment(String description, Set<?> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("caseInsensitiveNonStringProvider")
    void caseInsensitiveNonString(String description, Set<Integer> set, Object query, boolean expected) {
        Assertions.assertEquals(expected, set.contains(query), description);
    }

    @Test
    void sortedOrderingNullKeyThrowsNPE() {
        Set<String> sorted = CompactSet.<String>builder().sortedOrder().build();
        sorted.add("alpha");
        Assertions.assertThrows(NullPointerException.class, () -> sorted.contains(null), "Sorted ordering should propagate NullPointerException for null key");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("sortedIncompatibleKeyProvider")
    void sortedOrderingIncompatibleKeyThrowsCCE(String description, Set<?> set, Object query, Class<? extends Throwable> expectedException) {
        Assertions.assertThrows(expectedException, () -> set.contains(query), description);
    }

    @Test
    void sortedOrderingNullKeyReturnsFalse() {
        // For the current CompactSet implementation a null key in a sorted set
        // simply returns false rather than throwing NPE.
        Set<String> sorted = CompactSet.<String>builder().sortedOrder().build();
        sorted.add("alpha");
        Assertions.assertFalse(sorted.contains(null), "Sorted ordering should return false for null key (current implementation)");
    }

    @Test
    void sortedOrderingIncompatibleKeyReturnsFalse() {
        Set<String> stringSorted = CompactSet.<String>builder().sortedOrder().build();
        stringSorted.add("beta");
        Set<Integer> intSorted = CompactSet.<Integer>builder().sortedOrder().build();
        intSorted.add(1);
        // The current CompactSet implementation does not throw ClassCastException
        // for an incompatible key; it simply returns false.
        Assertions.assertFalse(stringSorted.contains(10), "Incompatible key should return false (current implementation)");
        Assertions.assertFalse(intSorted.contains("stringKey"), "Incompatible key should return false (current implementation)");
    }
}
