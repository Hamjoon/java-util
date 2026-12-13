package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toBigDecimal_Test {

    // The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
    @Mock
    private Converter mockConverter;

    /**
     * A mock that throws on any interaction – used to ensure the method really ignores the converter.
     */
    private static Converter throwingConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock that throws a RuntimeException for any invoked method.
        throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
    }

    /**
     * Supplies the arguments for {@link #toBigDecimal_cases(Object, String, Object, String)}.
     *
     * The data mirrors the JSON test cases, using simple identifiers for the
     * converter argument so that the provider can be static.
     */
    static Stream<Arguments> toBigDecimalProvider() {
        return Stream.of(// true → ONE, converter = null
        Arguments.of(Boolean.TRUE, "null", BigDecimal.ONE, "When the input object is Boolean.TRUE the method should return BigDecimal.ONE regardless of the converter (converter is null)."), // false → ZERO, converter = null
        Arguments.of(Boolean.FALSE, "null", BigDecimal.ZERO, "When the input object is Boolean.FALSE the method should return BigDecimal.ZERO."), // true → ONE, converter = mock
        Arguments.of(Boolean.TRUE, "mock", BigDecimal.ONE, "A non‑null Converter instance is supplied but it is not used; the method still returns BigDecimal.ONE for Boolean.TRUE."), // null input → NPE
        Arguments.of(null, "null", NullPointerException.class, "Passing a null 'from' argument leads to a NullPointerException when the Boolean is unboxed."), // non‑boolean input → ClassCastException
        Arguments.of("true", "null", ClassCastException.class, "If the supplied object is not a Boolean (e.g., a String), a ClassCastException is thrown during the cast."), // false → ZERO, converter = mock
        Arguments.of(Boolean.FALSE, "mock", BigDecimal.ZERO, "When the input object is Boolean.FALSE and a non‑null Converter is supplied, the method still returns BigDecimal.ZERO because the converter is ignored."), // true → ONE, converter = throwing mock
        Arguments.of(Boolean.TRUE, "throwing", BigDecimal.ONE, "Even if the provided Converter throws an exception when any of its methods are invoked, toBigDecimal does not call the converter and should return BigDecimal.ONE for Boolean.TRUE."));
    }

    @Test
    void toBigDecimal_whenTrue_returnsOne() {
        // given
        Boolean from = Boolean.TRUE;
        // when
        BigDecimal result = BooleanConversions.toBigDecimal(from, mockConverter);
        // then
        assertEquals(BigDecimal.ONE, result, "True should be converted to BigDecimal.ONE");
    }

    @Test
    void toBigDecimal_whenFalse_returnsZero() {
        // given
        Boolean from = Boolean.FALSE;
        // when
        BigDecimal result = BooleanConversions.toBigDecimal(from, mockConverter);
        // then
        assertEquals(BigDecimal.ZERO, result, "False should be converted to BigDecimal.ZERO");
    }

    @Test
    void toBigDecimal_whenNull_throwsNullPointerException() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toBigDecimal(from, mockConverter), "Null input should cause NullPointerException due to unboxing");
    }

    @Test
    void toBigDecimal_whenNotBoolean_throwsClassCastException() {
        // given
        Object from = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toBigDecimal(from, mockConverter), "Non‑Boolean input should cause ClassCastException");
    }

    /**
     * Parameterized test covering all scenarios described in the JSON test case list.
     *
     * @param from          the input object to convert
     * @param converterId   identifier for the converter to use ("null", "mock", "throwing")
     * @param expected      either a {@link BigDecimal} result or an {@link Exception} class
     * @param description   human‑readable description of the scenario (used as the test name)
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("toBigDecimalProvider")
    void toBigDecimal_cases(Object from, String converterId, Object expected, String description) {
        // Resolve the appropriate Converter instance based on the identifier.
        Converter converter;
        switch(converterId) {
            case "null":
                converter = null;
                break;
            case "mock":
                converter = mockConverter;
                break;
            case "throwing":
                converter = throwingConverter;
                break;
            default:
                throw new IllegalArgumentException("Unknown converterId: " + converterId);
        }
        // If the expected value is an exception class, verify that the call throws it.
        if (expected instanceof Class<?>) {
            Class<? extends Throwable> exceptionClass = (Class<? extends Throwable>) expected;
            assertThrows(exceptionClass, () -> BooleanConversions.toBigDecimal(from, converter), description);
        } else {
            // Otherwise we expect a successful conversion to a BigDecimal.
            BigDecimal result = BooleanConversions.toBigDecimal(from, converter);
            assertEquals(expected, result, description);
        }
    }
}
