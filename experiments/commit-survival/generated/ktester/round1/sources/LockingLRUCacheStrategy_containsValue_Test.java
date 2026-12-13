package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

class LockingLRUCacheStrategy_containsValue_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, String> cache;

    /**
     * Custom wrapper whose equals only matches other ValueWrapper instances.
     */
    static class ValueWrapper {

        final int v;

        ValueWrapper(int v) {
            this.v = v;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ValueWrapper))
                return false;
            return v == ((ValueWrapper) o).v;
        }

        @Override
        public int hashCode() {
            return Objects.hash(v);
        }

        @Override
        public String toString() {
            return "ValueWrapper{" + v + '}';
        }
    }

    /**
     * Custom object whose equals returns true when compared to the string "magic".
     */
    static class FooEqualsString {

        @Override
        public boolean equals(Object o) {
            return "magic".equals(o);
        }

        @Override
        public int hashCode() {
            // arbitrary constant
            return 42;
        }

        @Override
        public String toString() {
            return "FooEqualsString";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache before each test
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to ensure no side‑effects between tests
        cache.clear();
        cache = null;
    }

    /**
     * Supplies a stream of arguments:
     *   - List of entries to preload into the cache (key/value pairs)
     *   - Value to search for
     *   - Expected boolean result
     *   - Human‑readable description (used only for debugging)
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// 1. Empty cache – containsValue(null) → false
        Arguments.of(List.of(), null, false, "Empty cache – null search"), // 2. Single null value – containsValue(null) → true
        Arguments.of(List.of(entry("k1", null)), null, true, "Single null entry"), // 3. Value present at head – "apple"
        Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "apple", true, "Value present at head"), // 4. Value absent – "durian"
        Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "durian", false, "Value absent"), // 5. Duplicate values – first 42 matches
        Arguments.of(List.of(entry("k1", 42), entry("k2", "foo"), entry("k3", 42)), 42, true, "Duplicate values, first match"), // 6. Custom ValueWrapper – searching plain Integer should be false
        Arguments.of(List.of(entry("vw", new ValueWrapper(5))), 5, false, "Custom ValueWrapper vs plain Integer"), // 7. Middle element – "banana"
        Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "banana", true, "Middle element"), // 8. Last element before tail – "cherry"
        Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "cherry", true, "Last element before tail"), // 9. FooEqualsString – equals returns true for "magic"
        Arguments.of(List.of(entry("f", new FooEqualsString())), "magic", true, "Custom equals that matches a string"), // 10. Double.NaN – Objects.equals treats NaN as equal
        Arguments.of(List.of(entry("d", Double.NaN)), Double.NaN, true, "Double.NaN equality"), // 11. Boolean true
        Arguments.of(List.of(entry("b", true)), true, true, "Boolean true entry"), // 12. Non‑existent value – "nonexistent"
        Arguments.of(List.of(entry("a", "apple"), entry("b", "banana"), entry("c", "cherry")), "nonexistent", false, "Non‑existent value"));
    }

    /**
     * Simple key/value pair factory for readability.
     */
    private static Map.Entry<String, Object> entry(String key, Object value) {
        return new AbstractMap.SimpleEntry<>(key, value);
    }

    /**
     * Reflectively sets a private field on the given target object.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = getDeclaredFieldRecursive(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Reflectively gets a private field value from the given target object.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = getDeclaredFieldRecursive(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Walks the class hierarchy to find a declared field (handles inner classes).
     */
    private static Field getDeclaredFieldRecursive(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    @Test
    void containsValue_returnsTrueWhenValueIsPresent() {
        // given
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        // when
        boolean result = cache.containsValue("value1");
        // then
        assertTrue(result, "containsValue should return true for an existing value");
    }

    @Test
    void containsValue_returnsFalseWhenValueIsAbsent() {
        // given
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        // when
        boolean result = cache.containsValue("missing");
        // then
        assertFalse(result, "containsValue should return false for a value that is not cached");
    }

    @Test
    void containsValue_handlesNullValueWhenPresent() {
        // given
        cache.put("nullKey", null);
        // when
        boolean result = cache.containsValue(null);
        // then
        assertTrue(result, "containsValue should correctly detect a cached null value");
    }

    @Test
    void containsValue_returnsFalseForNullWhenNotPresent() {
        // given
        cache.put("key1", "value1");
        // when
        boolean result = cache.containsValue(null);
        // then
        assertFalse(result, "containsValue should return false when null is not cached");
    }

    @Test
    void containsValue_isThreadSafeUnderConcurrentAccess() throws InterruptedException {
        // This test exercises the lock by performing concurrent puts and a containsValue check.
        // It does not assert a specific ordering but ensures no exceptions are thrown.
        // given
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> cache.put("k" + idx, "v" + idx));
        }
        // when
        for (Thread t : threads) t.start();
        // wait for all puts to finish
        for (Thread t : threads) t.join();
        boolean contains = cache.containsValue("v5");
        // then
        assertTrue(contains, "containsValue should find a value that was concurrently inserted");
    }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("normalCases")
//     void containsValue_parameterized(List<Map.Entry<String, Object>> entries, Object searchValue, boolean expected, String description) {
//         // Populate the cache with the supplied entries
//         for (Map.Entry<String, Object> e : entries) {
//             cache.put(e.getKey(), e.getValue());
//         }
//         // Execute the method under test
//         boolean result = cache.containsValue(searchValue);
//         // Verify the outcome
//         assertEquals(expected, result, () -> "containsValue returned " + result + " for search value [" + searchValue + "] – " + description);
//     }

    @Test
    void containsValue_throwsNPE_whenHeadIsNull() throws Exception {
        // Corrupt internal state: set 'head' to null via reflection
        setField(cache, "head", null);
        assertThrows(NullPointerException.class, () -> cache.containsValue("any"), "Expected NPE when internal head reference is null");
    }

    @Test
    void containsValue_throwsNPE_whenNodeNextIsNull() throws Exception {
        // Normal population
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        // Obtain the first real node (head.next) and set its 'next' to null
        Object head = getField(cache, "head");
        Object firstNode = getField(head, "next");
        // break the chain before reaching tail
        setField(firstNode, "next", null);
        assertThrows(NullPointerException.class, () -> cache.containsValue(null), "Expected NPE when a node's next reference becomes null during iteration");
    }

    @Test
    void containsValue_throwsNPE_whenTailIsNull() throws Exception {
        // Normal population
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        // Corrupt internal state: set 'tail' to null via reflection
        setField(cache, "tail", null);
        assertThrows(NullPointerException.class, () -> cache.containsValue(123), "Expected NPE when internal tail reference is null");
    }
}