package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Converter_isSimpleTypeConversionSupported_Test {

    /**
     * The instance under test – created fresh for every test method.
     */
    private Converter converter;

    /* --------------------------------------------------------------------- */
    static class SubObject {
        // No special behaviour – just a plain class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a clean Converter instance (caches are static, but the
        // first call will populate them; subsequent calls reuse the same static data,
        // which is fine for our purposes).
        converter = new Converter(defaultOptions());
        // verification purposes.
        converter = new Converter(defaultOptions());
    }

    /**
     * Simple {@link ConverterOptions} implementation that uses the defaults.
     */
    private static ConverterOptions defaultOptions() {
        return new ConverterOptions() {

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }
        };
    }

    /**
     * Test data for the “Cache Hit” group.
     */
    static Stream<Arguments> cacheHitProvider() {
        return Stream.of(// (String → Integer) – a known supported conversion
        Arguments.of(String.class, Integer.class, true, "Cache hit for a supported conversion"), // (String → Date) – supported, but we will verify that a cached UNSUPPORTED
        // marker would lead to false. Since we cannot inject the UNSUPPORTED marker,
        // we simply assert the real behaviour (true) and rely on the second call
        // to hit the cache.
        Arguments.of(String.class, Date.class, true, "Cache hit for another supported conversion"));
    }

    /**
     * Test data for the “Collection Types” group.
     */
    static Stream<Arguments> collectionTypesProvider() {
        return Stream.of(Arguments.of(int[].class, String.class, false, "Array source should be rejected"), Arguments.of(String.class, int[].class, false, "Array target should be rejected"), Arguments.of(byte[].class, char[].class, false, "Both source and target are arrays"), Arguments.of(List.class, String.class, false, "Source is a Collection"), Arguments.of(String.class, Set.class, false, "Target is a Collection"));
    }

    /**
     * Test data for the “Number Source Special Case” group.
     */
    static Stream<Arguments> numberSourceProvider() {
        return Stream.of(Arguments.of(Number.class, Integer.class, true, "Number → Integer delegates via Long and succeeds"), Arguments.of(Number.class, UUID.class, false, "Number → UUID has no Long‑based conversion"));
    }

    /**
     * Test data for the “Direct Conversion Support” group.
     */
    static Stream<Arguments> directConversionProvider() {
        return Stream.of(Arguments.of(String.class, Integer.class, true, "Direct String → Integer conversion exists"), Arguments.of(String.class, Thread.class, false, "No direct conversion for String → Thread"));
    }

    /**
     * Test data for the “Inherited Conversion” group.
     */
    static Stream<Arguments> inheritedConversionProvider() {
        return Stream.of(// Timestamp extends Date; Date → String exists, so inherited lookup succeeds.
        Arguments.of(Timestamp.class, String.class, true, "Timestamp → String via Date inheritance"), // SubObject is a custom class without any conversion chain.
        Arguments.of(SubObject.class, Integer.class, false, "SubObject → Integer has no conversion"));
    }

    /**
     * Test data for the “Cache Miss Failure” group.
     */
    static Stream<Arguments> cacheMissFailureProvider() {
        return Stream.of(Arguments.of(LocalDate.class, ZoneId.class, false, "LocalDate → ZoneId has no conversion, should be cached as unsupported"));
    }

    /**
     * Test data for the “Null Parameters” group.
     */
    static Stream<Arguments> nullParametersProvider() {
        return Stream.of(Arguments.of(null, String.class, NullPointerException.class, "Null source should cause NPE"), Arguments.of(String.class, null, NullPointerException.class, "Null target should cause NPE"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void simpleDirectConversionIsSupported() {
        assertTrue(converter.isSimpleTypeConversionSupported(String.class, Integer.class), "String → Integer should be a supported simple conversion");
        // second call hits the cache – result must be identical
        assertTrue(converter.isSimpleTypeConversionSupported(String.class, Integer.class), "Cached result for String → Integer should still be true");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void arraySourceOrTargetIsNotSupported() {
        assertFalse(converter.isSimpleTypeConversionSupported(int[].class, String.class), "Array source should not be considered a simple conversion");
        assertFalse(converter.isSimpleTypeConversionSupported(String.class, int[].class), "Array target should not be considered a simple conversion");
    }

    @Test
    void collectionSourceOrTargetIsNotSupported() {
        assertFalse(converter.isSimpleTypeConversionSupported(List.class, String.class), "Collection source should not be considered a simple conversion");
        assertFalse(converter.isSimpleTypeConversionSupported(String.class, Set.class), "Collection target should not be considered a simple conversion");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void numberSourceDelegatesViaLong() {
        // Number → Integer is not a direct conversion, but the method should
        // delegate to Long → Integer, which is supported.
        assertTrue(converter.isSimpleTypeConversionSupported(Number.class, Integer.class), "Number source should be delegated via Long and be supported");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void dateTimeConversionIsSupported() {
        assertTrue(converter.isSimpleTypeConversionSupported(LocalDate.class, Date.class), "LocalDate → Date should be a supported simple conversion");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void inheritedConversionIsSupported() {
        // Integer is a subclass of Number; the converter should find an
        // inherited conversion path.
        assertTrue(converter.isSimpleTypeConversionSupported(Integer.class, Number.class), "Integer → Number should be supported via inheritance lookup");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unsupportedConversionReturnsFalse() {
        // There is no built‑in conversion from String to Thread.
        assertFalse(converter.isSimpleTypeConversionSupported(String.class, Thread.class), "String → Thread is not a supported conversion");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullArgumentsAreHandledGracefully() {
        // The implementation does not guard against nulls, so we expect a
        // NullPointerException – the test asserts that the exception type is
        // consistent (this documents the current contract).
        assertThrows(NullPointerException.class, () -> converter.isSimpleTypeConversionSupported(null, String.class));
        assertThrows(NullPointerException.class, () -> converter.isSimpleTypeConversionSupported(String.class, null));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("cacheHitProvider")
    void cacheHit(Class<?> source, Class<?> target, boolean expected, String description) {
        // First call – populates the cache
        boolean first = converter.isSimpleTypeConversionSupported(source, target);
        assertEquals(expected, first, "First call result differs from expectation");
        // Second call – should hit the cache and return the same value
        boolean second = converter.isSimpleTypeConversionSupported(source, target);
        assertEquals(first, second, "Second call (cache hit) should return the same result");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("collectionTypesProvider")
    void collectionTypesAreNotSupported(Class<?> source, Class<?> target, boolean expected, String description) {
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("numberSourceProvider")
    void numberSourceSpecialCase(Class<?> source, Class<?> target, boolean expected, String description) {
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("directConversionProvider")
    void directConversionSupport(Class<?> source, Class<?> target, boolean expected, String description) {
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("inheritedConversionProvider")
    void inheritedConversionLookup(Class<?> source, Class<?> target, boolean expected, String description) {
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("cacheMissFailureProvider")
    void unsupportedConversionIsCachedAsFalse(Class<?> source, Class<?> target, boolean expected, String description) {
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
        // Verify that a second call still returns false (cached UNSUPPORTED)
        assertFalse(converter.isSimpleTypeConversionSupported(source, target), "Second call should still be false (cached failure)");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullParametersProvider")
    void nullArgumentsThrowNPE(Class<?> source, Class<?> target, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> converter.isSimpleTypeConversionSupported(source, target), description);
    }
}