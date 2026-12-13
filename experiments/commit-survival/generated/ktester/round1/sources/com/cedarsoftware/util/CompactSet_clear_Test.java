package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
// <-- added import
import java.util.function.Consumer;

class CompactSet_clear_Test {

    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference; helps GC in larger test suites.
        set = null;
    }

    /**
     * Asserts that the supplied set is completely empty.
     */
    private static void assertCompletelyEmpty(CompactSet<?> s) {
        assertTrue(s.isEmpty(), "Set should be empty");
        assertEquals(0, s.size(), "Size should be 0");
        assertFalse(s.iterator().hasNext(), "Iterator should have no elements");
    }

    /**
     * Provides the various scenarios described in the JSON “CompactSet.clear() behavior” group.
     */
    private static Stream<Arguments> clearBehaviorProvider() {
        return Stream.of(// 1. newly created set
        Arguments.of("newly created set", (Consumer<CompactSet<String>>) s -> {
        }, // no preparation
        (Consumer<CompactSet<String>>) s -> {
        }, // after clear we only need the generic empty assertions
        Collections.emptyList()), // 2. single element added
        Arguments.of("single element added", (Consumer<CompactSet<String>>) s -> s.add("A"), (Consumer<CompactSet<String>>) s -> {
            assertFalse(s.contains("A"), "Set must not contain the element added before clear");
        }, List.of("A")), // 3. multiple distinct elements (including a duplicate)
        Arguments.of("multiple elements with duplicate", (Consumer<CompactSet<String>>) s -> {
            s.add("X");
            s.add("Y");
            s.add("X");
        }, // duplicate, should be ignored by Set semantics
        (Consumer<CompactSet<String>>) s -> {
            assertFalse(s.contains("X"), "Set must not contain 'X' after clear");
            assertFalse(s.contains("Y"), "Set must not contain 'Y' after clear");
        }, List.of("X", "Y")), // 4. add elements then remove some (set stays non‑empty) before clear
        Arguments.of("add then remove some elements", (Consumer<CompactSet<String>>) s -> {
            s.addAll(Arrays.asList("A", "B", "C"));
            s.remove("A");
            s.remove("C");
        }, // left only "B"
        (Consumer<CompactSet<String>>) s -> {
            assertFalse(s.contains("A"));
            assertFalse(s.contains("C"));
            assertFalse(s.contains("B"));
        }, // only "B" remains before the explicit clear in the test
        List.of("B")), // 5. clear called twice in a row (first clear after some adds)
        Arguments.of("clear called twice consecutively", (Consumer<CompactSet<String>>) s -> {
            s.add("Z");
            s.clear();
        }, // first clear, empties the set
        (Consumer<CompactSet<String>>) s -> {
        }, // second clear is performed by the test itself, nothing extra to verify
        Collections.// set is already empty after the preparation
        emptyList()));
    }

    @Test
    @DisplayName("clear on a newly created set leaves it empty")
    void testClearOnEmptySet() {
        // given: a freshly constructed CompactSet (already empty)
        assertTrue(set.isEmpty(), "Set should be empty before clear");
        assertEquals(0, set.size(), "Size should be 0 before clear");
        // when: clear is invoked
        set.clear();
        // then: the set remains empty
        assertTrue(set.isEmpty(), "Set should still be empty after clear");
        assertEquals(0, set.size(), "Size should still be 0 after clear");
        assertFalse(set.iterator().hasNext(), "Iterator should have no elements after clear");
    }

    @Test
    @DisplayName("clear removes all previously added elements")
    void testClearRemovesElements() {
        // given: a set populated with several distinct elements
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));
        assertEquals(3, set.size(), "Pre‑condition: set should contain 3 elements");
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
        // when: clear is invoked
        set.clear();
        // then: the set reports empty and contains none of the prior elements
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertEquals(0, set.size(), "Size should be 0 after clear");
        assertFalse(set.contains("alpha"));
        assertFalse(set.contains("beta"));
        assertFalse(set.contains("gamma"));
        assertFalse(set.iterator().hasNext(), "Iterator should have no elements after clear");
    }

    @Test
    @DisplayName("clear works after adding a null element")
    void testClearAfterAddingNull() {
        // given: a set with a null element
        set.add(null);
        assertEquals(1, set.size(), "Set should contain the null element");
        assertTrue(set.contains(null));
        // when: clear is called
        set.clear();
        // then: the set is empty and does not contain null
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertEquals(0, set.size(), "Size should be 0 after clear");
        assertFalse(set.contains(null));
    }

    @Test
    @DisplayName("clear can be called repeatedly without side effects")
    void testRepeatedClearCalls() {
        // given: a set with some elements
        set.addAll(Collections.singletonList("single"));
        assertEquals(1, set.size());
        // when: clear is called multiple times
        set.clear();
        // second call
        set.clear();
        // third call
        set.clear();
        // then: the set remains empty
        assertTrue(set.isEmpty(), "Set should stay empty after repeated clears");
        assertEquals(0, set.size(), "Size should stay 0 after repeated clears");
    }

    @ParameterizedTest(name = "[{index}] clear behavior – {0}")
    @MethodSource("clearBehaviorProvider")
    @DisplayName("clear() behavior driven by JSON scenarios")
    void testClearBehavior(String description, Consumer<CompactSet<String>> setup, Consumer<CompactSet<String>> postClearAssertions, List<String> addedElements) {
        // given: a freshly created set, then apply the scenario‑specific preparation
        setup.accept(set);
        // verify that the set size matches the number of elements we expect to be present
        assertEquals(addedElements.size(), set.size(), "Pre‑condition size mismatch for scenario: " + description);
        // sanity check that the elements we think we added are indeed present
        addedElements.forEach(e -> assertTrue(set.contains(e) || e == null, "Pre‑condition: element '" + e + "' should be present before clear"));
        // when: clear is invoked (once; the scenario may have already called clear once)
        set.clear();
        // then: generic empty assertions + scenario‑specific checks
        assertCompletelyEmpty(set);
        postClearAssertions.accept(set);
    }
}
