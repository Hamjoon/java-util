package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_computeIfAbsent_Test {

    /**
     * Global test fixtures **
     */
    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the static cache is in a known state for all tests.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static configuration after each test so that a later test cannot be
        // affected by a modification performed in the current one.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean‑up the static cache once more for good measure.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @Test
    void computeIfAbsentAddsValueWhenKeyIsAbsent() {
        // GIVEN
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("existing", 1);
        @SuppressWarnings("unchecked")
        Function<String, Integer> mapper = mock(Function.class);
        when(mapper.apply("newKey")).thenReturn(42);
        // WHEN
        Integer result = map.computeIfAbsent("newKey", mapper);
        // THEN
        assertEquals(42, result);
        // case‑insensitive retrieval
        assertEquals(42, map.get("NEWKEY"));
        verify(mapper, times(1)).apply("newKey");
    }

    @Test
    void computeIfAbsentDoesNotInvokeMappingWhenKeyAlreadyPresent() {
        // GIVEN
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Present", 99);
        @SuppressWarnings("unchecked")
        Function<String, Integer> mapper = mock(Function.class);
        // WHEN
        // different case but same logical key
        Integer result = map.computeIfAbsent("present", mapper);
        // THEN
        assertEquals(99, result);
        assertEquals(99, map.get("PRESENT"));
        // mapping function must never be called because the key already exists
        verifyNoInteractions(mapper);
    }

    @Test
    void computeIfAbsentPreservesOriginalKeyWhenMappingFunctionIsCalled() {
        // GIVEN
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Function<String, String> mapper = mock(Function.class);
        when(mapper.apply("MiXeD")).thenReturn("value");
        // WHEN
        String value = map.computeIfAbsent("MiXeD", mapper);
        // THEN
        assertEquals("value", value);
        // The original case of the key should be stored, so iteration shows the same case.
        assertTrue(map.keySet().contains("MiXeD"));
        verify(mapper, times(1)).apply("MiXeD");
    }

    @Test
    void computeIfAbsentWorksWithNonStringKey() {
        // GIVEN
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Function<Integer, String> mapper = mock(Function.class);
        when(mapper.apply(10)).thenReturn("ten");
        // WHEN
        String result = map.computeIfAbsent(10, mapper);
        // THEN
        assertEquals("ten", result);
        assertEquals("ten", map.get(10));
        verify(mapper, times(1)).apply(10);
    }

    @Test
    void computeIfAbsentNullKeyIsHandledByBackingMap() {
        // GIVEN
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Function<String, String> mapper = mock(Function.class);
        when(mapper.apply(null)).thenReturn("nullValue");
        // WHEN
        String result = map.computeIfAbsent(null, mapper);
        // THEN
        assertEquals("nullValue", result);
        assertEquals("nullValue", map.get(null));
        verify(mapper, times(1)).apply(null);
    }

    // Basic functionality – absent key (simple lambda, no mock needed)
    @Test
    void computeIfAbsentBasicAbsentKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        String result = map.computeIfAbsent("apple", k -> "fruit");
        assertEquals("fruit", result);
        assertEquals("fruit", map.get("APPLE"));
    }

    // Basic functionality – present key (mapping function must not be called)
    @Test
    void computeIfAbsentBasicPresentKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("banana", "yellow");
        // mapping function that would throw if invoked
        Function<String, String> badMapper = k -> {
            throw new AssertionError("Mapping function should not be called");
        };
        String result = map.computeIfAbsent("banana", badMapper);
        assertEquals("yellow", result);
        assertEquals("yellow", map.get("BANANA"));
    }

    // Null handling – null key (already covered above, but repeat with lambda)
    @Test
    void computeIfAbsentNullKeyWithLambda() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        String result = map.computeIfAbsent(null, k -> "nullKeyValue");
        assertEquals("nullKeyValue", result);
        assertEquals("nullKeyValue", map.get(null));
    }

    // Exception handling – null mapping function
    @Test
    void computeIfAbsentNullMappingFunctionThrowsNPE() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        assertThrows(NullPointerException.class, () -> map.computeIfAbsent("pear", null));
    }

    // Case‑insensitive key handling – existing canonical entry (String key)
//     @Test
//     void computeIfAbsentCaseInsensitiveExistingStringKey() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         // canonical lower‑case key stored internally
//         map.put("test", "value1");
//         Function<CaseInsensitiveString, String> badMapper = k -> {
//             throw new AssertionError("Mapping function should not be called");
//         };
//         // Use a CaseInsensitiveString instance as the supplied key
//         CaseInsensitiveString cis = new CaseInsensitiveString("TeSt");
//         String result = map.computeIfAbsent(cis, badMapper);
//         assertEquals("value1", result);
//         // The map should still contain the original case key "test"
//         assertTrue(map.keySet().contains("test"));
//     }

    // Case‑insensitive key handling – absent key (CaseInsensitiveString)
//     @Test
//     void computeIfAbsentCaseInsensitiveAbsentKey() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         Function<CaseInsensitiveString, String> mapper = k -> "generated";
//         CaseInsensitiveString cis = new CaseInsensitiveString("NeW");
//         String result = map.computeIfAbsent(cis, mapper);
//         assertEquals("generated", result);
//         // The stored key should retain the original case supplied
//         assertTrue(map.keySet().contains("NeW"));
//         assertEquals("generated", map.get("new"));
//     }

    // Mapping function receives original CaseInsensitiveString key
//     @Test
//     void computeIfAbsentMappingFunctionReceivesOriginalKey() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         // returns the original string
//         Function<CaseInsensitiveString, String> mapper = k -> k.toString();
//         CaseInsensitiveString cis = new CaseInsensitiveString("MiXeD");
//         String result = map.computeIfAbsent(cis, mapper);
//         assertEquals("MiXeD", result);
//         // Verify the key stored keeps original case
//         assertTrue(map.keySet().contains("MiXeD"));
//     }

    // Mapping function returns null – no insertion
    @Test
    void computeIfAbsentMappingReturnsNullNoInsertion() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        String result = map.computeIfAbsent("orange", k -> null);
        assertNull(result);
        // Ensure the key is not present after the call
        assertFalse(map.containsKey("orange"));
    }

    // Existing null value – mapping function not called
    @Test
    void computeIfAbsentExistingNullValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("grape", null);
        Function<String, String> badMapper = k -> {
            throw new AssertionError("Mapping function should not be called");
        };
        String result = map.computeIfAbsent("grape", badMapper);
        assertNull(result);
        // The entry should still exist with a null value
        assertTrue(map.containsKey("grape"));
        assertNull(map.get("grape"));
    }

    // Exception propagation from mapping function
    @Test
    void computeIfAbsentMappingFunctionThrowsException() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        Function<String, String> mapper = k -> {
            throw new IllegalStateException("boom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.computeIfAbsent("errorKey", mapper));
        assertEquals("boom", ex.getMessage());
        // Verify that the map has not been modified
        assertFalse(map.containsKey("errorKey"));
    }

    // Non‑String key handling – integer key (already covered, but repeat with lambda)
    @Test
    void computeIfAbsentNonStringKeyLambda() {
        CaseInsensitiveMap<Integer, Integer> map = new CaseInsensitiveMap<>();
        Integer result = map.computeIfAbsent(42, k -> k * 2);
        assertEquals(84, result);
        assertEquals(84, map.get(42));
    }

    // Case‑insensitive key with existing canonical entry (value present) – duplicate of earlier test
//     @Test
//     void computeIfAbsentCaseInsensitiveExistingCanonicalEntry() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         map.put("test", "value1");
//         Function<CaseInsensitiveString, String> badMapper = k -> {
//             throw new AssertionError("Mapping function should not be called");
//         };
//         CaseInsensitiveString cis = new CaseInsensitiveString("TeSt");
//         String result = map.computeIfAbsent(cis, badMapper);
//         assertEquals("value1", result);
//     }

    // Exception handling – null key with non‑nullable backing map (ConcurrentHashMap)
    @Test
    void computeIfAbsentNullKeyOnConcurrentHashMapThrowsNPE() {
        // does not permit null keys
        Map<String, String> backing = new ConcurrentHashMap<>();
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(backing);
        Function<String, String> mapper = k -> "generatedValue";
        assertThrows(NullPointerException.class, () -> map.computeIfAbsent(null, mapper));
    }

    // Exception handling – unmodifiable backing map
    @Test
    void computeIfAbsentOnUnmodifiableMapThrowsUnsupportedOperation() {
        Map<String, String> mutable = new HashMap<>();
        Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(unmodifiable);
        Function<String, String> mapper = k -> "value";
        assertThrows(UnsupportedOperationException.class, () -> map.computeIfAbsent("immutableKey", mapper));
    }

    // Exception handling – key type mismatch (ClassCastException)
    @Test
    void computeIfAbsentKeyTypeMismatchThrowsClassCastException() {
        /* Use a raw map to allow passing an Object key at compile time.
         * The runtime behavior will still attempt to cast the key to String,
         * resulting in a ClassCastException as intended by the test. */
        @SuppressWarnings({ "rawtypes", "unchecked" })
        CaseInsensitiveMap map = new CaseInsensitiveMap<>();
        Function<Object, String> mapper = k -> "valueForObjectKey";
        Object badKey = new Object();
        // The generic type is erased at runtime; the internal convertKey will attempt a cast to String
        assertThrows(ClassCastException.class, () -> map.computeIfAbsent(badKey, (Function) mapper));
    }

    // Exception handling – value type mismatch (ClassCastException)
    @Test
    void computeIfAbsentValueTypeMismatchThrowsClassCastException() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        // returns Object, not String
        Function<String, Object> mapper = k -> new Object();
        assertThrows(ClassCastException.class, () -> map.computeIfAbsent("validKey", (Function) mapper));
    }
}