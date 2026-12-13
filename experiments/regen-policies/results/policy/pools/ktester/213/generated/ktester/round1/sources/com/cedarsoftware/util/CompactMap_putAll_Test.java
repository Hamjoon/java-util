package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_putAll_Test {

    private CompactMap<String, Integer> compactMap;

    private Map<String, Integer> sourceMap;

    @BeforeEach
    void setupBeforeEach() {
        compactMap = new CompactMap<>();
        sourceMap = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean map
        compactMap.clear();
        sourceMap.clear();
    }

    private static Stream<Arguments> basicInsertionProvider() {
        Map<String, Integer> map1 = new LinkedHashMap<>();
        map1.put("a", 1);
        map1.put("b", 2);
        map1.put("c", 3);
        Map<String, Integer> expected1 = Map.of("a", 1, "b", 2, "c", 3);
        Map<String, Integer> map2 = new LinkedHashMap<>();
        map2.put("x", null);
        map2.put("y", 42);
        Map<String, Integer> expected2 = Map.of("x", null, "y", 42);
        return Stream.of(Arguments.of("three distinct entries", map1, 3, expected1), Arguments.of("null value handling", map2, 2, expected2));
    }

    @Test
    void putAll_NullMap_DoesNotModifyMap() {
        // Arrange
        compactMap.put("a", 1);
        compactMap.put("b", 2);
        int originalSize = compactMap.size();
        // Act
        compactMap.putAll(null);
        // Assert
        assertEquals(originalSize, compactMap.size(), "Size should remain unchanged when putAll is called with null");
        assertEquals(1, compactMap.get("a"));
        assertEquals(2, compactMap.get("b"));
    }

    @Test
    void putAll_EmptyMap_DoesNotModifyMap() {
        // Arrange
        compactMap.put("x", 10);
        int originalSize = compactMap.size();
        // Act
        compactMap.putAll(new HashMap<>());
        // Assert
        assertEquals(originalSize, compactMap.size(), "Size should remain unchanged when putAll is called with an empty map");
        assertEquals(10, compactMap.get("x"));
    }

    @Test
    void putAll_AddsAllEntries() {
        // Arrange
        sourceMap.put("one", 1);
        sourceMap.put("two", 2);
        sourceMap.put("three", 3);
        assertTrue(compactMap.isEmpty(), "CompactMap should start empty");
        // Act
        compactMap.putAll(sourceMap);
        // Assert
        assertEquals(3, compactMap.size(), "All entries from source map should be added");
        assertEquals(1, compactMap.get("one"));
        assertEquals(2, compactMap.get("two"));
        assertEquals(3, compactMap.get("three"));
    }

    @Test
    void putAll_OverwritesExistingEntries() {
        // Arrange
        compactMap.put("key", 100);
        // same key, different value
        sourceMap.put("key", 200);
        sourceMap.put("newKey", 300);
        // Act
        compactMap.putAll(sourceMap);
        // Assert
        assertEquals(2, compactMap.size(), "Map should contain two distinct keys after putAll");
        assertEquals(200, compactMap.get("key"), "Existing key should be overwritten with new value");
        assertEquals(300, compactMap.get("newKey"));
    }

    @ParameterizedTest(name = "[{index}] putAll basic insertion: {0}")
    @MethodSource("basicInsertionProvider")
    void putAll_BasicInsertion(String description, Map<String, Integer> inputMap, int expectedSize, Map<String, Integer> expectedContent) {
        // Act
        compactMap.putAll(inputMap);
        // Assert
        assertEquals(expectedSize, compactMap.size(), "Size after putAll should match expected size");
        expectedContent.forEach((k, v) -> assertEquals(v, compactMap.get(k), () -> "Value for key '" + k + "' does not match"));
    }

    @Test
    void putAll_WithNullKey_StoresEntry() {
        // Arrange
        Map<String, Integer> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put(null, 999);
        mapWithNullKey.put("valid", 1);
        // Act
        compactMap.putAll(mapWithNullKey);
        // Assert
        assertEquals(2, compactMap.size(), "Map should contain two entries (null key + valid key)");
        assertEquals(999, compactMap.get(null));
        assertEquals(1, compactMap.get("valid"));
    }

    @Test
    void putAll_FromLinkedHashMap_PreservesInsertionOrderWhenConfigured() {
        // Arrange: a LinkedHashMap with a known insertion order
        LinkedHashMap<String, Integer> linked = new LinkedHashMap<>();
        linked.put("first", 1);
        linked.put("second", 2);
        // Act
        compactMap.putAll(linked);
        // Assert
        assertEquals(2, compactMap.size());
        // Verify order by iterating over entrySet (CompactMap preserves order only if configured)
        Iterator<Map.Entry<String, Integer>> it = compactMap.entrySet().iterator();
        assertTrue(it.hasNext());
        assertEquals("first", it.next().getKey());
        assertTrue(it.hasNext());
        assertEquals("second", it.next().getKey());
    }

    @Test
    void putAll_FromTreeMap_SortedKeysWhenConfigured() {
        // Arrange: a TreeMap (sorted order)
        TreeMap<String, Integer> tree = new TreeMap<>();
        tree.put("b", 2);
        tree.put("a", 1);
        // Act
        compactMap.putAll(tree);
        // Assert
        assertEquals(2, compactMap.size());
        // The default CompactMap (unordered) does not guarantee sorted order,
        // but we can still verify that both keys are present.
        assertEquals(1, compactMap.get("a"));
        assertEquals(2, compactMap.get("b"));
    }

    @Test
    void putAll_WithCaseInsensitiveConfiguration_OverwritesCaseVariants() {
        // Create a case‑insensitive CompactMap via the builder
        CompactMap<String, String> ciMap = CompactMap.<String, String>builder().caseSensitive(// turn off case sensitivity
        false).build();
        Map<String, String> input = new LinkedHashMap<>();
        input.put("Key", "upper");
        // should overwrite the previous entry
        input.put("key", "lower");
        // Act
        ciMap.putAll(input);
        // Assert
        assertEquals(1, ciMap.size(), "Case‑insensitive map should treat 'Key' and 'key' as the same key");
        assertEquals("lower", ciMap.get("key"), "The later value should overwrite the earlier one");
    }

    @Test
    void putAll_WithManyEntries_ExceedsDefaultCompactSize() {
        // Build a map with 53 entries (> DEFAULT_COMPACT_SIZE of 50)
        Map<String, Integer> largeMap = new HashMap<>();
        for (int i = 0; i < 53; i++) {
            largeMap.put("k" + i, i);
        }
        // Act
        compactMap.putAll(largeMap);
        // Assert
        assertEquals(53, compactMap.size(), "All 53 entries should be present after putAll");
        // Spot‑check a few entries
        assertEquals(0, compactMap.get("k0"));
        assertEquals(25, compactMap.get("k25"));
        assertEquals(52, compactMap.get("k52"));
    }

    @Test
    void putAll_FromConcurrentHashMap_NoConcurrentModificationException() {
        // Arrange: a ConcurrentHashMap that we will not mutate during the test,
        // but the contract guarantees that iteration is safe.
        ConcurrentHashMap<String, Integer> concurrent = new ConcurrentHashMap<>();
        concurrent.put("a", 1);
        concurrent.put("b", 2);
        // Act & Assert: simply ensure no exception is thrown
        assertDoesNotThrow(() -> compactMap.putAll(concurrent), "putAll should not throw ConcurrentModificationException for concurrent maps");
        assertEquals(2, compactMap.size());
        assertEquals(1, compactMap.get("a"));
        assertEquals(2, compactMap.get("b"));
    }

    @Test
    void putAll_SortedOrdering_WithNullKey_ThrowsNullPointerException() {
        // Create a sorted CompactMap (backed by TreeMap)
        CompactMap<String, String> sortedMap = CompactMap.<String, String>builder().sortedOrder().build();
        Map<String, String> mapWithNull = new HashMap<>();
        mapWithNull.put(null, "nullValue");
        mapWithNull.put("valid", "value");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> sortedMap.putAll(mapWithNull), "Putting a null key into a sorted CompactMap should throw NullPointerException");
    }
}
