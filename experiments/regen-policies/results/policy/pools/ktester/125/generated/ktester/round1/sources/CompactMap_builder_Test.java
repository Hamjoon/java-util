package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_builder_Test {

    /**
     * Verify that the builder with no configuration returns a functional map.
     */
    @Test
    void testDefaultBuilderCreatesEmptyMap() {
        // Given – a builder with default options
        CompactMap<String, Object> map = CompactMap.<String, Object>builder().build();
        // Then – the map should be non‑null, empty and behave like a normal map
        assertNotNull(map, "Builder should produce a non‑null map");
        assertTrue(map.isEmpty(), "Map should be empty after construction");
        assertEquals(0, map.size(), "Size of a newly built map must be 0");
        // When – adding an entry
        Object previous = map.put("key", "value");
        // Then – the map reflects the addition
        assertNull(previous, "Previous value for a new key must be null");
        assertEquals(1, map.size(), "Size should be 1 after one put");
        assertFalse(map.isEmpty(), "Map should not be empty after insertion");
        assertEquals("value", map.get("key"), "Value retrieved must match the inserted one");
    }

    /**
     * Verify that a builder configured with several options produces a map that respects
     * those options (case‑insensitivity, sorted ordering, custom compact size, single‑value key,
     * and a specific backing map type).
     */
    @Test
    void testBuilderWithCustomOptions() {
        // Given – a builder with custom configuration
        CompactMap<String, Object> map = CompactMap.<String, Object>builder().// case‑insensitive keys
        caseSensitive(false).// keys sorted naturally
        sortedOrder().// small compact size to trigger backing map early
        compactSize(5).// special single‑value key
        singleValueKey("id").// explicit backing map type compatible with sorted ordering
        mapType(TreeMap.class).build();
        // Then – the map should be usable and respect case‑insensitivity
        assertNotNull(map);
        assertTrue(map.isEmpty());
        map.put("Key", 1);
        // Because the map is case‑insensitive, a different case should retrieve the same entry
        assertEquals(1, map.get("key"), "Map should treat keys case‑insensitively");
        // Adding more entries to test sorted ordering
        map.put("b", 2);
        map.put("a", 3);
        // The keySet should be sorted alphabetically: a, b, Key
        List<String> expectedOrder = Arrays.asList("a", "b", "Key");
        List<String> actualOrder = new ArrayList<>();
        for (String k : map.keySet()) {
            actualOrder.add(k);
        }
        assertEquals(expectedOrder, actualOrder, "Keys should be returned in sorted order");
        // Verify that the compact size option does not break normal map behaviour
        assertEquals(3, map.size());
        // Verify that the single‑value key does not interfere with normal entries
        map.put("id", "single");
        assertEquals("single", map.get("ID"), "Single‑value key should also be case‑insensitive");
        assertEquals(4, map.size());
    }

    /**
     * Ensure that the builder can be used without an explicit type witness when the
     * generic type can be inferred from the variable declaration.
     */
    @Test
    void testBuilderWithoutExplicitTypeWitness() {
        // Given – a raw builder reference (type inference from variable)
        CompactMap.Builder<String, Integer> builder = CompactMap.builder();
        // When – configuring the builder
        CompactMap<String, Integer> map = builder.insertionOrder().compactSize(10).build();
        // Then – the map should respect insertion order
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);
        Iterator<String> it = map.keySet().iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * The static {@code builder()} method must return a non‑null Builder instance.
     */
    @Test
    void builderReturnsNonNullInstance() {
        // When
        CompactMap.Builder<String, String> builder = CompactMap.builder();
        // Then
        assertNotNull(builder, "CompactMap.builder() should never return null");
    }

    /**
     * Two successive calls to {@code CompactMap.builder()} must produce distinct Builder objects.
     */
    @Test
    void successiveBuilderCallsYieldDistinctInstances() {
        // When
        CompactMap.Builder<String, String> builder1 = CompactMap.builder();
        CompactMap.Builder<String, String> builder2 = CompactMap.builder();
        // Then
        assertNotSame(builder1, builder2, "Each call to CompactMap.builder() should return a fresh Builder instance");
    }

    /**
     * The object returned by {@code CompactMap.builder()} should be an instance of the
     * expected inner static Builder class (i.e., {@code CompactMap$Builder}).
     */
    @Test
    void builderIsInstanceOfInnerStaticBuilderClass() {
        // When
        CompactMap.Builder<String, String> builder = CompactMap.builder();
        // Then
        Class<?> builderClass = builder.getClass();
        // The generated class name contains "$Builder". Using contains to avoid
        // dependence on the exact package‑private naming scheme.
        assertTrue(builderClass.getName().contains("$Builder"), "Builder instance should be of the inner static class CompactMap$Builder");
    }

    /**
     * A map built with the default Builder configuration must be empty initially.
     */
    @Test
    void mapBuiltWithDefaultBuilderIsInitiallyEmpty() {
        // When
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().build();
        // Then
        assertNotNull(map, "Map built by default builder must not be null");
        assertEquals(0, map.size(), "Newly built map should have size 0");
        assertTrue(map.isEmpty(), "Newly built map should be empty");
    }

    /**
     * Two successive {@code build()} calls on the same Builder must produce distinct map instances.
     */
    @Test
    void sameBuilderProducesDistinctMapsOnSuccessiveBuilds() {
        // Given
        CompactMap.Builder<String, Integer> builder = CompactMap.builder();
        // When
        CompactMap<String, Integer> map1 = builder.build();
        CompactMap<String, Integer> map2 = builder.build();
        // Then
        assertNotSame(map1, map2, "Calling build() twice on the same Builder should return two different CompactMap instances");
    }

    /**
     * Builders created separately must each produce their own distinct map instances.
     */
    @Test
    void separateBuildersProduceDistinctMaps() {
        // Given
        CompactMap.Builder<String, Integer> builderA = CompactMap.builder();
        CompactMap.Builder<String, Integer> builderB = CompactMap.builder();
        // When
        CompactMap<String, Integer> mapA = builderA.build();
        CompactMap<String, Integer> mapB = builderB.build();
        // Then
        assertNotSame(mapA, mapB, "Maps built from different Builder instances must be distinct objects");
    }
}
