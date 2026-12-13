package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class SealableMap_hashCode_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * A simple Map that overrides {@code hashCode()} to always return 123456,
     * regardless of its contents.
     */
    private static class CustomHashMap<K, V> extends HashMap<K, V> {

        @Override
        public int hashCode() {
            return 123456;
        }
    }

    /**
     * A Map whose {@code hashCode()} deliberately throws {@link IllegalStateException}.
     */
    private static class IllegalStateHashMap<K, V> extends HashMap<K, V> {

        @Override
        public int hashCode() {
            throw new IllegalStateException("deliberate");
        }
    }

    /**
     * A Map that modifies itself during {@code hashCode()} execution,
     * triggering a {@link ConcurrentModificationException} from the
     * {@code HashMap} implementation.
     */
    private static class ModifyingHashMap<K, V> extends HashMap<K, V> {

        @Override
        public int hashCode() {
            // Introduce a structural modification while HashMap is iterating over entries.
            this.put((K) "newKey", (V) Integer.valueOf(999));
            // This call will now detect the concurrent modification.
            return super.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The default constructor creates an internal HashMap – we will replace it in some tests.
        map = new SealableMap<>(sealedSupplier);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
    }

    /**
     * Provides a stream of arguments for {@link #testHashCodeDelegatesToBackingMap}.
     *
     * Each argument contains:
     * <ul>
     *   <li>A description (used only for readability in the test name).</li>
     *   <li>A backing {@link Map} with the desired contents.</li>
     *   <li>The expected hash code (computed from the backing map).</li>
     * </ul>
     */
    private static Stream<Arguments> delegationScenarios() {
        // Empty map
        Map<String, Integer> empty = new HashMap<>();
        // Single entry
        Map<String, Integer> single = new HashMap<>();
        single.put("a", 1);
        // Multiple entries
        Map<String, Integer> multiple = new HashMap<>();
        multiple.put("x", 10);
        multiple.put("y", 20);
        multiple.put("z", 30);
        // Null key
        Map<String, Integer> nullKey = new HashMap<>();
        nullKey.put(null, 99);
        // Null value
        Map<String, Integer> nullValue = new HashMap<>();
        nullValue.put("key", null);
        // Both null key and null value
        Map<String, Integer> bothNull = new HashMap<>();
        bothNull.put(null, null);
        // Custom map overriding hashCode()
        Map<String, Integer> customHash = new CustomHashMap<>();
        customHash.put("c1", 1);
        customHash.put("c2", 2);
        // TreeMap (different concrete class)
        Map<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("a", 1);
        treeMap.put("b", 2);
        treeMap.put("c", 3);
        // Unmodifiable map
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>() {

            {
                put("u", 100);
                put("v", 200);
            }
        });
        return Stream.of(arguments("empty map", empty, empty.hashCode()), arguments("single entry", single, single.hashCode()), arguments("multiple entries", multiple, multiple.hashCode()), arguments("null key", nullKey, nullKey.hashCode()), arguments("null value", nullValue, nullValue.hashCode()), arguments("both null key and value", bothNull, bothNull.hashCode()), arguments("custom map with overridden hashCode()", customHash, 123456), arguments("TreeMap implementation", treeMap, treeMap.hashCode()), arguments("unmodifiable map", unmodifiable, unmodifiable.hashCode()));
    }

    @Test
    void testHashCodeMatchesUnderlyingMap() {
        // Build a plain HashMap with the same entries
        Map<String, Integer> expected = new HashMap<>();
        expected.put("one", 1);
        expected.put("two", 2);
        expected.put("three", 3);
        expected.put(null, null);
        assertEquals(expected.hashCode(), map.hashCode(), "SealableMap.hashCode() should delegate to the wrapped map's hashCode");
    }

    @Test
    void testHashCodeChangesWhenMapIsModified() {
        int originalHash = map.hashCode();
        // Modify the map
        map.put("four", 4);
        int newHash = map.hashCode();
        assertNotEquals(originalHash, newHash, "hashCode should change after the map's contents are altered");
    }

    @Test
    void testHashCodeWhenSealedDoesNotThrowAndRemainsConsistent() {
        int hashBeforeSeal = map.hashCode();
        // Seal the map
        sealedState = true;
        // hashCode should still be callable and return the same value
        int hashAfterSeal = map.hashCode();
        assertEquals(hashBeforeSeal, hashAfterSeal, "hashCode should be callable when sealed and return the same value");
    }

    @Test
    void testHashCodeWithNullKeyAndNullValueOnly() {
        // Create a new map containing only null key/value
        SealableMap<String, Integer> nullOnlyMap = new SealableMap<>(sealedSupplier);
        nullOnlyMap.put(null, null);
        Map<String, Integer> expected = new HashMap<>();
        expected.put(null, null);
        assertEquals(expected.hashCode(), nullOnlyMap.hashCode(), "hashCode should correctly account for null key and null value");
    }

    /**
     * Replace the private {@code map} field of a {@link SealableMap} instance with the supplied
     * backing map. This is required for tests that need a specific underlying implementation.
     */
    @SuppressWarnings("unchecked")
    private static <K, V> void setBackingMap(SealableMap<K, V> sealableMap, Map<K, V> backing) {
        try {
            Field field = SealableMap.class.getDeclaredField("map");
            field.setAccessible(true);
            field.set(sealableMap, backing);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set backing map via reflection", e);
        }
    }

    @ParameterizedTest(name = "[{index}] hashCode delegation – {0}")
    @MethodSource("delegationScenarios")
    void testHashCodeDelegatesToBackingMap(String description, Map<String, Integer> backing, int expectedHash) {
        // Replace the internal map with the test‑specific backing map.
        setBackingMap(map, backing);
        assertEquals(expectedHash, map.hashCode(), "SealableMap.hashCode() should delegate to the backing map for scenario: " + description);
    }

    @Test
    void testHashCodeRemainsConsistentWithoutModification() {
        int first = map.hashCode();
        int second = map.hashCode();
        int third = map.hashCode();
        assertEquals(first, second, "hashCode should be stable across calls without changes");
        assertEquals(second, third, "hashCode should be stable across calls without changes");
    }

    @Test
    void testHashCodeAfterRemovingEntryDiffers() {
        // Start with two entries
        map.clear();
        map.put("a", 1);
        map.put("b", 2);
        int before = map.hashCode();
        // Remove one entry
        map.remove("a");
        int after = map.hashCode();
        assertNotEquals(before, after, "hashCode should change after an entry is removed");
    }

    @Test
    void testHashCodeAfterClearEqualsEmptyMapHash() {
        // Populate map, then clear it
        map.put("x", 10);
        map.put("y", 20);
        map.clear();
        int expected = new HashMap<>().hashCode();
        assertEquals(expected, map.hashCode(), "hashCode after clear should equal hashCode of an empty map");
    }

    @Test
    void testHashCodeAfterPutAllReflectsCombinedEntries() {
        // Initial map contains {"x"=10}
        map.clear();
        map.put("x", 10);
        // Map to putAll
        Map<String, Integer> extra = new HashMap<>();
        extra.put("y", 20);
        extra.put("z", 30);
        map.putAll(extra);
        // Expected combined map
        Map<String, Integer> expected = new HashMap<>();
        // map already contains combined entries
        expected.putAll(map);
        assertEquals(expected.hashCode(), map.hashCode(), "hashCode after putAll should match the combined map's hashCode");
    }

    @Test
    void testHashCodeChangesWhenValueReplaced() {
        map.clear();
        map.put("key", 100);
        int before = map.hashCode();
        // replace value
        map.put("key", 200);
        int after = map.hashCode();
        assertNotEquals(before, after, "hashCode should change when an existing key's value is replaced");
    }

    @Test
    void testHashCodeUnchangedWhenPuttingIdenticalEntry() {
        map.clear();
        map.put("same", 42);
        int before = map.hashCode();
        // Put the same key/value again – no state change
        map.put("same", 42);
        int after = map.hashCode();
        assertEquals(before, after, "hashCode should remain unchanged when putting an entry with identical key/value");
    }

    @Test
    void testHashCodeThrowsNullPointerExceptionWhenBackingMapIsNull() {
        // Create a SealableMap normally, then inject a null backing map.
        setBackingMap(map, null);
        assertThrows(NullPointerException.class, map::hashCode, "Calling hashCode() with a null backing map should throw NullPointerException");
    }

    @Test
    void testHashCodePropagatesIllegalStateExceptionFromBackingMap() {
        // Backing map that throws IllegalStateException from its hashCode()
        Map<String, Integer> badMap = new IllegalStateHashMap<>();
        setBackingMap(map, badMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, map::hashCode, "IllegalStateException from backing map should propagate");
        assertEquals("deliberate", ex.getMessage());
    }

    @Test
    void testHashCodePropagatesConcurrentModificationException() {
        // Backing map whose hashCode() modifies the map during iteration, causing CME.
        Map<String, Integer> modMap = new ModifyingHashMap<>();
        modMap.put("a", 1);
        modMap.put("b", 2);
        setBackingMap(map, modMap);
        assertThrows(ConcurrentModificationException.class, map::hashCode, "ConcurrentModificationException should propagate from backing map's hashCode");
    }
}