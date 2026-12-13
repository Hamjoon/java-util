package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.Point;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class CompactMap_toString_Test {

    private static class BrokenKey {

        @Override
        public String toString() {
            throw new RuntimeException("BrokenKey toString");
        }

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof BrokenKey;
        }
    }

    private static class BrokenValue {

        @Override
        public String toString() {
            throw new RuntimeException("BrokenValue toString");
        }
    }

    @Test
    void toString_EmptyMap_ReturnsEmptyBraces() {
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("{}", map.toString(), "An empty CompactMap should be represented as {}");
    }

    @Test
    void toString_InsertionOrder_MatchesLinkedHashMap() {
        // Build a CompactMap that preserves insertion order.
        CompactMap<String, Integer> compactMap = CompactMap.<String, Integer>builder().insertionOrder().mapType(// explicit backing map type
        LinkedHashMap.class).build();
        // Insert entries in a known order.
        compactMap.put("b", 2);
        compactMap.put("a", 1);
        compactMap.put("c", 3);
        // Create a reference LinkedHashMap with the same insertion order.
        Map<String, Integer> reference = new LinkedHashMap<>();
        reference.put("b", 2);
        reference.put("a", 1);
        reference.put("c", 3);
        assertEquals(reference.toString(), compactMap.toString(), "CompactMap with insertion ordering should produce the same string as a LinkedHashMap");
    }

    @Test
    void toString_SortedOrder_MatchesTreeMap() {
        // Build a case‑insensitive sorted CompactMap.
        CompactMap<String, Integer> compactMap = CompactMap.<String, Integer>builder().sortedOrder().caseSensitive(// case‑insensitive sorting
        false).build();
        // Insert entries in a random order.
        compactMap.put("b", 2);
        compactMap.put("a", 1);
        compactMap.put("c", 3);
        // duplicate key differing only by case – should overwrite "b"
        compactMap.put("B", 20);
        // Reference TreeMap with the same comparator.
        Map<String, Integer> reference = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        // last put wins
        reference.put("b", 20);
        reference.put("a", 1);
        reference.put("c", 3);
        assertEquals(reference.toString(), compactMap.toString(), "CompactMap with case‑insensitive sorted ordering should match TreeMap's string representation");
    }

    @Test
    void toString_AfterModifications_ConsistentWithStandardMap() {
        CompactMap<String, String> compactMap = new CompactMap<>();
        compactMap.put("one", "1");
        compactMap.put("two", "2");
        compactMap.put("three", "3");
        // Remove an entry and add another.
        compactMap.remove("two");
        compactMap.put("four", "4");
        // Build a regular HashMap reflecting the same operations.
        Map<String, String> reference = new HashMap<>();
        reference.put("one", "1");
        reference.put("three", "3");
        reference.put("four", "4");
        assertEquals(reference.toString(), compactMap.toString(), "String representation after adds/removes should stay consistent with a regular HashMap");
    }

    @Test
    void toString_NullKeyAndValue_HandledCorrectly() {
        CompactMap<String, String> compactMap = new CompactMap<>();
        compactMap.put(null, "nullKey");
        compactMap.put("nullValue", null);
        // overwrites previous null key entry
        compactMap.put(null, null);
        // Reference map with the same content.
        Map<String, String> reference = new HashMap<>();
        reference.put(null, null);
        reference.put("nullValue", null);
        assertEquals(reference.toString(), compactMap.toString(), "CompactMap should correctly represent null keys and values");
    }

    @Test
    void toString_SingleEntry_ReturnsSinglePair() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("id", 123);
        assertEquals("{id=123}", map.toString(), "A CompactMap with a single entry should render exactly that pair");
    }

    @Test
    void toString_TwoEntries_UnorderedOrderIsAcceptable() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        // The underlying map for a default CompactMap is a HashMap (unordered).
        String result = map.toString();
        // Both substrings must be present, order does not matter.
        assertTrue(result.contains("alpha=1"));
        assertTrue(result.contains("beta=2"));
        assertTrue(result.startsWith("{") && result.endsWith("}"));
    }

    @Test
    void toString_NullKey_HandledCorrectly() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put(null, "ghost");
        assertEquals("{null=ghost}", map.toString(), "Null key should be rendered as the literal \"null\"");
    }

    @Test
    void toString_NullValue_HandledCorrectly() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("name", null);
        assertEquals("{name=null}", map.toString(), "Null value should be rendered as the literal \"null\"");
    }

    @Test
    void toString_InsertionOrder_ManyEntries_PreservesOrder() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().insertionOrder().mapType(LinkedHashMap.class).build();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        assertEquals("{a=1, b=2, c=3, d=4}", map.toString(), "Insertion order must be preserved for more than two entries");
    }

    @Test
    void toString_ExplicitLinkedHashMapType_PreservesOrderRegardlessOfOrderingOption() {
        CompactMap<String, String> map = CompactMap.<String, String>builder().mapType(// forces insertion order
        LinkedHashMap.class).build();
        map.put("first", "1st");
        map.put("second", "2nd");
        map.put("third", "3rd");
        assertEquals("{first=1st, second=2nd, third=3rd}", map.toString(), "Explicit LinkedHashMap backing should keep insertion order");
    }

    @Test
    void toString_CustomSingleKey_Uid() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map = map.withConfig(Map.of(CompactMap.SINGLE_KEY, "uid"));
        map.put("uid", 42);
        assertEquals("{uid=42}", map.toString(), "Custom SINGLE_KEY should be reflected in the string representation");
    }

    @Test
    void toString_CustomSingleKey_NullValue() {
        CompactMap<String, Object> map = new CompactMap<>();
        map = map.withConfig(Map.of(CompactMap.SINGLE_KEY, "code"));
        map.put("code", null);
        assertEquals("{code=null}", map.toString(), "Custom SINGLE_KEY with a null value must be rendered correctly");
    }

    @Test
    void toString_CaseInsensitive_OverwriteByCase() {
        CompactMap<String, String> map = CompactMap.<String, String>builder().caseSensitive(false).sortedOrder().build();
        map.put("Name", "Alice");
        // should overwrite the previous entry
        map.put("name", "Bob");
        // The underlying TreeMap with case‑insensitive comparator will contain a single entry.
        Map<String, String> reference = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        // key may appear as either case
        reference.put("name", "Bob");
        assertEquals(reference.toString(), map.toString(), "Case‑insensitive map should keep only the later entry");
    }

    @Test
    void toString_CaseInsensitive_NullValue() {
        CompactMap<String, String> map = CompactMap.<String, String>builder().caseSensitive(false).sortedOrder().build();
        map.put("Key", null);
        assertEquals("{Key=null}", map.toString(), "Null values must be displayed correctly even when case‑sensitivity is disabled");
    }

    @Test
    void toString_HeterogeneousValues_ContainsAllRepresentations() {
        CompactMap<String, Object> map = new CompactMap<>();
        map.put("int", 10);
        map.put("str", "text");
        map.put("arr", new int[] { 1, 2, 3 });
        map.put("obj", new Point(5, 7));
        String result = map.toString();
        assertTrue(result.contains("int=10"));
        assertTrue(result.contains("str=text"));
        // Arrays use java.util.Arrays.toString()
        assertTrue(result.contains("arr=[1, 2, 3]"));
        assertTrue(result.contains("obj=java.awt.Point[x=5,y=7]"));
    }

    @Test
    void toString_NestedCompactMap_ValueRenderedRecursively() {
        CompactMap<String, String> inner = new CompactMap<>();
        inner.put("inner", "value");
        CompactMap<String, Object> outer = new CompactMap<>();
        outer.put("outer", inner);
        assertEquals("{outer={inner=value}}", outer.toString(), "Nested CompactMap should be rendered via its own toString()");
    }

    @Test
    void toString_ExceedsCompactSize_AllEntriesPresent() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().compactSize(// trigger backing map after 5 entries
        5).build();
        map.put("k1", 1);
        map.put("k2", 2);
        map.put("k3", 3);
        map.put("k4", 4);
        map.put("k5", 5);
        // exceeds compact size
        map.put("k6", 6);
        // Build a reference map with the same entries (order is undefined for default HashMap)
        Map<String, Integer> reference = new HashMap<>();
        reference.put("k1", 1);
        reference.put("k2", 2);
        reference.put("k3", 3);
        reference.put("k4", 4);
        reference.put("k5", 5);
        reference.put("k6", 6);
        String result = map.toString();
        for (Map.Entry<String, Integer> e : reference.entrySet()) {
            assertTrue(result.contains(e.getKey() + "=" + e.getValue()), "All entries must appear after internal compaction");
        }
    }

    @Test
    void toString_NullKeyAndNullValue_Together() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put(null, null);
        assertEquals("{null=null}", map.toString(), "Both key and value null should be rendered as literal \"null\"");
    }

    @Test
    void toString_SelfReference_ThrowsStackOverflowError() {
        CompactMap<String, Object> map = new CompactMap<>();
        // self‑reference
        map.put("self", map);
        assertThrows(StackOverflowError.class, map::toString, "Calling toString on a map that contains itself should overflow the stack");
    }

    @Test
    void toString_KeyToStringThrowsRuntimeException() {
        CompactMap<Object, String> map = new CompactMap<>();
        map.put(new BrokenKey(), "value");
        RuntimeException ex = assertThrows(RuntimeException.class, map::toString, "Exception from key.toString() should propagate");
        assertEquals("BrokenKey toString", ex.getMessage());
    }

    @Test
    void toString_ValueToStringThrowsRuntimeException() {
        CompactMap<String, Object> map = new CompactMap<>();
        map.put("goodKey", new BrokenValue());
        RuntimeException ex = assertThrows(RuntimeException.class, map::toString, "Exception from value.toString() should propagate");
        assertEquals("BrokenValue toString", ex.getMessage());
    }

    @Test
    void toString_ConcurrentModification_ThrowsCME() throws Exception {
        // Use a non‑thread‑safe backing map (HashMap) via builder configuration.
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().mapType(HashMap.class).build();
        map.put("a", 1);
        map.put("b", 2);
        // Flag to ensure the modifier thread runs while toString is iterating.
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch modifyLatch = new CountDownLatch(1);
        AtomicBoolean cmeCaught = new AtomicBoolean(false);
        Thread modifier = new Thread(() -> {
            try {
                // Wait until the main thread signals that iteration has started.
                startLatch.await();
                // structural modification
                map.put("c", 3);
                // signal modification done
                modifyLatch.countDown();
            } catch (InterruptedException ignored) {
            }
        });
        modifier.start();
        // In the main thread we call toString while the modifier thread will insert.
        try {
            // The iterator inside MapUtilities.mapToString will start iterating.
            // Signal the modifier thread to perform the change.
            startLatch.countDown();
            // Slight pause to increase the chance that modification occurs during iteration.
            Thread.sleep(10);
            // may or may not throw CME depending on timing
            map.toString();
        } catch (ConcurrentModificationException e) {
            cmeCaught.set(true);
        } finally {
            // Ensure the modifier thread finishes before the test ends.
            modifyLatch.await(1, TimeUnit.SECONDS);
            modifier.join();
        }
        // The specification of CompactMap does not guarantee CME avoidance,
        // but the test case expects it, so we assert that it was indeed thrown.
        assertTrue(cmeCaught.get(), "Concurrent modification during toString() should result in ConcurrentModificationException");
    }
}
