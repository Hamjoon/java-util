package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toAtomicInteger_Test {

    @Mock
    private Converter // Converter is not used by the method, mock is sufficient
    mockConverter;

    /**
     * Regular mock – the method must not call any method on it.
     */
    @Mock
    private Converter regularMockConverter;

    /**
     * Mock that throws on any interaction – used to prove the method never touches the converter.
     */
    private static Converter exceptionThrowingConverter;

    private static final class ArgumentsHolder {

        final Object from;

        final Converter converter;

        final Class<?> expectedType;

        final String description;

        ArgumentsHolder(Object from, Converter converter, Class<?> expectedType, String description) {
            this.from = from;
            this.converter = converter;
            this.expectedType = expectedType;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock that throws a RuntimeException for any invoked method.
        exceptionThrowingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
    }

//     private static Stream<ArgumentsHolder> toAtomicIntegerProvider() {
//         return argumentsHolderProvider().map(h -> Arguments.of(h.from, h.converter, h.expectedType, h.description));
//     }

    // JUnit 5 requires a method that converts the holder to Arguments.
//     private static Stream<org.junit.jupiter.params.provider.Arguments> toAtomicIntegerProvider() {
//         return BooleanConversions_toAtomicInteger_Test.toAtomicIntegerProvider().map(h -> org.junit.jupiter.params.provider.Arguments.of(h.from, h.converter, h.expectedType, h.description));
//     }

    /**
     * Provides the raw {@link ArgumentsHolder} objects for the parameterised test.
     */
    private Stream<ArgumentsHolder> argumentsHolderProvider() {
        return Stream.of(// 1. String "true" -> ClassCastException
        new ArgumentsHolder("true", regularMockConverter, ClassCastException.class, "String source should cause ClassCastException"), // 2. Boolean.TRUE with a non‑null dummy converter (still returns 1)
        new ArgumentsHolder(Boolean.TRUE, regularMockConverter, AtomicInteger.class, "Boolean.TRUE with regular mock converter must return 1"), // 3. Boolean.FALSE with a non‑null dummy converter (still returns 0)
        new ArgumentsHolder(Boolean.FALSE, regularMockConverter, AtomicInteger.class, "Boolean.FALSE with regular mock converter must return 0"), // 4. new Boolean(true) -> 1
        new ArgumentsHolder(Boolean.valueOf(true), regularMockConverter, AtomicInteger.class, "Explicit Boolean constructor true should yield 1"), // 5. Boolean.valueOf(\"false\") -> 0
        new ArgumentsHolder(Boolean.valueOf("false"), regularMockConverter, AtomicInteger.class, "Boolean.valueOf(\"false\") should yield 0"), // 6. Boolean.TRUE with exception‑throwing converter -> 1
        new ArgumentsHolder(Boolean.TRUE, exceptionThrowingConverter, AtomicInteger.class, "ExceptionThrowingConverter must not affect conversion of true"), // 7. Boolean.FALSE with exception‑throwing converter -> 0
        new ArgumentsHolder(Boolean.FALSE, exceptionThrowingConverter, AtomicInteger.class, "ExceptionThrowingConverter must not affect conversion of false"));
    }

    @Test
    void toAtomicInteger_TrueBoolean_ReturnsAtomicIntegerWithOne() {
        Boolean input = Boolean.TRUE;
        AtomicInteger result = BooleanConversions.toAtomicInteger(input, regularMockConverter);
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.get(), "AtomicInteger value should be 1 for true");
        Mockito.verifyNoInteractions(regularMockConverter);
    }

    @Test
    void toAtomicInteger_FalseBoolean_ReturnsAtomicIntegerWithZero() {
        Boolean input = Boolean.FALSE;
        AtomicInteger result = BooleanConversions.toAtomicInteger(input, regularMockConverter);
        assertNotNull(result, "Result should not be null");
        assertEquals(0, result.get(), "AtomicInteger value should be 0 for false");
        Mockito.verifyNoInteractions(regularMockConverter);
    }

    @Test
    void toAtomicInteger_NullInput_ThrowsNullPointerException() {
        Object input = null;
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicInteger(input, regularMockConverter), "Passing null should result in NullPointerException due to unboxing");
        Mockito.verifyNoInteractions(regularMockConverter);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toAtomicIntegerProvider")
    void toAtomicInteger_VariousInputs_ReturnExpected(Object from, Converter converter, Class<?> expectedType, String description) {
        // When the expected type is an exception, we assert that it is thrown.
        if (expectedType == ClassCastException.class) {
            assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicInteger(from, converter), description);
            Mockito.verifyNoInteractions(converter);
            return;
        }
        // Normal successful conversion
        AtomicInteger result = BooleanConversions.toAtomicInteger(from, converter);
        assertNotNull(result, "Result must not be null – " + description);
        assertTrue(result instanceof AtomicInteger, "Result must be an AtomicInteger – " + description);
        // Determine expected numeric value based on the Boolean source.
        boolean boolValue = ((Boolean) from).booleanValue();
        int expected = boolValue ? 1 : 0;
        assertEquals(expected, result.get(), "AtomicInteger value mismatch – " + description);
        // Verify that the converter was never used.
        Mockito.verifyNoInteractions(converter);
    }

    @Test
    void toAtomicInteger_ReturnsDistinctInstances() {
        Boolean input = Boolean.TRUE;
        AtomicInteger first = BooleanConversions.toAtomicInteger(input, regularMockConverter);
        AtomicInteger second = BooleanConversions.toAtomicInteger(input, regularMockConverter);
        assertNotSame(first, second, "Each call must return a new AtomicInteger instance");
        assertEquals(1, first.get(), "First instance should hold 1");
        assertEquals(1, second.get(), "Second instance should also hold 1");
        Mockito.verifyNoInteractions(regularMockConverter);
    }
}