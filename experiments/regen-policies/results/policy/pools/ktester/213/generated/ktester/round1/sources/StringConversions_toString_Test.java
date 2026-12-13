package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.UUID;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toString_Test {

    @Mock
    private Converter // Converter is not used by the method under test
    mockConverter;

    class Custom {

        @Override
        public String toString() {
            return "custom-value";
        }
    }

    private static Stream<Arguments> nullHandlingProvider() {
        // Both arguments null – expected result is null
        return Stream.of(arguments(null, null, null));
    }

    private static Stream<Arguments> nonNullNullConverterProvider() {
        return Stream.of(arguments("Hello World", "Hello World"), arguments(123, "123"), arguments(true, "true"), arguments(DayOfWeek.MONDAY, "MONDAY"), arguments(new BigDecimal("123.45"), "123.45"));
    }

    private static Stream<Arguments> nonNullNonNullConverterProvider() {
        return Stream.of(arguments("Converter Test", "Converter Test"), arguments(UUID.fromString("00000000-0000-0000-0000-000000000001"), "00000000-0000-0000-0000-000000000001"), arguments(new Object() {

            @Override
            public String toString() {
                return "CustomObject";
            }
        }, "CustomObject"));
    }

    private static Stream<Arguments> exceptionPropagationProvider() {
        return Stream.of(arguments(new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("boom");
            }
        }, IllegalStateException.class), arguments(new Object() {

            @Override
            public String toString() {
                throw new NullPointerException();
            }
        }, NullPointerException.class), arguments(new Object() {

            @Override
            public String toString() {
                throw new AssertionError("error");
            }
        }, AssertionError.class));
    }

    @Test
    void toString_returnsNullWhenSourceIsNull() {
        String result = StringConversions.toString(null, mockConverter);
        assertNull(result, "Expected null when source object is null");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_returnsStringRepresentationOfStringObject() {
        String source = "hello world";
        String result = StringConversions.toString(source, mockConverter);
        assertEquals(source, result, "Expected the original string to be returned");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_returnsStringRepresentationOfCustomObject() {
        class Custom {

            @Override
            public String toString() {
                return "custom-value";
            }
        }
        Custom custom = new Custom();
        String result = StringConversions.toString(custom, mockConverter);
        assertEquals("custom-value", result, "Expected the overridden toString() value");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_ignoresConverterEvenIfItHasSideEffects() {
        // Create a mock that would throw if any method were called
        Converter strictMock = org.mockito.Mockito.mock(Converter.class, invocation -> {
            throw new AssertionError("Converter should not be invoked");
        });
        String source = "test";
        String result = StringConversions.toString(source, strictMock);
        assertEquals("test", result);
        // No verification needed – the mock would have thrown on any interaction
    }

    /**
     * Group: Null handling – the method must return {@code null} when the source is {@code null},
     * irrespective of the converter (including a {@code null} converter).
     */
    @ParameterizedTest(name = "[{index}] from=null, converter={1}")
    @MethodSource("nullHandlingProvider")
    void toString_nullHandling(Object from, Converter converter, String expected) {
        String result = StringConversions.toString(from, converter);
        assertEquals(expected, result);
        // The converter must never be touched
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }

    /**
     * Group: Non‑null handling with a {@code null} converter.
     * The method should simply return {@code from.toString()}.
     */
    @ParameterizedTest(name = "[{index}] from={0} (converter=null) => {2}")
    @MethodSource("nonNullNullConverterProvider")
    void toString_nonNull_nullConverter(Object from, String expected) {
        String result = StringConversions.toString(from, null);
        assertEquals(expected, result);
    }

    /**
     * Group: Non‑null handling with a non‑null {@link Converter}.
     * The converter is ignored – we still expect the object's {@code toString()} result.
     */
    @ParameterizedTest(name = "[{index}] from={0} (converter=mock) => {2}")
    @MethodSource("nonNullNonNullConverterProvider")
    void toString_nonNull_nonNullConverter(Object from, String expected) {
        // Create a fresh mock for each invocation – it must stay untouched
        Converter dummyConverter = mock(Converter.class);
        String result = StringConversions.toString(from, dummyConverter);
        assertEquals(expected, result);
        verifyNoInteractions(dummyConverter);
    }

    /**
     * Group: Exception propagation.
     * If the object's {@code toString()} throws, the same exception must be propagated.
     */
    @ParameterizedTest(name = "[{index}] from={0} throws {1}")
    @MethodSource("exceptionPropagationProvider")
    void toString_exceptionPropagation(Object from, Class<? extends Throwable> expectedException) {
        // The converter is irrelevant – we pass null for brevity
        assertThrows(expectedException, () -> StringConversions.toString(from, null));
    }
}
