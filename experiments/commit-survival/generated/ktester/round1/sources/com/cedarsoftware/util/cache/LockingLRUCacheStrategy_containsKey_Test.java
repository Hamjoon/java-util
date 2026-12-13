package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.Objects;

class LockingLRUCacheStrategy_containsKey_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cacheStrategy;

    /**
     * A key whose {@code hashCode()} deliberately throws a {@link RuntimeException}.
     */
    private static final class BadHashKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("hashCode failure");
        }

        @Override
        public boolean equals(Object obj) {
            return Objects.equals(this, obj);
        }
    }

    /**
     * A key whose {@code hashCode()} is well‑behaved but {@code equals(Object)} throws.
     * The hashCode is constant so that map look‑up will compare against existing entries,
     * forcing a call to {@code equals}.
     */
    private static final class BadEqualsKey {

        private final String id;

        BadEqualsKey(String id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            // constant hash to ensure bucket collision
            return 42;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("equals failure");
        }

        @Override
        public String toString() {
            return "BadEqualsKey{" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to avoid cross‑test interference
        cacheStrategy = new LockingLRUCacheStrategy<>(CAPACITY);
        // Populate with a few entries
        cacheStrategy.put("one", 1);
        cacheStrategy.put("two", 2);
        // Verify that null keys are allowed
        cacheStrategy.put(null, 0);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to aid GC and ensure no leftover state
        if (cacheStrategy != null) {
            cacheStrategy.clear();
            cacheStrategy = null;
        }
    }

    @Test
    void containsKey_returnsTrueForExistingKey() {
        boolean result = cacheStrategy.containsKey("one");
        assertTrue(result, "containsKey should return true for a key that exists in the cache");
    }

    @Test
    void containsKey_returnsFalseForMissingKey() {
        boolean result = cacheStrategy.containsKey("three");
        assertFalse(result, "containsKey should return false for a key that does not exist in the cache");
    }

    @Test
    void containsKey_handlesNullKeyCorrectly() {
        boolean result = cacheStrategy.containsKey(null);
        assertTrue(result, "containsKey should correctly handle a null key when it is present");
    }

    @Test
    void containsKey_returnsFalseForNullWhenNotPresent() {
        cacheStrategy.clear();
        boolean result = cacheStrategy.containsKey(null);
        assertFalse(result, "containsKey should return false for null when it is not present");
    }

    /* -------------------------------------------------------------
     *  Basic existence tests – parameterised for brevity
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @CsvSource({ // key added in @BeforeEach
    // another existing key
    // never added
    "'one', true", // null key not present in this test (we clear it first)
    "'two', true", "'missing', false", "'null', false" })
    void containsKey_basicScenarios(String key, boolean expected) {
        if ("null".equals(key)) {
            cacheStrategy.clear();
        }
        boolean result = cacheStrategy.containsKey(key);
        assertEquals(expected, result, () -> "containsKey should return " + expected + " for key: " + key);
    }

    @Test
    void containsKey_handlesNullKeyCorrectly_whenPresent() {
        boolean result = cacheStrategy.containsKey(null);
        assertTrue(result, "containsKey should correctly handle a null key when it is present");
    }

    /* -------------------------------------------------------------
     *  Removal scenario
     * ------------------------------------------------------------- */
    @Test
    void containsKey_returnsFalseAfterRemoval() {
        cacheStrategy.put("tempKey", 42);
        cacheStrategy.remove("tempKey");
        assertFalse(cacheStrategy.containsKey("tempKey"), "containsKey should return false after the key has been removed");
    }

    /* -------------------------------------------------------------
     *  Misbehaving key – hashCode throws
     * ------------------------------------------------------------- */
    @Test
    void containsKey_propagatesRuntimeExceptionFromHashCode() {
        BadHashKey badKey = new BadHashKey();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cacheStrategy.containsKey(badKey), "containsKey should propagate RuntimeException thrown from key.hashCode()");
        assertEquals("hashCode failure", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Misbehaving key – equals throws
     * ------------------------------------------------------------- */
//     @Test
//     void containsKey_propagatesRuntimeExceptionFromEquals() {
//         // Insert a well‑behaved key whose hashCode is also 42.
//         // An Integer works because its hashCode() returns the int value.
//         cacheStrategy.put(42, 1);
//         BadEqualsKey probingKey = new BadEqualsKey("probe");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> cacheStrategy.containsKey(probingKey), "containsKey should propagate RuntimeException thrown from key.equals()");
//         assertEquals("equals failure", ex.getMessage());
//     }

    /* -------------------------------------------------------------
     *  Corrupted internal state – cache field set to null via reflection
     * ------------------------------------------------------------- */
    @Test
    void containsKey_throwsNullPointerExceptionWhenInternalCacheIsNull() throws Exception {
        // Obtain the private field `cache`
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        // Null out the field – for non‑static final fields this works without touching the
        // (non‑existent in newer JDKs) `modifiers` field.
        cacheField.set(cacheStrategy, null);
        assertThrows(NullPointerException.class, () -> cacheStrategy.containsKey("anyKey"), "containsKey should throw NullPointerException when internal cache is null");
    }
}