package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_setMaxCacheLengthString_Test {

    /**
     * Reset the global cache and limit after every test so other test suites are not polluted.
     */
    @AfterEach
    void teardownAfterEach() {
        // Restore the default cache length (the library default)
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        // Restore the default cache implementation (capacity 5000, threaded strategy)
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    /* --------------------------------------------------------------------- */
    private static int getMaxCacheLengthString() {
        try {
            Field f = CaseInsensitiveMap.CaseInsensitiveString.class.getDeclaredField("maxCacheLengthString");
            f.setAccessible(true);
            return (int) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access maxCacheLengthString via reflection", e);
        }
    }

    private static Stream<Arguments> invalidLengthProvider() {
        return Stream.of(Arguments.of(5), Arguments.of(-1));
    }

    private static Stream<Arguments> validLengthProvider() {
        return Stream.of(// lower bound (inclusive)
        // just above lower bound
        Arguments.of(10), // typical value
        Arguments.of(11), // large value
        Arguments.of(150), // extreme value
        Arguments.of(10_000), Arguments.of(Integer.MAX_VALUE));
    }

    private static Stream<Arguments> cachingDisabledProvider() {
        // limit 10, string length 11 → not cached
        return Stream.of(// 11 characters
        Arguments.of(10, "ABCDEFGHIJK"));
    }

    private static Stream<Arguments> cachingEnabledProvider() {
        // limit 20, short string "test" (len=4) → cached
        return Stream.of(Arguments.of(20, "test"));
    }

    @Test
    void testSetMaxCacheLengthStringAcceptsValidValue() {
        // The minimum allowed value is 10
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(10));
        // After setting to 10, a string whose length is <=10 must be cached.
        // length 8
        String shortKey = "shortKey";
        CaseInsensitiveMap.CaseInsensitiveString cis1 = CaseInsensitiveMap.CaseInsensitiveString.of(shortKey);
        CaseInsensitiveMap.CaseInsensitiveString cis2 = CaseInsensitiveMap.CaseInsensitiveString.of(shortKey);
        assertSame(cis1, cis2, "Strings within the maxCacheLengthString limit should be cached (same instance)");
    }

//     @Test
//     void testSetMaxCacheLengthStringRejectsInvalidValue() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.setMaxCacheLengthString(length));
//         assertEquals("Max cache String length must be at least 10.", ex.getMessage());
//     }

    @Test
    void testCacheBehaviourChangesWithLimit() {
        // 1. Set limit to the default (100) – a moderately long string should still be cached.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        // length 16 (<100)
        String mediumKey = "mediumLengthKey";
        CaseInsensitiveMap.CaseInsensitiveString cached1 = CaseInsensitiveMap.CaseInsensitiveString.of(mediumKey);
        CaseInsensitiveMap.CaseInsensitiveString cached2 = CaseInsensitiveMap.CaseInsensitiveString.of(mediumKey);
        assertSame(cached1, cached2, "With limit 100, a 16‑char string should be cached");
        // 2. Reduce the limit to the minimum (10). The same 16‑char string is now longer than the limit,
        //    therefore it must NOT be cached – each call should produce a distinct instance.
        CaseInsensitiveMap.setMaxCacheLengthString(10);
        CaseInsensitiveMap.CaseInsensitiveString uncached1 = CaseInsensitiveMap.CaseInsensitiveString.of(mediumKey);
        CaseInsensitiveMap.CaseInsensitiveString uncached2 = CaseInsensitiveMap.CaseInsensitiveString.of(mediumKey);
        assertNotSame(uncached1, uncached2, "With limit 10, a 16‑char string should NOT be cached (different instances)");
        // 3. Verify that a short string (<=10) is still cached after the limit change.
        // length 8
        String shortKey = "shortKey";
        CaseInsensitiveMap.CaseInsensitiveString short1 = CaseInsensitiveMap.CaseInsensitiveString.of(shortKey);
        CaseInsensitiveMap.CaseInsensitiveString short2 = CaseInsensitiveMap.CaseInsensitiveString.of(shortKey);
        assertSame(short1, short2, "Short strings (<= limit) must continue to be cached");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] limit={0}, string=\"{1}\" → not cached")
    @MethodSource("cachingDisabledProvider")
    void testCachingDisabledWhenStringExceedsLimit(int limit, String input) {
        // arrange
        CaseInsensitiveMap.setMaxCacheLengthString(limit);
        // act
        CaseInsensitiveMap.CaseInsensitiveString cis1 = CaseInsensitiveMap.CaseInsensitiveString.of(input);
        CaseInsensitiveMap.CaseInsensitiveString cis2 = CaseInsensitiveMap.CaseInsensitiveString.of(input);
        // assert – two distinct objects because the string length exceeds the limit
        assertNotSame(cis1, cis2, () -> String.format("With limit %d, string \"%s\" (len=%d) should NOT be cached.", limit, input, input.length()));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] limit={0}, string=\"{1}\" → cached")
    @MethodSource("cachingEnabledProvider")
    void testCachingEnabledWhenStringWithinLimit(int limit, String input) {
        // arrange
        CaseInsensitiveMap.setMaxCacheLengthString(limit);
        // act
        CaseInsensitiveMap.CaseInsensitiveString cis1 = CaseInsensitiveMap.CaseInsensitiveString.of(input);
        CaseInsensitiveMap.CaseInsensitiveString cis2 = CaseInsensitiveMap.CaseInsensitiveString.of(input);
        // assert – same instance because the string length is <= limit
        assertSame(cis1, cis2, () -> String.format("With limit %d, string \"%s\" (len=%d) should be cached.", limit, input, input.length()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCacheLengthIncreaseEnablesCachingForPreviouslyUncachedString() {
        // Step 1 – set a small limit so the string is initially NOT cached.
        CaseInsensitiveMap.setMaxCacheLengthString(10);
        // length 12 > 10
        String longString = "LongString12";
        CaseInsensitiveMap.CaseInsensitiveString first = CaseInsensitiveMap.CaseInsensitiveString.of(longString);
        CaseInsensitiveMap.CaseInsensitiveString second = CaseInsensitiveMap.CaseInsensitiveString.of(longString);
        assertNotSame(first, second, "Initially, with limit 10, the 12‑char string must not be cached.");
        // Step 2 – increase the limit so the same string now falls within the cache window.
        CaseInsensitiveMap.setMaxCacheLengthString(15);
        // Two new calls after the limit increase should now return the SAME instance.
        CaseInsensitiveMap.CaseInsensitiveString third = CaseInsensitiveMap.CaseInsensitiveString.of(longString);
        CaseInsensitiveMap.CaseInsensitiveString fourth = CaseInsensitiveMap.CaseInsensitiveString.of(longString);
        assertSame(third, fourth, "After raising the limit to 15, the 12‑char string should be cached (same instance on repeated calls).");
        // Optional sanity check: the newly cached instance is NOT the same as the first uncached one.
        assertNotSame(first, third, "The instance created after the limit increase should be different from the original uncached instance.");
    }
}