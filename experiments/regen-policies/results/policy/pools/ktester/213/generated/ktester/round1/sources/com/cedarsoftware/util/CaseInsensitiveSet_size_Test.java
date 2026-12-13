package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.ConcurrentSkipListSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_size_Test {

    /**
     * Instance created before each test method.
     */
    private CaseInsensitiveSet<Object> set;

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – the most common usage.
        set = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC and make sure no test leaks state.
        set = null;
    }

    /**
     * Supplies the arguments for {@link #sizeBasicBehavior(String, Consumer, int)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> basicBehaviorProvider() {
        return Stream.of(// 1. Empty set
        org.junit.jupiter.params.provider.Arguments.of("A newly created CaseInsensitiveSet should be empty; size() must return 0.", (Consumer<CaseInsensitiveSet<Object>>) s -> {
        }, // no operation
        0), // 2. After adding a single element
        org.junit.jupiter.params.provider.Arguments.of("After adding a single element, size() should return 1.", (Consumer<CaseInsensitiveSet<Object>>) s -> s.add("single"), 1), // 3. After adding three distinct elements
        org.junit.jupiter.params.provider.Arguments.of("After adding three distinct elements, size() should return 3.", (Consumer<CaseInsensitiveSet<Object>>) s -> {
            s.add("A");
            s.add("B");
            s.add(1);
        }, 3), // 4. Adding a duplicate element (case‑insensitive) must not increase the size
        org.junit.jupiter.params.provider.Arguments.of("Adding a duplicate element (case‑insensitive match) must not increase the size; size() remains 3.", (Consumer<CaseInsensitiveSet<Object>>) s -> {
            s.add("A");
            s.add("B");
            s.add(1);
            s.add("a");
        }, // duplicate of "A"
        3), // 5. Removing one existing element decreases the size by one
        org.junit.jupiter.params.provider.Arguments.of("Removing one existing element decreases the size by one; size() becomes 2.", (Consumer<CaseInsensitiveSet<Object>>) s -> {
            s.add("A");
            s.add("B");
            s.add(1);
            s.remove("b");
        }, // removes "B" case‑insensitively
        2), // 6. Calling clear() empties the set
        org.junit.jupiter.params.provider.Arguments.of("Calling clear() empties the set; size() must return 0.", (Consumer<CaseInsensitiveSet<Object>>) s -> {
            s.add("A");
            s.add("B");
            s.add(1);
            s.clear();
        }, 0), // 7. Adding five distinct elements (including a null if permitted)
        org.junit.jupiter.params.provider.Arguments.of("Adding five distinct elements (including a null if the implementation permits) results in size() returning 5.", (Consumer<CaseInsensitiveSet<Object>>) s -> {
            s.add("One");
            s.add("Two");
            s.add(3);
            s.add(4.0);
            s.add(null);
        }, // assuming null is allowed
        5), // 8. After removing all elements one by one, size() should finally be 0
        org.junit.jupiter.params.provider.Arguments.of("After removing all elements one by one, size() should finally be 0.", (Consumer<CaseInsensitiveSet<Object>>) s -> {
            s.add("A");
            s.add("B");
            s.add(1);
            s.remove("a");
            s.remove("b");
            s.remove(1);
        }, 0));
    }

    @Test
    void sizeReflectsAddsAndRemoves_DefaultConstructor() {
        // initially empty
        assertEquals(0, set.size());
        // add a non‑String element
        assertTrue(set.add(42));
        assertEquals(1, set.size());
        // add a String element
        assertTrue(set.add("Hello"));
        assertEquals(2, set.size());
        // adding the same string with different case must not change size
        assertFalse(set.add("HELLO"));
        assertEquals(2, set.size());
        // remove by original case
        assertTrue(set.remove(42));
        assertEquals(1, set.size());
        // remove by different case
        assertTrue(set.remove("hElLo"));
        assertEquals(0, set.size());
    }

    @Test
    void sizeWorksWithInitialCapacityConstructor() {
        CaseInsensitiveSet<Object> sizedSet = new CaseInsensitiveSet<>(10);
        assertEquals(0, sizedSet.size());
        assertTrue(sizedSet.add("One"));
        assertTrue(sizedSet.add("Two"));
        assertEquals(2, sizedSet.size());
        // duplicate (case‑insensitive) does not increase size
        assertFalse(sizedSet.add("ONE"));
        assertEquals(2, sizedSet.size());
        // clean up
        sizedSet.clear();
        assertEquals(0, sizedSet.size());
    }

    @Test
    void sizeWorksWithMapBackedConstructor() {
        // Backing map is a plain HashMap wrapped by CaseInsensitiveMap.
        CaseInsensitiveSet<String> mapBacked = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new HashMap<>()));
        assertEquals(0, mapBacked.size());
        assertTrue(mapBacked.add("Apple"));
        assertTrue(mapBacked.add("Banana"));
        assertEquals(2, mapBacked.size());
        // case‑insensitive duplicate
        assertFalse(mapBacked.add("apple"));
        assertEquals(2, mapBacked.size());
        // removal with different case
        assertTrue(mapBacked.remove("BANANA"));
        assertEquals(1, mapBacked.size());
    }

    @Test
    void sizeReflectsConcurrentSkipListSetBacking() {
        // Provide a ConcurrentSkipListSet as the source collection – the constructor
        // will select a ConcurrentSkipListMap as the backing map.
        ConcurrentSkipListSet<Object> source = new ConcurrentSkipListSet<>();
        source.add("Alpha");
        source.add(100);
        CaseInsensitiveSet<Object> concurrentSet = new CaseInsensitiveSet<>(source);
        // source already contains two distinct elements
        assertEquals(2, concurrentSet.size());
        // Adding a case‑insensitive duplicate should not affect size
        assertFalse(concurrentSet.add("ALPHA"));
        assertEquals(2, concurrentSet.size());
        // Removing by different case works
        assertTrue(concurrentSet.remove("alpha"));
        assertEquals(1, concurrentSet.size());
    }

    @Test
    void sizeZeroWhenAllElementsRemoved() {
        set.add("X");
        set.add("Y");
        set.add(1);
        assertEquals(3, set.size());
        assertTrue(set.remove("x"));
        assertTrue(set.remove("Y"));
        assertTrue(set.remove(1));
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    /**
     * Basic behaviour of {@code size()} after a series of operations.
     * Each argument supplies a description, an operation to perform on the fresh set,
     * and the expected size after the operation.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicBehaviorProvider")
    void sizeBasicBehavior(String description, Consumer<CaseInsensitiveSet<Object>> operation, int expectedSize) {
        // The set is freshly created by @BeforeEach.
        operation.accept(set);
        assertEquals(expectedSize, set.size(), description);
    }

    @Test
    void sizeAfterAddAllWithCaseInsensitiveDuplicates() {
        // Prepare a collection containing case‑insensitive duplicates.
        List<String> source = Arrays.asList("Apple", "apple", "Banana", "BANANA", "Cherry");
        assertTrue(set.addAll(source));
        // Duplicates should be collapsed to three distinct entries.
        assertEquals(3, set.size(), "addAll should collapse case‑insensitive duplicates");
    }

    @Test
    void sizeAfterRetainAllReducesTheSet() {
        // Initialise the set with three distinct strings.
        set.addAll(Arrays.asList("One", "Two", "Three"));
        // Retain only elements that match (case‑insensitively) the supplied collection.
        assertTrue(set.retainAll(Arrays.asList("two", "FOUR")));
        // Only "Two" should survive.
        assertEquals(1, set.size(), "retainAll should leave only the case‑insensitive match for \"Two\"");
    }

    @Test
    void sizeAfterRemoveAllRemovesMultipleElements() {
        set.addAll(Arrays.asList("A", "B", "C", "D"));
        // Remove a mixture of existing (case‑insensitively) and non‑existing elements.
        assertTrue(set.removeAll(Arrays.asList("b", "D", "e")));
        // Expected remaining elements: "A" and "C".
        assertEquals(2, set.size(), "removeAll should have removed B and D, leaving A and C");
    }

    @Test
    void sizeAfterIteratorRemove() {
        set.addAll(Arrays.asList("x", "y", "z"));
        Iterator<Object> it = set.iterator();
        // Move to the first element and remove it via the iterator.
        it.next();
        it.remove();
        assertEquals(2, set.size(), "Iterator.remove() should delete exactly one element");
    }

    @Test
    void sizeWithHeterogeneousNonStringElements() {
        // Mix different non‑String types and a String that looks like a number.
        // Integer
        set.add(1);
        // Integer
        set.add(2);
        // Double
        set.add(3.0);
        // String, distinct from Integer 1
        set.add("1");
        assertEquals(4, set.size(), "Different runtime types should be treated as distinct entries");
    }

    @Test
    void sizeAfterAddingNullTwice() {
        // First null insertion should succeed.
        assertTrue(set.add(null));
        // Second null insertion must be ignored as a duplicate.
        assertFalse(set.add(null));
        assertEquals(1, set.size(), "Duplicate nulls must be ignored, leaving exactly one entry");
    }

    @Test
    void sizeThrowsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        // Use reflection to corrupt the internal state.
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, null);
        // The size() implementation directly delegates to map.size(), so a NPE is expected.
        assertThrows(NullPointerException.class, set::size, "size() should throw NPE when the backing map is null");
    }
}
