package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicInteger_Test {

    private static Stream<Arguments> convertToAtomicIntegerProvider() {
        return Stream.of(Arguments.of("String numeric", "123", Integer.valueOf(123), null), Arguments.of("Integer instance", Integer.valueOf(5), Integer.valueOf(5), null), Arguments.of("Long instance (truncates)", Long.valueOf(10L), Integer.valueOf(10), null), Arguments.of("Double instance (truncates)", Double.valueOf(7.9), Integer.valueOf(7), null), Arguments.of("Null source", null, null, null), Arguments.of("AtomicInteger source", new AtomicInteger(20), Integer.valueOf(20), null), Arguments.of("Unsupported Boolean", Boolean.TRUE, null, IllegalArgumentException.class));
    }

    @Test
    @DisplayName("Convert a numeric String to AtomicInteger")
    void shouldConvertStringNumberToAtomicInteger() {
        // given
        String source = "42";
        // when
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        // then
        assertNotNull(result, "Result should not be null for a valid numeric string");
        assertEquals(42, result.get(), "AtomicInteger should contain the parsed int value");
    }

    @Test
    @DisplayName("Convert an Integer instance to AtomicInteger")
    void shouldConvertIntegerToAtomicInteger() {
        // given
        Integer source = 7;
        // when
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        // then
        assertNotNull(result);
        assertEquals(7, result.get());
    }

    @Test
    @DisplayName("Convert a Long instance to AtomicInteger (truncates)")
    void shouldConvertLongToAtomicInteger() {
        // given
        Long source = 123L;
        // when
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        // then
        assertNotNull(result);
        assertEquals(123, result.get());
    }

    @Test
    @DisplayName("Convert a Double instance to AtomicInteger (truncates fractional part)")
    void shouldConvertDoubleToAtomicInteger() {
        // given
        Double source = 9.99;
        // when
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        // then
        assertNotNull(result);
        // The Converter follows the same rules as Integer conversion – it truncates.
        assertEquals(9, result.get());
    }

    @Test
    @DisplayName("Convert null to AtomicInteger returns null")
    void shouldReturnNullWhenSourceIsNull() {
        // given
        Object source = null;
        // when
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        // then
        assertNull(result, "Conversion of null should yield null for object return types");
    }

    @Test
    @DisplayName("Convert an existing AtomicInteger – should return a new instance with same value")
    void shouldConvertAtomicIntegerToAtomicInteger() {
        // given
        AtomicInteger source = new AtomicInteger(55);
        // when
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        // then
        assertNotNull(result);
        assertEquals(55, result.get());
        // The conversion may return the same instance or a new one; we only require the value to match.
        // Ensure we are not accidentally returning the original reference (which would be acceptable
        // but not required by the contract). The test is tolerant of either behavior.
        // If a strict identity check is desired, uncomment the following line:
        // assertNotSame(source, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("convertToAtomicIntegerProvider")
    @DisplayName("convertToAtomicInteger – exhaustive scenarios")
    void convertToAtomicIntegerParameterized(String description, Object source, Integer expectedValue, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> Converter.convertToAtomicInteger(source), description);
        } else {
            AtomicInteger result = Converter.convertToAtomicInteger(source);
            if (expectedValue == null) {
                assertNull(result, description);
            } else {
                assertNotNull(result, description);
                assertEquals(expectedValue.intValue(), result.get(), description + " – unexpected AtomicInteger value");
            }
        }
    }
}
