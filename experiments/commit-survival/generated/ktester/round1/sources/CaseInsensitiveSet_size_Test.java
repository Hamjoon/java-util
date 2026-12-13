package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_size_Test {

    /**
     * Per‑test initialization – create a fresh set for each test.
     */
    private CaseInsensitiveSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        set = new CaseInsensitiveSet<>();
    }

    // Example of a parameterized source – currently unused but kept for reference.
    static Stream<Arguments> duplicateAddProvider() {
        return Stream.of(Arguments.of("Foo", "foo"), Arguments.of("Bar", "BAR"));
    }

    @Test
    @DisplayName("size() on a newly created set returns 0")
    void sizeOnEmptySet() {
        assertEquals(0, set.size(), "A newly created set should be empty");
    }

    @Test
    @DisplayName("size() reflects the number of distinct elements added")
    void sizeAfterAddingElements() {
        assertTrue(set.add("Apple"));
        assertTrue(set.add("Banana"));
        assertTrue(set.add("Cherry"));
        assertEquals(3, set.size(), "Size should match number of distinct elements added");
    }

    @Test
    @DisplayName("size() treats strings case‑insensitively")
    void sizeWithCaseInsensitiveStrings() {
        assertTrue(set.add("Hello"));
        // Adding the same word with different case must not increase the size
        assertFalse(set.add("hello"));
        assertEquals(1, set.size(), "Case‑insensitive duplicate should not increase size");
    }

    @Test
    @DisplayName("size() after construction with a collection respects case‑insensitivity")
    void sizeWhenConstructedFromCollection() {
        List<String> source = new ArrayList<>();
        source.add("One");
        source.add("Two");
        // duplicate of "One" with different case
        source.add("ONE");
        source.add("three");
        CaseInsensitiveSet<String> fromCollection = new CaseInsensitiveSet<>(source);
        assertEquals(3, fromCollection.size(), "Constructor should deduplicate case‑insensitively");
    }

    @Test
    @DisplayName("size() decreases after removal of an element")
    void sizeAfterRemoval() {
        set.add("Alpha");
        set.add("Beta");
        assertEquals(2, set.size());
        assertTrue(set.remove("Alpha"));
        assertEquals(1, set.size(), "Size should decrement after successful removal");
    }

    @Test
    @DisplayName("size() becomes 0 after clear()")
    void sizeAfterClear() {
        set.add("X");
        set.add("Y");
        set.add("Z");
        assertEquals(3, set.size());
        set.clear();
        assertEquals(0, set.size(), "Size should be zero after clear()");
    }

    @Test
    @DisplayName("size after adding null (if supported) – expect NullPointerException")
    void sizeAfterAddingNull() {
        // The contract of CaseInsensitiveSet is not explicit about null handling.
        // The test assumes a NullPointerException is thrown and size stays unchanged.
        NullPointerException npe = assertThrows(NullPointerException.class, () -> set.add(null), "Adding null should throw NullPointerException");
        assertNotNull(npe);
        assertEquals(0, set.size(), "Size must remain 0 after failed null insertion");
    }

    @Test
    @DisplayName("size after adding a single element")
    void sizeAfterAddingSingleElement() {
        assertTrue(set.add("alpha"));
        assertEquals(1, set.size(), "After adding one element size should be 1");
    }

    @Test
    @DisplayName("size after adding multiple distinct elements")
    void sizeAfterAddingMultipleDistinctElements() {
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertTrue(set.add("three"));
        assertEquals(3, set.size(), "Distinct elements should increase size accordingly");
    }

    @Test
    @DisplayName("size after adding a duplicate element")
    void sizeAfterAddingDuplicateElement() {
        assertTrue(set.add("dup"));
        assertFalse(set.add("dup"));
        assertEquals(1, set.size(), "Duplicate addition must not change size");
    }

    @Test
    @DisplayName("size after adding case‑insensitive duplicate strings")
    void sizeAfterAddingCaseInsensitiveDuplicate() {
        assertTrue(set.add("Test"));
        assertFalse(set.add("test"));
        assertEquals(1, set.size(), "Case‑insensitive duplicate must not change size");
    }

    @Test
    @DisplayName("size after removing an existing element")
    void sizeAfterRemovingExistingElement() {
        set.add("removeMe");
        assertTrue(set.remove("removeMe"));
        assertEquals(0, set.size(), "Set should be empty after removing the only element");
    }

    @Test
    @DisplayName("size after removing a non‑existent element")
    void sizeAfterRemovingNonExistentElement() {
        set.add("a");
        set.add("b");
        assertFalse(set.remove("c"));
        assertEquals(2, set.size(), "Size must stay unchanged when removal fails");
    }

    @Test
    @DisplayName("size after clear() on a populated set")
    void sizeAfterClearPopulated() {
        set.addAll(Arrays.asList("p", "q", "r"));
        assertEquals(3, set.size());
        set.clear();
        assertEquals(0, set.size(), "clear() must reset size to 0");
    }

    @Test
    @DisplayName("size after addAll with a collection containing duplicates")
    void sizeAfterAddAllWithDuplicates() {
        // "x" and "y" case‑insensitive duplicates
        List<String> list = Arrays.asList("x", "y", "x", "Y");
        set.addAll(list);
        assertEquals(2, set.size(), "addAll should deduplicate case‑insensitively");
    }

    @Test
    @DisplayName("size after retainAll with a subset")
    void sizeAfterRetainAllSubset() {
        set.addAll(Arrays.asList("a", "b", "c"));
        // retain only "A" and "b" (case‑insensitive)
        boolean changed = set.retainAll(Arrays.asList("A", "b"));
        assertTrue(changed, "retainAll should report a change");
        assertEquals(2, set.size(), "Resulting size after retainAll should be 2");
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertFalse(set.contains("c"));
    }

    @Test
    @DisplayName("size after removeAll with some matching elements")
    void sizeAfterRemoveAllSomeMatches() {
        set.addAll(Arrays.asList("keep", "drop", "DROP"));
        // removeAll should delete both "drop" entries (case‑insensitive)
        boolean changed = set.removeAll(Collections.singleton("drop"));
        assertTrue(changed, "removeAll should report a change when elements are removed");
        assertEquals(1, set.size(), "Only the non‑matching element should remain");
        assertTrue(set.contains("keep"));
    }

    @Test
    @DisplayName("size when internal map is null – expect NullPointerException")
    void sizeWhenInternalMapIsNull() throws Exception {
        // Use reflection to set the private 'map' field to null.
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, null);
        // The method should now throw NPE because it dereferences the null map.
        assertThrows(NullPointerException.class, set::size, "Calling size() with a null internal map should throw NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("duplicateAddProvider")
    @DisplayName("size does not increase when adding case‑insensitive duplicates (parameterized)")
    void sizeDoesNotIncreaseWithCaseInsensitiveDuplicates(String first, String second) {
        assertTrue(set.add(first));
        assertFalse(set.add(second));
        assertEquals(1, set.size(), "Adding '" + second + "' after '" + first + "' must not increase size");
    }
}