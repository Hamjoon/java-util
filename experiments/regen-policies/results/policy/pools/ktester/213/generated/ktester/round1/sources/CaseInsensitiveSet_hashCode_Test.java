package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_hashCode_Test {

    /* -----------------------------------------------------------------
     * Helper classes used by the tests
     * ----------------------------------------------------------------- */
    private static final class BadHash {
        @Override
        public int hashCode() {
            throw new IllegalStateException("bad hash");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /* -----------------------------------------------------------------
     * Parameter provider for the parametrized test
     * ----------------------------------------------------------------- */
    private static Stream<Arguments> simpleHashProvider() {
        return Stream.of(
                Arguments.of(new String[] {}, 0, "empty set"),
                Arguments.of(new String[] { "test" }, "test".hashCode(), "single element"),
                Arguments.of(new String[] { "a", "b", "c" },
                        "a".hashCode() + "b".hashCode() + "c".hashCode(),
                        "three distinct elements")
        );
    }

    /* -----------------------------------------------------------------
     * Actual test cases
     * ----------------------------------------------------------------- */
    @Test
    void hashCodeMatchesStandardSet_defaultConstructor() {
        CaseInsensitiveSet<Object> cis = new CaseInsensitiveSet<>();
        cis.add("One");
        cis.add("two");
        cis.add("THREE");
        Set<Object> expected = new HashSet<>(Arrays.asList("One", "two", "THREE"));
        assertEquals(expected.hashCode(), cis.hashCode(),
                "hashCode() should equal the hash code of a regular Set with the same effective elements");
    }

    @Test
    void hashCodeIgnoresDuplicateStringsDifferentCase() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        cis.add("Hello");
        cis.add("hello");
        cis.add("HELLO");
        Set<String> expected = Collections.singleton("Hello");
        assertEquals(expected.hashCode(), cis.hashCode(),
                "hashCode() must reflect only the unique element that survived case‑insensitive insertion");
    }

    @Test
    void hashCodeWithCustomBackingMap_preservesContract() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>(
                Collections.emptySet(),
                new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
        cis.addAll(Arrays.asList("Apple", "banana", "Cherry"));
        Set<String> expected = new HashSet<>(Arrays.asList("Apple", "banana", "Cherry"));
        assertEquals(expected.hashCode(), cis.hashCode(),
                "hashCode() must be consistent regardless of the backing map implementation");
    }

    @Test
    void hashCodeChangesWhenSetMutates() {
        CaseInsensitiveSet<Integer> cis = new CaseInsensitiveSet<>();
        cis.add(1);
        cis.add(2);
        cis.add(3);
        Set<Integer> reference = new HashSet<>(Arrays.asList(1, 2, 3));
        assertEquals(reference.hashCode(), cis.hashCode(), "Initial hashCode should match reference set");

        cis.remove(2);
        reference.remove(2);
        assertEquals(reference.hashCode(), cis.hashCode(),
                "hashCode after removal must match updated reference set");

        cis.add(4);
        reference.add(4);
        assertEquals(reference.hashCode(), cis.hashCode(),
                "hashCode after addition must match updated reference set");
    }

    @Test
    void hashCodeConsistentAcrossDifferentConstructorsWithSameElements() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.addAll(Arrays.asList("One", "Two", "Three"));

        List<String> source = Arrays.asList("ONE", "two", "THREE");
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>(source);

        assertEquals(set1, set2, "Both sets should be equal after case‑insensitive insertion");
        assertEquals(set1.hashCode(), set2.hashCode(),
                "hashCode must be identical for equal sets created via different constructors");
    }

    @Test
    void hashCodeEmptySet_isZero() {
        CaseInsensitiveSet<Object> cis = new CaseInsensitiveSet<>();
        assertEquals(0, cis.hashCode(),
                "An empty CaseInsensitiveSet should have hash code 0 (same as an empty HashSet)");
    }

    @Test
    void hashCodeSingleElement_matchesElementHash() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        cis.add("test");
        assertEquals("test".hashCode(), cis.hashCode(),
                "Hash code of a set with a single element must equal the element's hash code");
    }

    @Test
    void hashCodeThreeDistinctElements_matchesSumOfHashes() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        cis.add("a");
        cis.add("b");
        cis.add("c");
        int expected = "a".hashCode() + "b".hashCode() + "c".hashCode();
        assertEquals(expected, cis.hashCode(),
                "Hash code must be the sum of the hash codes of distinct elements");
    }

    @Test
    void hashCodeDuplicateCaseInsensitive_usesFirstInsertedCanonical() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        cis.add("Hello");
        cis.add("hello");
        int expected = "hello".hashCode();
        assertEquals(expected, cis.hashCode(),
                "When duplicates differ only by case, hashCode should reflect the canonical representation");
    }

    @Test
    void hashCodeAddNull_throwsNullPointerException() {
        CaseInsensitiveSet<Object> cis = new CaseInsensitiveSet<>();
        assertThrows(NullPointerException.class, () -> cis.add(null),
                "Adding a null element is expected to throw NullPointerException");
    }

    @Test
    void hashCodeAfterRemoval_matchesRemainingElement() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        cis.add("Apple");
        cis.add("banana");
        cis.remove("Apple");
        assertEquals("banana".hashCode(), cis.hashCode(),
                "After removing \"Apple\", hashCode should equal hash of the remaining element");
    }

    @Test
    void hashCodeMixedCaseElements_correctSum() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        cis.add("Cat");
        cis.add("cat");
        cis.add("Dog");
        int expected = "cat".hashCode() + "Dog".hashCode();
        assertEquals(expected, cis.hashCode(),
                "Hash code must sum canonical \"cat\" and \"Dog\"");
    }

    @Test
    void hashCodeAfterAddAllCollection_caseInsensitive() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        List<String> source = Arrays.asList("x", "Y", "z");
        cis.addAll(source);
        int expected = "x".hashCode() + "y".hashCode() + "z".hashCode();
        assertEquals(expected, cis.hashCode(),
                "addAll should respect case‑insensitivity and hashCode must reflect canonical values");
    }

    @Test
    void hashCodeAfterClear_isZero() {
        CaseInsensitiveSet<Integer> cis = new CaseInsensitiveSet<>();
        cis.addAll(Arrays.asList(1, 2, 3));
        cis.clear();
        assertEquals(0, cis.hashCode(),
                "After clear() the set is empty and hashCode must be 0");
    }

    @Test
    void hashCodeAfterRetainAll_correctElements() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        cis.addAll(Arrays.asList("a", "b", "c", "d"));
        cis.retainAll(Arrays.asList("b", "c", "e"));
        int expected = "b".hashCode() + "c".hashCode();
        assertEquals(expected, cis.hashCode(),
                "retainAll should keep only the specified elements and hashCode must reflect them");
    }

    @Test
    void hashCodeNonStringElements_sumOfIntegerHashes() {
        CaseInsensitiveSet<Integer> cis = new CaseInsensitiveSet<>();
        cis.addAll(Arrays.asList(1, 2, 3));
        int expected = 1 + 2 + 3;
        assertEquals(expected, cis.hashCode(),
                "Non‑String elements are treated normally; hashCode is the sum of their hashes");
    }

    @Test
    void hashCodeDuplicateNonStringElements_ignored() {
        CaseInsensitiveSet<Integer> cis = new CaseInsensitiveSet<>();
        cis.add(1);
        cis.add(1);
        assertEquals(1, cis.hashCode(),
                "Duplicate non‑String elements are ignored, leaving a single hash contribution");
    }

    @Test
    void hashCodeAfterRemoveAll_becomesZero() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        cis.addAll(Arrays.asList("m", "n"));
        cis.removeAll(Arrays.asList("m", "n"));
        assertEquals(0, cis.hashCode(),
                "When all elements are removed, hashCode must be 0");
    }

    @Test
    void hashCodeSuccessiveModifications_reflectsCurrentState() {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        cis.add("p");
        assertEquals("p".hashCode(), cis.hashCode(),
                "Hash after first addition should equal hash of \"p\"");
        cis.clear();
        assertEquals(0, cis.hashCode(),
                "After clear() the hash must be 0 again");
    }

    @Test
    void hashCodeWhenElementHashThrowsException_propagates() {
        CaseInsensitiveSet<BadHash> cis = new CaseInsensitiveSet<>();
        cis.add(new BadHash()); // add succeeds; hashCode not used yet
        assertThrows(IllegalStateException.class, cis::hashCode,
                "Exception from an element's hashCode should propagate");
    }

    @Test
    void hashCodeWithInternalNullMap_throwsNullPointerException() throws Exception {
        CaseInsensitiveSet<Object> cis = new CaseInsensitiveSet<>();
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(cis, null);
        assertThrows(NullPointerException.class, cis::hashCode,
                "If the internal map is null, hashCode() should throw NullPointerException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("simpleHashProvider")
    void hashCodeParameterized(String[] elements, int expected, String description) {
        CaseInsensitiveSet<String> cis = new CaseInsensitiveSet<>();
        Collections.addAll(cis, elements);
        assertEquals(expected, cis.hashCode(),
                () -> "Parameterized test – " + description);
    }
}