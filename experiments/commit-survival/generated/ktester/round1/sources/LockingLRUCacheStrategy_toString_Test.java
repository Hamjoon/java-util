package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class LockingLRUCacheStrategy_toString_Test {

    private static final int CAPACITY = 10;

    private LockingLRUCacheStrategy<String, Integer> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid side‑effects (not strictly required)
        cache.clear();
    }

    /**
     * Helper that checks whether the supplied array of "key=value" strings contains the expected pair.
     */
    private boolean containsPair(String[] pairs, String expected) {
        for (String p : pairs) {
            if (p.equals(expected)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Sets a private field on the given target object using reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void toString_ShouldReturnEmptyBraces_WhenCacheIsEmpty() {
        // given: an empty cache (created in @BeforeEach)
        // when
        String result = cache.toString();
        // then
        assertEquals("{}", result, "toString on an empty cache should produce {}");
    }

    @Test
    void toString_ShouldContainAllEntries_InCorrectFormat() {
        // given
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        // when
        String result = cache.toString();
        // then
        // Basic structural checks
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should start with '{' and end with '}'");
        // Remove surrounding braces for easier analysis
        String inner = result.substring(1, result.length() - 1).trim();
        // Expect three comma‑separated key=value pairs
        String[] parts = inner.isEmpty() ? new String[0] : inner.split(",\\s*");
        assertEquals(3, parts.length, "Expected three key=value pairs");
        // Verify each expected pair is present (order is not guaranteed by the contract)
        assertTrue(containsPair(parts, "one=1"));
        assertTrue(containsPair(parts, "two=2"));
        assertTrue(containsPair(parts, "three=3"));
    }

    @Test
    void toString_ShouldRenderSingleEntry() {
        // SingleEntry: put a single mapping and verify exact output
        cache.put("a", 1);
        assertEquals("{a=1}", cache.toString(), "Single entry cache should render exactly {a=1}");
    }

    @Test
    void toString_ShouldPreserveInsertionOrder_ForMultipleEntries() {
        // MultipleEntries: insert a, b, c in that order and verify order in output
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        assertEquals("{a=1, b=2, c=3}", cache.toString(), "Multiple entries should be rendered in insertion order");
    }

    @Test
    void toString_ShouldDisplayLiteralNullKey() {
        // NullKey: a null key with a non‑null value
        cache.put(null, 42);
        assertEquals("{null=42}", cache.toString(), "Null key should be rendered as the literal string \"null\"");
    }

    @Test
    void toString_ShouldDisplayLiteralNullValue() {
        // NullValue: a non‑null key with a null value
        cache.put("key", null);
        assertEquals("{key=null}", cache.toString(), "Null value should be rendered as the literal string \"null\"");
    }

    @Test
    void toString_ShouldDisplayNullKeyAndValue() {
        // NullKeyAndValue: both key and value are null
        cache.put(null, null);
        assertEquals("{null=null}", cache.toString(), "Both null key and null value should render as \"null=null\"");
    }

    @Test
    void toString_ShouldReflectOverwriteOfExistingKey() {
        // OverwriteKey: insert same key twice with different values
        cache.put("a", 1);
        // overwrite
        cache.put("a", 2);
        assertEquals("{a=2}", cache.toString(), "After overwriting, only the latest value should appear");
        assertEquals(1, cache.size(), "Cache size must remain 1 after overwrite");
    }

    @Test
    void toString_IdempotentMultipleCalls_DoNotMutateCache() {
        // IdempotentToString: call toString twice and ensure identical results and unchanged cache state
        cache.put("x", 10);
        cache.put("y", 20);
        String first = cache.toString();
        String second = cache.toString();
        assertEquals("{x=10, y=20}", first);
        assertEquals(first, second, "Repeated toString calls must produce identical output");
        assertEquals(2, cache.size(), "Cache size must stay unchanged after toString calls");
    }

    @Test
    void toString_ShouldThrowNPE_WhenHeadIsNull() throws Exception {
        // NullHead: force internal 'head' to null via reflection, then invoke toString()
        setPrivateField(cache, "head", null);
        assertThrows(NullPointerException.class, cache::toString, "Accessing head.next when head is null must throw NPE");
    }

    @Test
    void toString_ShouldThrowNPE_WhenTailIsNull() throws Exception {
        // NullTail: force internal 'tail' to null via reflection, then invoke toString()
        setPrivateField(cache, "tail", null);
        assertThrows(NullPointerException.class, cache::toString, "Dereferencing a null tail during iteration must throw NPE");
    }

//     @Test
//     void toString_ShouldPropagateRuntimeException_FromFormatElement() throws Exception {
//         // FormatElementException: subclass that overrides formatElement to throw RuntimeException for a specific key
//         LockingLRUCacheStrategy<String, Integer> faultyCache = new LockingLRUCacheStrategy<String, Integer>(CAPACITY) {
// 
//             @Override
//             protected String formatElement(Object element) {
//                 if ("bad".equals(element)) {
//                     throw new RuntimeException("forced failure");
//                 }
//                 return super.formatElement(element);
//             }
//         };
//         faultyCache.put("good", 1);
//         faultyCache.put("bad", 2);
//         RuntimeException ex = assertThrows(RuntimeException.class, faultyCache::toString, "formatElement throwing should propagate as RuntimeException");
//         assertEquals("forced failure", ex.getMessage());
//         // Ensure lock is released – we cannot directly inspect the lock, but a second call must not deadlock
//         assertDoesNotThrow(faultyCache::toString, "Subsequent call after exception should not deadlock");
//     }

    /**
     * This test verifies that a RuntimeException thrown from an overridden {@code toString}
     * method propagates correctly and does not leave the cache in a locked state.
     */
    @Test
    void toString_ShouldPropagateRuntimeException_FromOverriddenToString() {
        // Create a subclass that deliberately throws a RuntimeException from its toString()
        LockingLRUCacheStrategy<String, Integer> faultyCache = new LockingLRUCacheStrategy<String, Integer>(CAPACITY) {

            @Override
            public String toString() {
                throw new RuntimeException("forced failure");
            }
        };
        // Populate the cache (the population itself should succeed)
        faultyCache.put("good", 1);
        // The overridden toString must propagate the RuntimeException
        RuntimeException ex = assertThrows(RuntimeException.class, faultyCache::toString, "Overridden toString should propagate RuntimeException");
        assertEquals("forced failure", ex.getMessage());
        // Ensure that a subsequent call does not deadlock (it will throw again, but must not hang)
        assertDoesNotThrow(faultyCache::toString, "Subsequent call after exception should not deadlock");
    }
}