package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_toString_Test {

    private LRUCache<Integer, String> lruCache;

    @BeforeEach
    void setupBeforeEach() {
        // The actual cache instance is created in each test via setUpCache(...)
        lruCache = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        lruCache = null;
    }

    /* --------------------------------------------------------------------- */
    private void setUpCache(LRUCache.StrategyType strategy) {
        // Use a small capacity – the exact number is irrelevant for toString tests
        lruCache = new LRUCache<>(5, strategy);
    }

    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Replaces the private {@code strategy} field of {@code lruCache} with the supplied map.
     * This is necessary for tests that need a mocked or custom map implementation.
     */
    private void injectStrategy(Map<?, ?> newStrategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(lruCache, newStrategy);
    }

    /**
     * Supplies the different throwable types that the strategy's {@code toString()}
     * might throw.  The test verifies that the same throwable propagates unchanged.
     */
    static Stream<Throwable> throwableProvider() {
        return Stream.of(new IllegalStateException("illegal state"), new RuntimeException("boom"), new AssertionError("assertion error"));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testToStringEmptyCache(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        // An empty map's toString is "{}"
        assertEquals("{}", lruCache.toString(), "toString() of an empty LRUCache should be \"{}\"");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testToStringWithEntries(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        String s = lruCache.toString();
        // The string should contain each entry in the typical map format
        assertTrue(s.contains("1=A"), "String representation should contain \"1=A\"");
        assertTrue(s.contains("2=B"), "String representation should contain \"2=B\"");
        assertTrue(s.contains("3=C"), "String representation should contain \"3=C\"");
        // The overall format should start with '{' and end with '}'
        assertTrue(s.startsWith("{") && s.endsWith("}"), "String representation should be wrapped in braces");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testToStringWithNullKeyAndValue(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        lruCache.put(null, null);
        lruCache.put(42, null);
        lruCache.put(null, "value");
        String s = lruCache.toString();
        // Verify that null keys and values are rendered as the literal "null"
        // The map cannot contain two entries with the same null key, so the final
        // value for the null key is "value".  Therefore we only assert the presence
        // of the expected entries.
        assertTrue(s.contains("42=null"), "Should contain \"42=null\"");
        assertTrue(s.contains("null=value"), "Should contain \"null=value\"");
        // Ensure the old null=null entry is not present (it was overwritten)
        assertFalse(s.contains("null=null"), "Should not contain \"null=null\" after being overwritten");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testToStringReflectsUpdates(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        String first = lruCache.toString();
        assertTrue(first.contains("1=A"));
        assertTrue(first.contains("2=B"));
        // Update an existing entry and remove another
        lruCache.put(1, "AA");
        lruCache.remove(2);
        String second = lruCache.toString();
        assertTrue(second.contains("1=AA"), "Updated value should be reflected");
        assertFalse(second.contains("2=B"), "Removed entry should no longer appear");
    }

    /**
     * Delegation test – the cache should return exactly the same string as the
     * underlying strategy map, even when the map contains entries.
     */
    @Test
    void testToStringDelegatesToStrategyWithEntries() throws Exception {
        setUpCache(LRUCache.StrategyType.LOCKING);
        Map<String, Integer> mockStrategy = new HashMap<>();
        mockStrategy.put("a", 1);
        mockStrategy.put("b", 2);
        injectStrategy(mockStrategy);
        assertEquals("{a=1, b=2}", lruCache.toString(), "LRUCache.toString() must forward the strategy's toString()");
    }

    /**
     * Delegation test – when the strategy overrides {@code toString()}, that exact
     * string must be returned.
     */
    @Test
    void testToStringCustomStrategyString() throws Exception {
        setUpCache(LRUCache.StrategyType.THREADED);
        @SuppressWarnings("unchecked")
        Map<String, String> mockStrategy = mock(Map.class);
        when(mockStrategy.toString()).thenReturn("CustomStrategyString");
        injectStrategy(mockStrategy);
        assertEquals("CustomStrategyString", lruCache.toString(), "LRUCache.toString() must forward custom strategy string");
    }

    /**
     * Defensive test – if the internal {@code strategy} field is {@code null},
     * {@code toString()} should throw a {@link NullPointerException}.
     */
    @Test
    void testToStringWhenStrategyIsNull() throws Exception {
        setUpCache(LRUCache.StrategyType.LOCKING);
        // force null strategy
        injectStrategy(null);
        assertThrows(NullPointerException.class, () -> lruCache.toString(), "Calling toString() with a null strategy should throw NPE");
    }

    /**
     * Null‑key handling – verifies that the string representation follows the
     * standard Java {@code Map} format when a null key is present.
     */
    @Test
    void testToStringNullKeyHandling() throws Exception {
        setUpCache(LRUCache.StrategyType.LOCKING);
        Map<String, Integer> mockStrategy = new HashMap<>();
        mockStrategy.put(null, 1);
        injectStrategy(mockStrategy);
        assertEquals("{null=1}", lruCache.toString(), "LRUCache.toString() should render null keys as \"null\"");
    }

    /**
     * Null‑value handling – verifies that the string representation follows the
     * standard Java {@code Map} format when a null value is present.
     */
    @Test
    void testToStringNullValueHandling() throws Exception {
        setUpCache(LRUCache.StrategyType.LOCKING);
        Map<String, Integer> mockStrategy = new HashMap<>();
        mockStrategy.put("a", null);
        injectStrategy(mockStrategy);
        assertEquals("{a=null}", lruCache.toString(), "LRUCache.toString() should render null values as \"null\"");
    }

    @ParameterizedTest
    @MethodSource("throwableProvider")
    void testToStringPropagatesThrowable(Throwable toThrow) throws Exception {
        setUpCache(LRUCache.StrategyType.THREADED);
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockStrategy = mock(Map.class);
        when(mockStrategy.toString()).thenThrow(toThrow);
        injectStrategy(mockStrategy);
        // The exact same throwable (or its subclass) must be thrown by LRUCache.toString()
        Throwable thrown = assertThrows(toThrow.getClass(), () -> lruCache.toString(), "LRUCache.toString() must not catch or wrap the strategy's throwable");
        assertSame(toThrow, thrown, "The thrown instance should be the same as the strategy's");
    }
}
