import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.CompactSet;
// <-- added import for CompactMap
import com.cedarsoftware.util.CompactMap;

@ExtendWith(MockitoExtension.class)
class CompactSet_hashCode_Test {

    /**
     * Set under test – created fresh for each test method
     */
    private CompactSet<String> compactSet;

    /**
     * Reference Set that uses the standard JDK implementation
     */
    private Set<String> referenceSet;

    /**
     * Helper class whose {@code hashCode()} is constant but {@code equals()}
     * distinguishes instances by {@code id}.
     */
    class SameHash {

        private final int id;

        SameHash(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof SameHash) && ((SameHash) o).id == id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        compactSet = new CompactSet<>();
        referenceSet = new HashSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no leftover state – not strictly required because a new instance is created for each test
        compactSet.clear();
        referenceSet.clear();
    }

    @Test
    void hashCodeEmptySetMatchesReference() {
        // Both sets are empty
        assertTrue(compactSet.isEmpty());
        assertTrue(referenceSet.isEmpty());
        // JDK HashSet returns 0 for an empty set
        int expected = referenceSet.hashCode();
        assertEquals(expected, compactSet.hashCode(), "hashCode of an empty CompactSet should match that of an empty HashSet");
    }

    @Test
    void hashCodeMatchesReferenceAfterAddingElements() {
        // Add the same elements to both collections
        String[] elements = new String[] { "alpha", "beta", "gamma" };
        compactSet.addAll(Arrays.asList(elements));
        referenceSet.addAll(Arrays.asList(elements));
        int expected = referenceSet.hashCode();
        assertEquals(expected, compactSet.hashCode(), "hashCode should be delegated to the underlying map's keySet, matching a regular Set");
    }

    @Test
    void hashCodeIsConsistentWhenSetIsUnchanged() {
        compactSet.addAll(Arrays.asList("one", "two"));
        int first = compactSet.hashCode();
        int second = compactSet.hashCode();
        int third = compactSet.hashCode();
        assertEquals(first, second, "hashCode should be stable across multiple invocations");
        assertEquals(second, third, "hashCode should remain stable as long as the set does not change");
    }

    @Test
    void hashCodeChangesWhenSetIsModified() {
        compactSet.add("first");
        int before = compactSet.hashCode();
        // Modify the set
        compactSet.add("second");
        int afterAdd = compactSet.hashCode();
        assertNotEquals(before, afterAdd, "hashCode must change after adding a new element");
        // Remove an element and verify change again
        compactSet.remove("first");
        int afterRemove = compactSet.hashCode();
        assertNotEquals(afterAdd, afterRemove, "hashCode must change after removing an element");
    }

    @Test
    void hashCodeIgnoresInsertionOrder() {
        // CompactSet default ordering is unordered; hashCode must be order‑independent
        CompactSet<String> setA = new CompactSet<>();
        CompactSet<String> setB = new CompactSet<>();
        setA.add("x");
        setA.add("y");
        setA.add("z");
        setB.add("z");
        setB.add("x");
        setB.add("y");
        assertEquals(setA.hashCode(), setB.hashCode(), "hashCode of two sets with identical elements must be equal regardless of insertion order");
    }

    @Test
    void hashCodeMatchesReferenceForCaseSensitiveStrings() {
        // Verify that case sensitivity does not affect the contract – each distinct string contributes its own hash
        compactSet.add("Case");
        compactSet.add("case");
        referenceSet.add("Case");
        referenceSet.add("case");
        assertEquals(referenceSet.hashCode(), compactSet.hashCode(), "Case‑sensitive CompactSet should produce the same hashCode as a standard Set with the same elements");
    }

    @Test
    void hashCodeSingleElement() {
        compactSet.add("test");
        assertEquals("test".hashCode(), compactSet.hashCode(), "Hash code of a set with a single element must equal that element's hashCode");
    }

    @Test
    void hashCodeDuplicateAddition() {
        compactSet.add("test");
        // duplicate – set size stays 1
        compactSet.add("test");
        assertEquals("test".hashCode(), compactSet.hashCode(), "Adding the same element twice must not change the hashCode");
    }

    @Test
    void hashCodeSingleNullElement() {
        compactSet.add(null);
        // According to Set.hashCode() contract, null contributes 0
        assertEquals(0, compactSet.hashCode(), "A set containing only null should have hashCode 0");
    }

    @Test
    void hashCodeTwoDistinctElementsOrderIndependent() {
        compactSet.add("a");
        compactSet.add("b");
        // order‑independent sum
        int expected = "a".hashCode() + "b".hashCode();
        assertEquals(expected, compactSet.hashCode(), "Hash code must be the sum of individual element hashCodes, independent of order");
    }

    @Test
    void hashCodeCaseInsensitiveConfiguration() {
        // Builder creates a case‑insensitive set
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(false).build();
        ciSet.add("A");
        // should be considered the same logical element
        ciSet.add("a");
        // The underlying set contains only one element; we can compare with a reference set that has a single entry
        Set<String> ref = new HashSet<>();
        ref.add("a");
        assertEquals(ref.hashCode(), ciSet.hashCode(), "Case‑insensitive set should treat \"A\" and \"a\" as one element for hashCode calculation");
    }

    @Test
    void hashCodeAfterRemovingOnlyElement() {
        compactSet.add("only");
        assertFalse(compactSet.isEmpty());
        compactSet.remove("only");
        assertTrue(compactSet.isEmpty());
        assertEquals(0, compactSet.hashCode(), "After removing the sole element, hashCode must return to 0");
    }

    @Test
    void hashCodeEmptySetWithCustomComparator() {
        // Builder with a custom comparator (reverse order) – still empty
        CompactSet<String> orderedSet = CompactSet.<String>builder().sortedOrder().build();
        assertEquals(0, orderedSet.hashCode(), "Empty set should have hashCode 0 regardless of ordering configuration");
    }

    @Test
    void hashCodeWithNullAndTwoElements() {
        compactSet.add("x");
        compactSet.add("y");
        compactSet.add(null);
        // null contributes 0
        int expected = "x".hashCode() + "y".hashCode();
        assertEquals(expected, compactSet.hashCode(), "Null element must not affect the sum of hash codes");
    }

    @Test
    void hashCodeCustomObjectsWithSameHash() {
        SameHash o1 = new SameHash(1);
        SameHash o2 = new SameHash(2);
        CompactSet<SameHash> set = new CompactSet<>();
        set.add(o1);
        set.add(o2);
        // each contributes its own hash (42 + 42)
        assertEquals(84, set.hashCode(), "Two distinct objects with identical hashCode values should contribute both to the set's hashCode");
    }

    @Test
    void hashCodeInsertionOrderIsOrderIndependent() {
        CompactSet<String> ordered = CompactSet.<String>builder().insertionOrder().build();
        ordered.add("c");
        ordered.add("a");
        ordered.add("b");
        int expected = ("c".hashCode() + "a".hashCode()) + "b".hashCode();
        assertEquals(expected, ordered.hashCode(), "Even with insertion ordering, hashCode must be order‑independent");
    }

    @Test
    void hashCodeAfterClear() {
        compactSet.addAll(Arrays.asList("one", "two", "three"));
        assertFalse(compactSet.isEmpty());
        compactSet.clear();
        assertEquals(0, compactSet.hashCode(), "Clearing a populated set must result in hashCode 0");
    }

    @Test
    void hashCodeAfterRetainAll() {
        compactSet.addAll(Arrays.asList("a", "b", "c"));
        compactSet.retainAll(new HashSet<>(Arrays.asList("b", "c")));
        int expected = "b".hashCode() + "c".hashCode();
        assertEquals(expected, compactSet.hashCode(), "hashCode after retainAll must reflect only the retained elements");
    }

    @Test
    void hashCodeAddAllWithDuplicates() {
        compactSet.addAll(Arrays.asList("a", "a", "b"));
        int expected = "a".hashCode() + "b".hashCode();
        assertEquals(expected, compactSet.hashCode(), "Duplicates supplied to addAll must be ignored for hashCode calculation");
    }

    @Test
    void hashCodeBuilderCaseInsensitiveComplex() {
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(false).build();
        ciSet.add("Hello");
        // duplicate under case‑insensitive config
        ciSet.add("hello");
        ciSet.add("WORLD");
        // The logical elements are "hello" and "world" (lower‑cased)
        int expected = "hello".hashCode() + "world".hashCode();
        assertEquals(expected, ciSet.hashCode(), "Case‑insensitive set should collapse case‑variants before computing hashCode");
    }

    @Test
    void hashCodeStabilityWithoutMutation() {
        compactSet.addAll(Arrays.asList("a", "b"));
        int first = compactSet.hashCode();
        int second = compactSet.hashCode();
        assertEquals(first, second, "Repeated calls to hashCode without mutation must return the same value");
    }

    @Test
    void hashCodeThrowsNPEWhenInternalMapIsNull() throws Exception {
        // Force the private 'map' field to null via reflection
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(compactSet, null);
        assertThrows(NullPointerException.class, compactSet::hashCode, "If the internal map is null, hashCode() should throw NullPointerException");
    }

    @Test
    void hashCodePropagatesRuntimeExceptionFromMapKeySet() throws Exception {
        // Mock CompactMap to throw a RuntimeException from keySet().hashCode()
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> mockMap = mock(CompactMap.class);
        Set<String> mockKeySet = mock(Set.class);
        when(mockMap.keySet()).thenReturn(mockKeySet);
        when(mockKeySet.hashCode()).thenThrow(new RuntimeException("boom"));
        // Inject the mock map
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(compactSet, mockMap);
        RuntimeException ex = assertThrows(RuntimeException.class, compactSet::hashCode, "RuntimeException from the underlying keySet should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void hashCodePropagatesConcurrentModificationExceptionDuringIteration() throws Exception {
        // Mock CompactMap whose keySet iterator throws CME
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> mockMap = mock(CompactMap.class);
        Set<String> mockKeySet = mock(Set.class);
        when(mockMap.keySet()).thenReturn(mockKeySet);
        // iterator() throws CME
        when(mockKeySet.iterator()).thenThrow(new ConcurrentModificationException("concurrent"));
        // Inject the mock map
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(compactSet, mockMap);
        assertThrows(ConcurrentModificationException.class, compactSet::hashCode, "CME thrown during iteration of keySet must propagate out of hashCode()");
    }
}
