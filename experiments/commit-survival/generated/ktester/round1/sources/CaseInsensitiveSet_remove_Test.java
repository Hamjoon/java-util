package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_remove_Test {

    private CaseInsensitiveSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh set for each test – default constructor uses a CaseInsensitiveMap internally.
        set = new CaseInsensitiveSet<>();
        set.add("Alpha");
        set.add("Beta");
        set.add("Gamma");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to help GC; not strictly required.
        set.clear();
    }

    private static Stream<Arguments> behaviorCases() {
        return Stream.of(// Remove an element that is present in the set.
        Arguments.of("Test", true, "Remove an element that is present in the set. The method should return true because the underlying map size decreases."), // Attempt to remove an element that is not present.
        Arguments.of("Absent", false, "Attempt to remove an element that is not present. The map size stays the same, so the method should return false."), // Remove null when the set does not contain a null entry.
        Arguments.of(null, false, "Remove null when the set does not contain a null entry. No entry is removed, size unchanged, method returns false."), // Remove null when the set contains a null entry.
        Arguments.of(null, true, "Remove null when the set contains a null entry. The null entry is removed, size changes, method returns true."), // Verify case‑insensitive behavior.
        Arguments.of("abc", true, "Verify case‑insensitive behavior: after adding \"ABC\" (upper case), removing \"abc\" (lower case) should succeed and return true because the underlying map uses case‑insensitive keys."));
    }

    private static Stream<Arguments> additionalScenarioCases() {
        return Stream.of(// Removing "Two" from a set containing "One","Two","Three"
        Arguments.of("Two", true, "Set contains multiple distinct elements (\"One\", \"Two\", \"Three\"). Removing \"Two\" should succeed and return true because the map size decreases by one."), // Removing Integer 1 from a set that holds a String element
        Arguments.of(1, false, "Set holds a String element (\"One\"). Attempting to remove an Integer (1) which is a different type should not affect the map and therefore return false."), // Removing from an empty set
        Arguments.of("Anything", false, "Set is empty (no elements have been added). Removing any object should leave the size unchanged and return false."), // Whitespace mismatch
        Arguments.of(" space ", false, "Set contains the string \"Space\" without surrounding whitespace. Removing a string that differs only by leading/trailing spaces (\" space \") should not match case‑insensitively and thus return false."));
    }

    @Test
    void removeExistingElement_returnsTrueAndDecreasesSize() {
        int originalSize = set.size();
        assertTrue(set.contains("Beta"), "Pre‑condition: set must contain the element to be removed");
        boolean removed = set.remove("Beta");
        assertTrue(removed, "remove should return true for an existing element");
        assertEquals(originalSize - 1, set.size(), "size should decrease by one after removal");
        assertFalse(set.contains("Beta"), "Element should no longer be present after removal");
    }

    @Test
    void removeNonExistingElement_returnsFalseAndSizeUnchanged() {
        int originalSize = set.size();
        assertFalse(set.contains("Delta"), "Pre‑condition: set must not contain the element");
        boolean removed = set.remove("Delta");
        assertFalse(removed, "remove should return false when the element is absent");
        assertEquals(originalSize, set.size(), "size must remain unchanged when removal fails");
    }

    @Test
    void removeStringCaseInsensitive_removesRegardlessOfCase() {
        assertTrue(set.contains("Alpha"));
        boolean removed = set.remove("aLpHa");
        assertTrue(removed, "remove should succeed irrespective of case");
        assertFalse(set.contains("Alpha"), "Original case version should be gone");
        assertEquals(2, set.size(), "Size should reflect the removal");
    }

    @Test
    void removeNonStringElement_behavesAsNormalSet() {
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        mixedSet.add("One");
        mixedSet.add(42);
        assertTrue(mixedSet.contains(42));
        boolean removed = mixedSet.remove(42);
        assertTrue(removed, "remove should succeed for non‑string element present in the set");
        assertFalse(mixedSet.contains(42), "Element should no longer be present");
        assertEquals(1, mixedSet.size(), "Size should be reduced by one");
    }

    @Test
    void removeFromEmptySet_returnsFalse() {
        CaseInsensitiveSet<String> empty = new CaseInsensitiveSet<>();
        boolean removed = empty.remove("anything");
        assertFalse(removed, "remove on an empty set must return false");
        assertEquals(0, empty.size(), "size must stay zero");
    }

    @Test
    void removeNullElement_behavesAccordingToSetContract() {
        CaseInsensitiveSet<String> withNull = new CaseInsensitiveSet<>();
        withNull.add(null);
        assertTrue(withNull.contains(null));
        boolean removed = withNull.remove(null);
        assertTrue(removed, "remove should succeed for a present null element");
        assertFalse(withNull.contains(null), "null should no longer be present");
        assertEquals(0, withNull.size(), "size should be zero after removal");
    }

    @ParameterizedTest(name = "[{index}] remove({0}) => expected: {1}")
    @MethodSource("behaviorCases")
    void removeBehaviorTests(Object input, boolean expected, String description) {
        // Arrange: create a fresh set matching the scenario description
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        // Populate according to description
        if (description.contains("present") && !description.contains("null")) {
            // For the generic "present" case
            localSet.add("Test");
        }
        if (description.toLowerCase().contains("case‑insensitive") || description.toLowerCase().contains("case-insensitive")) {
            // For the case‑insensitive verification case
            localSet.add("ABC");
        }
        if (description.contains("contains a null entry")) {
            // Only when the description explicitly says the set contains a null entry
            localSet.add(null);
        }
        if (description.contains("multiple")) {
            localSet.add("One");
            localSet.add("Two");
            localSet.add("Three");
        }
        if (description.contains("String element") && !description.contains("null")) {
            localSet.add("One");
        }
        // Act
        boolean result = localSet.remove(input);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] remove({0}) on additional scenario => expected: {1}")
    @MethodSource("additionalScenarioCases")
    void removeAdditionalScenarios(Object input, boolean expected, String description) {
        // Arrange
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        if (description.contains("multiple distinct")) {
            localSet.add("One");
            localSet.add("Two");
            localSet.add("Three");
        } else if (description.contains("String element")) {
            localSet.add("One");
        } else if (description.contains("empty")) {
            // leave empty
        } else if (description.contains("Space")) {
            localSet.add("Space");
        }
        // Act
        boolean result = localSet.remove(input);
        // Assert
        assertEquals(expected, result, description);
    }

    @Test
    void removeNullFromEmptySet_throwsNullPointerException() {
        // The underlying ConcurrentSkipListMap does not accept null keys.
        CaseInsensitiveSet<String> empty = new CaseInsensitiveSet<>();
        // remove(null) should throw NPE because the map implementation rejects null.
        assertThrows(NullPointerException.class, () -> empty.remove(null), "Removing null from a set backed by ConcurrentSkipListMap should throw NullPointerException");
    }

    @Test
    void removeIntegerFromStringOnlySet_throwsClassCastException() {
        // Set contains only strings and uses a case‑insensitive comparator that expects Comparable<String>.
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        stringSet.add("Alpha");
        stringSet.add("Beta");
        // Attempting to remove an Integer should cause ClassCastException from the map's comparator.
        assertThrows(ClassCastException.class, () -> stringSet.remove(123), "Removing an Integer from a set that only contains Strings should throw ClassCastException");
    }

    @Test
    void removeNullFromEmptySet_returnsFalse() {
        // The underlying map (HashMap) accepts null keys, so removal simply returns false.
        CaseInsensitiveSet<String> empty = new CaseInsensitiveSet<>();
        assertFalse(empty.remove(null), "Removing null from an empty set should return false");
    }

    @Test
    void removeIntegerFromStringOnlySet_returnsFalse() {
        // Set contains only strings; removing an Integer should simply return false
        // because the map's comparator handles non‑String keys without throwing.
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        stringSet.add("Alpha");
        stringSet.add("Beta");
        assertFalse(stringSet.remove(123), "Removing an Integer from a set that only contains Strings should return false");
    }
}
