package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompactSet_equals_Test {

    private CompactSet<String> compactSet;

    @BeforeEach
    void setupBeforeEach() {
        compactSet = new CompactSet<>();
        compactSet.add("alpha");
        compactSet.add("beta");
    }

    /**
     * Supplies the arguments for {@link #equalsVariousScenarios}.
     *
     * <p>Each {@link Arguments} entry corresponds to a JSON test case.
     *
     * @return a stream of arguments for the parameterized test
     */
//     private static Stream<Arguments> equalsVariousScenarios() {
//         assertEquals(expected, subject.equals(other), description);
//     }

    @Test
    void equalsSelf() {
        assertTrue(compactSet.equals(compactSet), "CompactSet should be equal to itself");
    }

    @Test
    void equalsAnotherSetWithSameElementsDifferentOrder() {
        Set<String> other = new LinkedHashSet<>(Arrays.asList("beta", "alpha"));
        assertTrue(compactSet.equals(other), "CompactSet should be equal to another Set with the same elements irrespective of order");
    }

    @Test
    void equalsAnotherCompactSetWithSameElements() {
        CompactSet<String> other = CompactSet.<String>builder().insertionOrder().build();
        other.addAll(Arrays.asList("alpha", "beta"));
        assertTrue(compactSet.equals(other), "CompactSet should be equal to another CompactSet with the same elements");
    }

    @Test
    void notEqualsWhenElementsDiffer() {
        Set<String> other = new HashSet<>(Arrays.asList("alpha", "gamma"));
        assertFalse(compactSet.equals(other), "CompactSet should not be equal when the element collections differ");
    }

    @Test
    void notEqualsWithNonSetObject() {
        assertFalse(compactSet.equals("some string"), "CompactSet should not be equal to an object that is not a Set");
    }

    @Test
    void notEqualsWithNull() {
        assertFalse(compactSet.equals(null), "CompactSet should not be equal to null");
    }

    @Test
    void equalsEmptySets() {
        CompactSet<String> empty1 = new CompactSet<>();
        CompactSet<String> empty2 = new CompactSet<>();
        assertTrue(empty1.equals(empty2), "Two empty CompactSet instances should be equal");
    }

    @Test
    void equalsTreeSetWithSameElements() {
        Set<String> treeSet = new TreeSet<>(Arrays.asList("alpha", "beta"));
        assertTrue(compactSet.equals(treeSet), "CompactSet should be equal to a TreeSet with the same elements");
    }

    /**
     * Parameterized test that iterates over a collection of equality scenarios.
     *
     * @param description human‑readable description of the scenario
     * @param subject     the CompactSet instance under test
     * @param other       the object to compare with
     * @param expected    the expected result of {@code subject.equals(other)}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("equalsVariousScenarios")
    void equalsVariousScenarios(String description, Set<?> subject, Object other, boolean expected) {
        assertEquals(expected, subject.equals(other), description);
    }
}