package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_clear_Test {

    private Set<String> caseInsensitiveSet;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        caseInsensitiveSet = new CaseInsensitiveSet<>();
        // Populate the set with a mixture of strings differing only by case.
        caseInsensitiveSet.add("Apple");
        caseInsensitiveSet.add("banana");
        caseInsensitiveSet.add("Cherry");
        // duplicate in case‑insensitive sense
        caseInsensitiveSet.add("apple");
        // duplicate in case‑insensitive sense
        caseInsensitiveSet.add("BANANA");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        caseInsensitiveSet = null;
    }

    /**
     * Supplies the scenarios for {@link #testClearBehavior(String, Consumer)}.
     *
     * @return a stream of arguments: description + initializer lambda
     */
    private static Stream<Arguments> provideClearScenarios() {
        return Stream.of(// 1. Non‑empty set with distinct elements
        Arguments.of("non‑empty set with distinct elements", (Consumer<Set<String>>) s -> {
            s.add("Alpha");
            s.add("Beta");
            s.add("Gamma");
        }), // 2. Already empty set
        // no‑op; set is already empty
        Arguments.// no‑op; set is already empty
        of(// no‑op; set is already empty
        "already empty set", (Consumer<Set<String>>) Set::clear), // 3. Set containing case‑insensitive duplicates
        Arguments.of("set with case‑insensitive duplicates", (Consumer<Set<String>>) s -> {
            s.add("Apple");
            s.add("apple");
            s.add("BANANA");
            s.add("banana");
        }));
    }

    @Test
    @DisplayName("clear() empties the set and removes all elements")
    void testClearEmptiesSet() {
        // Pre‑condition check: the set should contain the distinct case‑insensitive values.
        assertEquals(3, caseInsensitiveSet.size(), "Pre‑condition: set should contain three distinct elements");
        // When
        caseInsensitiveSet.clear();
        // Then
        assertTrue(caseInsensitiveSet.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, caseInsensitiveSet.size(), "Size should be zero after clear()");
        assertFalse(caseInsensitiveSet.contains("Apple"), "Cleared set should not contain 'Apple'");
        assertFalse(caseInsensitiveSet.contains("banana"), "Cleared set should not contain 'banana'");
        assertFalse(caseInsensitiveSet.contains("Cherry"), "Cleared set should not contain 'Cherry'");
    }

    /**
     * Parameterized test that exercises {@code clear()} under three different
     * pre‑conditions:
     * <ul>
     *   <li>a non‑empty set with distinct elements</li>
     *   <li>an already empty set</li>
     *   <li>a set that contains case‑insensitive duplicates</li>
     * </ul>
     *
     * @param description human‑readable description of the scenario
     * @param initializer a lambda that prepares the set before {@code clear()} is called
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("provideClearScenarios")
    @DisplayName("clear() empties the set under various initial conditions")
    void testClearBehavior(String description, Consumer<Set<String>> initializer) {
        // Arrange – create a fresh instance for each scenario
        Set<String> set = new CaseInsensitiveSet<>();
        initializer.accept(set);
        // Pre‑condition assertions (optional but help document expectations)
        // For the "already empty" scenario we expect size 0; otherwise size > 0.
        if (!description.toLowerCase().contains("already empty")) {
            assertTrue(set.size() > 0, "Pre‑condition: set should not be empty before clear()");
        } else {
            assertEquals(0, set.size(), "Pre‑condition: set should be empty before clear()");
        }
        // Act
        set.clear();
        // Assert – the set must be empty regardless of its prior state
        assertTrue(set.isEmpty(), description + ": set should be empty after clear()");
        assertEquals(0, set.size(), description + ": size should be zero after clear()");
        assertFalse(set.iterator().hasNext(), description + ": iterator should report no further elements after clear()");
    }

    /**
     * Verifies that {@code clear()} correctly empties the set even when an
     * iterator obtained before the call is still in use.
     *
     * The iterator returned by {@link CaseInsensitiveSet} is weakly‑consistent,
     * meaning it should reflect removals that happen after its creation.
     */
    @Test
    @DisplayName("clear() while an iterator is active")
    void testClearWhileIteratorActive() {
        // Arrange – iterator obtained from the pre‑populated set
        Iterator<String> iterator = caseInsensitiveSet.iterator();
        assertTrue(iterator.hasNext(), "Iterator should have at least one element before clear()");
        // consume one element
        String first = iterator.next();
        assertNotNull(first, "First element retrieved by iterator should not be null");
        // Act – clear the set while the iterator is still alive
        caseInsensitiveSet.clear();
        // Assert – the set itself is empty
        assertTrue(caseInsensitiveSet.isEmpty(), "Set should be empty after clear()");
        // Consume any remaining elements the iterator may still hold.
        while (iterator.hasNext()) {
            // discard
            iterator.next();
        }
        // After the iterator is exhausted, next() must throw NoSuchElementException.
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an exhausted iterator should throw NoSuchElementException");
    }
}
