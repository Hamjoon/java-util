package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_size_Test {

    /**
     * The cache instance used in each test.
     */
    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Simple holder for parameterised test data.
     */
    private static class TestCase {

        final String group;

        final List<Map<String, Object>> inputs;

        // Integer for size, String for exception name, etc.
        final Object expected;

        final String description;

        TestCase(String group, List<Map<String, Object>> inputs, Object expected, String description) {
            this.group = group;
            this.inputs = inputs;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for every test to guarantee isolation.
        // Capacity 10 is arbitrary but larger than the number of entries we will add.
        cache = new LockingLRUCacheStrategy<>(10);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to help the garbage collector; not strictly required.
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Supplies all test cases defined in the JSON payload.
     */
    private static Stream<TestCase> testCasesProvider() {
        List<TestCase> cases = new ArrayList<>();
        // 1. Size after single insertion
        cases.add(new TestCase("Size after single insertion", List.of(Map.of("key", "one", "value", 100)), 1, "After putting one key‑value pair, size() must return 1."));
        // 2. Size after multiple insertions
        cases.add(new TestCase("Size after multiple insertions", List.of(Map.of("entries", List.of(Map.of("k", "a", "v", 1), Map.of("k", "b", "v", 2), Map.of("k", "c", "v", 3)))), 3, "Adding three distinct entries should increase the size to 3."));
        // 3. Size after updating existing key
        cases.add(new TestCase("Size after updating existing key", List.of(Map.of("initialKey", "dup", "firstValue", 10, "secondValue", 20)), 1, "Putting a value for a key that already exists replaces the value but does not change the number of entries; size() stays 1."));
        // 4. Size after removal
        cases.add(new TestCase("Size after removal", List.of(Map.of("keysToAdd", List.of("x", "y", "z"), "keyToRemove", "y")), 2, "After inserting three keys and removing one, size() must reflect the remaining entries (3‑1 = 2)."));
        // 5. Size after clear
        cases.add(new TestCase("Size after clear", List.of(Map.of("keysToAdd", List.of("p", "q"))), 0, "Calling clear() empties the cache; subsequent size() returns 0 regardless of previous content."));
        // 6. Size when null key is rejected (expect NPE)
        {
            Map<String, Object> m = new HashMap<>();
            m.put("nullKey", null);
            m.put("value", 123);
            cases.add(new TestCase("Size when null key is rejected", List.of(m), "NullPointerException", "The cache does not accept a null key; attempting to put(null, v) throws NullPointerException and size() remains unchanged (still 0)."));
        }
        // 7. Size when null value is accepted
        {
            Map<String, Object> m = new HashMap<>();
            m.put("key", "nullable");
            m.put("nullValue", null);
            cases.add(new TestCase("Size when null value is accepted", List.of(m), 1, "A null value is a legitimate map entry; after putting (k, null) size() must be 1."));
        }
        // 8. Size after putAll with distinct entries
        cases.add(new TestCase("Size after putAll with distinct entries", List.of(Map.of("initialEntries", List.of(Map.of("k", "alpha", "v", 10), Map.of("k", "beta", "v", 20))), Map.of("putAllMap", List.of(Map.of("k", "gamma", "v", 30), Map.of("k", "delta", "v", 40)))), 4, "Two entries are added via put(), then putAll() adds two new distinct entries. size() must reflect the total of 4."));
        // 9. Size after putAll with duplicate keys
        cases.add(new TestCase("Size after putAll with duplicate keys", List.of(Map.of("initialEntries", List.of(Map.of("k", "x", "v", 1), Map.of("k", "y", "v", 2))), Map.of("putAllMap", List.of(Map.of("k", "y", "v", 22), Map.of("k", "z", "v", 3)))), 3, "putAll() contains a key that already exists (\"y\"); its value is replaced but the entry count does not increase. Final size is 3."));
        // 10. Size unchanged after removing absent key
        cases.add(new TestCase("Size unchanged after removing absent key", List.of(Map.of("keysToAdd", List.of("k1", "k2", "k3"), "keyToRemove", "nonexistent")), 3, "Attempt to remove a key that is not present; size() must remain unchanged."));
        // 11. Size after clear on already empty cache
        cases.add(new TestCase("Size after clear on already empty cache", List.of(), 0, "Calling clear() on a newly constructed cache (already empty) should leave size() at 0."));
        // 12. Size after removal via keySet iterator
        cases.add(new TestCase("Size after removal via keySet iterator", List.of(Map.of("keysToAdd", List.of("a", "b", "c", "d"), "keyToRemoveViaIterator", "c")), 3, "Iterate over keySet(), remove one element using iterator.remove(). After the operation size() must be reduced by one."));
        // 13. Size after removal via entrySet iterator
        cases.add(new TestCase("Size after removal via entrySet iterator", List.of(Map.of("entriesToAdd", List.of(Map.of("k", "e", "v", 5), Map.of("k", "f", "v", 6), Map.of("k", "g", "v", 7)), "entryKeyToRemoveViaIterator", "f")), 2, "Iterate over entrySet(), call iterator.remove() on the entry whose key is \"f\". size() must reflect the removal."));
        // 14. Size after concurrent puts
        cases.add(new TestCase("Size after concurrent puts", List.of(Map.of("threadCount", 5, "entriesPerThread", 20)), 100, "Spawn 5 threads, each performing 20 distinct puts (no overlapping keys). After all threads complete, size() must equal 5 × 20 = 100, proving thread‑safe counting."));
        // 15. Size remains stable after repeated size calls
        cases.add(new TestCase("Size remains stable after repeated size calls", List.of(Map.of("initialEntries", List.of(Map.of("k", "p", "v", 1), Map.of("k", "q", "v", 2)), "repeatCount", 5)), 2, "After inserting two entries, invoke size() repeatedly (repeatCount times). The returned value should always be 2 and the cache state must not change."));
        // 16. size when internal cache is null
        cases.add(new TestCase("size when internal cache is null", List.of(Map.of("setCacheToNull", true)), "NullPointerException", "Using reflection, set the private 'cache' field of a LockingLRUCacheStrategy instance to null. Calling size() should throw NullPointerException because the method dereferences a null field."));
        return cases.stream();
    }

    @Test
    void size_ShouldBeZero_WhenCacheIsNew() {
        int actualSize = cache.size();
        assertEquals(0, actualSize, "A new cache should have size 0");
    }

    @Test
    void size_ShouldReflectNumberOfPutEntries() {
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        int actualSize = cache.size();
        assertEquals(3, actualSize, "Cache size should match number of inserted entries");
    }

    @Test
    void size_ShouldDecreaseAfterRemovingAnEntry() {
        cache.put("alpha", 10);
        cache.put("beta", 20);
        assertEquals(2, cache.size(), "Pre‑condition: size must be 2 before removal");
        cache.remove("alpha");
        assertEquals(1, cache.size(), "Cache size should decrement after removal");
    }

    @Test
    void size_ShouldBeZero_AfterClear() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        assertTrue(cache.size() > 0, "Pre‑condition: cache must not be empty before clear");
        cache.clear();
        assertEquals(0, cache.size(), "Cache size should be 0 after clear");
    }

    @Test
    void size_ShouldCountNullKeyAndNullValueEntries() {
        cache.put(null, null);
        cache.put("key", null);
        cache.put(null, 42);
        int actualSize = cache.size();
        assertEquals(3, actualSize, "Cache should count entries with null keys/values");
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("testCasesProvider")
    void size_VariousScenarios(TestCase tc) throws Exception {
        switch(tc.group) {
            case "Size after single insertion" ->
                {
                    var input = tc.inputs.get(0);
                    cache.put((String) input.get("key"), (Integer) input.get("value"));
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after multiple insertions" ->
                {
                    var entries = (List<Map<String, Object>>) tc.inputs.get(0).get("entries");
                    for (var e : entries) {
                        cache.put((String) e.get("k"), (Integer) e.get("v"));
                    }
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after updating existing key" ->
                {
                    var p = tc.inputs.get(0);
                    String key = (String) p.get("initialKey");
                    cache.put(key, (Integer) p.get("firstValue"));
                    cache.put(key, (Integer) p.get("secondValue"));
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after removal" ->
                {
                    var p = tc.inputs.get(0);
                    List<String> keys = (List<String>) p.get("keysToAdd");
                    for (String k : keys) cache.put(k, k.length());
                    cache.remove(p.get("keyToRemove"));
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after clear" ->
                {
                    var p = tc.inputs.get(0);
                    List<String> keys = (List<String>) p.get("keysToAdd");
                    for (String k : keys) cache.put(k, k.length());
                    cache.clear();
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size when null key is rejected" ->
                {
                    var p = tc.inputs.get(0);
                    assertThrows(NullPointerException.class, () -> cache.put((String) p.get("nullKey"), (Integer) p.get("value")), "Expected NullPointerException for null key");
                    assertEquals(0, cache.size(), "Cache size must remain 0 after failed null‑key insertion");
                }
            case "Size when null value is accepted" ->
                {
                    var p = tc.inputs.get(0);
                    cache.put((String) p.get("key"), null);
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after putAll with distinct entries" ->
                {
                    var first = tc.inputs.get(0);
                    var second = tc.inputs.get(1);
                    for (var e : (List<Map<String, Object>>) first.get("initialEntries")) {
                        cache.put((String) e.get("k"), (Integer) e.get("v"));
                    }
                    Map<String, Integer> map = new HashMap<>();
                    for (var e : (List<Map<String, Object>>) second.get("putAllMap")) {
                        map.put((String) e.get("k"), (Integer) e.get("v"));
                    }
                    cache.putAll(map);
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after putAll with duplicate keys" ->
                {
                    var first = tc.inputs.get(0);
                    var second = tc.inputs.get(1);
                    for (var e : (List<Map<String, Object>>) first.get("initialEntries")) {
                        cache.put((String) e.get("k"), (Integer) e.get("v"));
                    }
                    Map<String, Integer> map = new HashMap<>();
                    for (var e : (List<Map<String, Object>>) second.get("putAllMap")) {
                        map.put((String) e.get("k"), (Integer) e.get("v"));
                    }
                    cache.putAll(map);
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size unchanged after removing absent key" ->
                {
                    var p = tc.inputs.get(0);
                    List<String> keys = (List<String>) p.get("keysToAdd");
                    for (String k : keys) cache.put(k, k.length());
                    cache.remove(p.get("keyToRemove"));
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after clear on already empty cache" ->
                {
                    cache.clear();
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after removal via keySet iterator" ->
                {
                    var p = tc.inputs.get(0);
                    List<String> keys = (List<String>) p.get("keysToAdd");
                    for (String k : keys) cache.put(k, k.length());
                    Iterator<String> it = cache.keySet().iterator();
                    while (it.hasNext()) {
                        String cur = it.next();
                        if (cur.equals(p.get("keyToRemoveViaIterator"))) {
                            it.remove();
                            break;
                        }
                    }
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after removal via entrySet iterator" ->
                {
                    var p = tc.inputs.get(0);
                    List<Map<String, Object>> entries = (List<Map<String, Object>>) p.get("entriesToAdd");
                    for (var e : entries) {
                        cache.put((String) e.get("k"), (Integer) e.get("v"));
                    }
                    Iterator<Map.Entry<String, Integer>> it = cache.entrySet().iterator();
                    while (it.hasNext()) {
                        var entry = it.next();
                        if (entry.getKey().equals(p.get("entryKeyToRemoveViaIterator"))) {
                            it.remove();
                            break;
                        }
                    }
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size after concurrent puts" ->
                {
                    var p = tc.inputs.get(0);
                    int threadCount = (int) p.get("threadCount");
                    int entriesPerThread = (int) p.get("entriesPerThread");
                    ExecutorService exec = Executors.newFixedThreadPool(threadCount);
                    CountDownLatch startLatch = new CountDownLatch(1);
                    CountDownLatch doneLatch = new CountDownLatch(threadCount);
                    for (int t = 0; t < threadCount; t++) {
                        final int threadId = t;
                        exec.submit(() -> {
                            try {
                                startLatch.await();
                                for (int i = 0; i < entriesPerThread; i++) {
                                    String key = "t" + threadId + "_k" + i;
                                    cache.put(key, i);
                                }
                            } catch (InterruptedException ignored) {
                            } finally {
                                doneLatch.countDown();
                            }
                        });
                    }
                    startLatch.countDown();
                    doneLatch.await();
                    exec.shutdownNow();
                    assertEquals(tc.expected, cache.size(), tc.description);
                }
            case "Size remains stable after repeated size calls" ->
                {
                    var p = tc.inputs.get(0);
                    List<Map<String, Object>> entries = (List<Map<String, Object>>) p.get("initialEntries");
                    for (var e : entries) {
                        cache.put((String) e.get("k"), (Integer) e.get("v"));
                    }
                    int repeat = (int) p.get("repeatCount");
                    for (int i = 0; i < repeat; i++) {
                        assertEquals(tc.expected, cache.size(), "Repeated size call #" + (i + 1));
                    }
                }
            case "size when internal cache is null" ->
                {
                    var p = tc.inputs.get(0);
                    Field f = LockingLRUCacheStrategy.class.getDeclaredField("cache");
                    f.setAccessible(true);
                    f.set(cache, null);
                    assertThrows(NullPointerException.class, () -> cache.size(), "Calling size() when internal cache is null should throw NPE");
                }
            default ->
                fail("Unhandled test group: " + tc.group);
        }
    }
}
