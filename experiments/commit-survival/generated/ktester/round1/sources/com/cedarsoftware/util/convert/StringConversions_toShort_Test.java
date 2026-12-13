package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toShort_Test {

    @Mock
    private Converter // not used by toShort but required by the signature
    converter;

    private static Stream<Arguments> successCases() {
        return Stream.of(// Empty string handling – treated as zero
        Arguments.of("", false, (short) 0), // Valid short literal – parsed directly
        Arguments.of("123", false, (short) 123), // Non‑short numeric format – parsed via the fallback toLong()
        Arguments.of("123.0", false, (short) 123), // Non‑null converter argument – has no effect on the result
        Arguments.of("456", true, (short) 456));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// Number outside short range – triggers IllegalArgumentException
        Arguments.of("40000", false, IllegalArgumentException.class), // Completely non‑numeric string – IllegalArgumentException
        Arguments.of("abc", false, IllegalArgumentException.class), // Non‑String input type – ClassCastException from the cast (String) from
        Arguments.of(123, false, ClassCastException.class), // Sign‑only string – IllegalArgumentException
        Arguments.of("+", false, IllegalArgumentException.class));
    }

    @Test
    void emptyStringReturnsZero() {
        Short result = StringConversions.toShort("", converter);
        assertEquals((short) 0, result);
    }

    @Test
    void validShortStringIsParsed() {
        Short result = StringConversions.toShort("123", converter);
        assertEquals((short) 123, result);
    }

    @Test
    void outOfRangeValueThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toShort("40000", converter));
    }

    @Test
    void nonNumericStringThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toShort("abc", converter));
    }

    @Test
    void nonStringInputCausesClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toShort(12345, converter));
    }

    @ParameterizedTest(name = "[{index}] from=''{0}'' → expected={2}")
    @MethodSource("successCases")
    void testToShortSuccess(Object from, boolean useMockConverter, short expected) {
        Converter conv = useMockConverter ? converter : null;
        Short result = StringConversions.toShort(from, conv);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from=''{0}'' → throws {2}")
    @MethodSource("exceptionCases")
    void testToShortExceptions(Object from, boolean useMockConverter, Class<? extends Throwable> expectedException) {
        Converter conv = useMockConverter ? converter : null;
        assertThrows(expectedException, () -> StringConversions.toShort(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
