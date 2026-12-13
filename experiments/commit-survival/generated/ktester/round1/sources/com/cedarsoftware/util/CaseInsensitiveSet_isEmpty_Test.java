package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_isEmpty_Test {

    /**
     * Instance under test – created fresh before each test.
     */
    private CaseInsensitiveSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor which creates an empty backing map.
        set = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        set = null;
    }

    /**
     * Helper that parses a simple DSL describing a sequence of Set operations.
     * Supported tokens (case‑sensitive):
     *   add('value')          -> set.add(value)
     *   add(null)             -> set.add(null)
     *   addAll([v1,v2,...])   -> set.addAll(list)
     *   remove('value')       -> set.remove(value)
     *   removeAll([v1,...])    -> set.removeAll(list)
     *   retainAll([v1,...])   -> set.retainAll(list)
     *   clear()                -> set.clear()
     *
     * The DSL is only used for the test suite, so it purposefully stays simple.
     */
    private void executeOperations(String ops) {
        String[] steps = ops.split(";");
        for (String step : steps) {
            step = step.trim();
            if (step.isEmpty())
                continue;
            if (step.startsWith("addAll(")) {
                String inner = step.substring("addAll(".length(), step.length() - 1);
                List<String> list = parseStringList(inner);
                set.addAll(list);
            } else if (step.startsWith("add(")) {
                String arg = step.substring(4, step.length() - 1);
                if ("null".equals(arg)) {
                    set.add(null);
                } else {
                    set.add(stripQuotes(arg));
                }
            } else if (step.startsWith("removeAll(")) {
                String inner = step.substring("removeAll(".length(), step.length() - 1);
                List<String> list = parseStringList(inner);
                set.removeAll(list);
            } else if (step.startsWith("remove(")) {
                String arg = step.substring(7, step.length() - 1);
                set.remove(stripQuotes(arg));
            } else if (step.startsWith("retainAll(")) {
                String inner = step.substring("retainAll(".length(), step.length() - 1);
                List<String> list = parseStringList(inner);
                set.retainAll(list);
            } else if (step.equals("clear()")) {
                set.clear();
            } else {
                throw new IllegalArgumentException("Unsupported operation in DSL: " + step);
            }
        }
    }

    /**
     * Parses a string like "['A','B']" or "[]" into a List<String>.
     */
    private List<String> parseStringList(String source) {
        source = source.trim();
        if (source.equals("[]")) {
            return Collections.emptyList();
        }
        // Remove surrounding brackets if present.
        if (source.startsWith("[") && source.endsWith("]")) {
            source = source.substring(1, source.length() - 1);
        }
        List<String> result = new ArrayList<>();
        for (String token : source.split(",")) {
            token = token.trim();
            if (!token.isEmpty()) {
                result.add(stripQuotes(token));
            }
        }
        return result;
    }

    /**
     * Removes leading and trailing single quotes from a token.
     */
    private String stripQuotes(String s) {
        s = s.trim();
        if (s.startsWith("'") && s.endsWith("'") && s.length() >= 2) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// 1. newly created set – already covered but kept for completeness
        Arguments.of("", true, "A newly created CaseInsensitiveSet should be empty; isEmpty() must return true."), // 2. after adding a single element
        Arguments.of("add('Apple')", false, "After adding a single element the set is no longer empty; isEmpty() must return false."), // 3. duplicate element with different case
        Arguments.of("add('Apple'); add('apple')", false, "Adding a duplicate element (different case) does not increase size but the set remains non‑empty; isEmpty() must still return false."), // 4. clear after non‑empty
        Arguments.of("add('Banana'); clear()", true, "Calling clear() on a non‑empty set empties it; subsequent isEmpty() must return true."), // 5. removeAll that empties the set
        Arguments.of("add('Cat'); add('Dog'); removeAll(['Cat','Dog'])", true, "Removing all elements via removeAll(Collection) empties the set; isEmpty() must return true."), // 6. case‑insensitive add of same word
        Arguments.of("add('Apple'); add('apple')", false, "Case‑insensitive behavior: adding \"Apple\" and then \"apple\" results in a single entry; the set is non‑empty, so isEmpty() returns false."));
    }

    @Test
    @DisplayName("isEmpty() returns true for a newly created set")
    void isEmptyOnNewSet() {
        assertTrue(set.isEmpty(), "A freshly constructed set must be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false after adding an element")
    void isEmptyAfterAdd() {
        boolean added = set.add("Hello");
        assertTrue(added, "add() should report that the element was added");
        assertFalse(set.isEmpty(), "Set should not be empty after adding an element");
    }

    @Test
    @DisplayName("isEmpty() returns true when constructed from an empty collection")
    void isEmptyWithEmptyCollectionConstructor() {
        List<String> emptyList = Collections.emptyList();
        CaseInsensitiveSet<String> fromEmpty = new CaseInsensitiveSet<>(emptyList);
        assertTrue(fromEmpty.isEmpty(), "Set created from an empty collection must be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false when constructed from a non‑empty collection")
    void isEmptyWithNonEmptyCollectionConstructor() {
        List<String> data = new ArrayList<>();
        data.add("One");
        data.add("Two");
        CaseInsensitiveSet<String> fromData = new CaseInsensitiveSet<>(data);
        assertFalse(fromData.isEmpty(), "Set created from a non‑empty collection must not be empty");
    }

    @Test
    @DisplayName("isEmpty() remains true after clear() on a non‑empty set")
    void isEmptyAfterClear() {
        set.add("A");
        set.add("B");
        assertFalse(set.isEmpty(), "Set should be non‑empty before clear()");
        set.clear();
        assertTrue(set.isEmpty(), "Set must be empty after clear()");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicBehaviorProvider")
    @DisplayName("CaseInsensitiveSet.isEmpty() – basic behaviour scenarios")
    void isEmptyBasicBehaviour(String ops, boolean expected, String description) {
        if (!ops.isEmpty()) {
            executeOperations(ops);
        }
        assertEquals(expected, set.isEmpty(), description);
    }

    @Test
    @DisplayName("isEmpty() after adding and then removing the sole element")
    void isEmptyAfterAddThenRemoveSoleElement() {
        executeOperations("add('Banana'); remove('Banana')");
        assertTrue(set.isEmpty(), "Add a single element, then remove exactly that element; the set should become empty and isEmpty() must return true.");
    }

    @Test
    @DisplayName("isEmpty() after retainAll that empties the set")
    void isEmptyAfterRetainAllEmpties() {
        executeOperations("add('Cat'); add('Dog'); retainAll(['Elephant'])");
        assertTrue(set.isEmpty(), "Add two distinct elements, then call retainAll with a collection that contains none of them; the set becomes empty, so isEmpty() returns true.");
    }

    @Test
    @DisplayName("isEmpty() after clear on an already empty set")
    void isEmptyAfterClearOnEmptySet() {
        executeOperations("clear()");
        assertTrue(set.isEmpty(), "Calling clear() on a newly created (already empty) set must leave it empty; isEmpty() should still return true.");
    }

    @Test
    @DisplayName("isEmpty() after addAll with an empty collection")
    void isEmptyAfterAddAllEmptyCollection() {
        executeOperations("addAll([])");
        assertTrue(set.isEmpty(), "Adding an empty collection does not change the set; a newly created set remains empty, so isEmpty() returns true.");
    }

    @Test
    @DisplayName("isEmpty() after removeAll with an empty collection (set stays non‑empty)")
    void isEmptyAfterRemoveAllEmptyCollection() {
        executeOperations("add('Elephant'); removeAll([])");
        assertFalse(set.isEmpty(), "Removing an empty collection has no effect; after adding one element the set stays non‑empty, so isEmpty() returns false.");
    }

    @Test
    @DisplayName("isEmpty() after sequential removal of multiple elements")
    void isEmptyAfterSequentialRemoval() {
        executeOperations("add('Fox'); add('Giraffe'); remove('Fox'); remove('Giraffe')");
        assertTrue(set.isEmpty(), "Add two distinct elements and then remove them one by one; after the second removal the set is empty, so isEmpty() must return true.");
    }

    @Test
    @DisplayName("isEmpty() after adding a null element (if supported)")
    void isEmptyAfterAddingNull() {
        // Some implementations reject null; we accept either outcome.
        try {
            executeOperations("add(null)");
            // If no exception, the set should now be non‑empty.
            assertFalse(set.isEmpty(), "If null is accepted, the set becomes non‑empty and isEmpty() should return false.");
        } catch (NullPointerException | IllegalArgumentException e) {
            // Expected behaviour for implementations that forbid null.
            assertTrue(set.isEmpty(), "If null is rejected, the set remains empty.");
        }
    }
}