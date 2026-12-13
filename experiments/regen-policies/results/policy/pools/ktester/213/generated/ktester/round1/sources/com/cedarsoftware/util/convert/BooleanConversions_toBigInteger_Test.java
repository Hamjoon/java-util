package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toBigInteger_Test {

    /**
     * Mocked {@link Converter} – not used by the method under test but required by the signature.
     */
    @Mock
    Converter mockConverter;

    /**
     * Provides a stream of arguments:
     * <ul>
     *   <li>the {@code from} object</li>
     *   <li>a {@link Converter} (may be {@code null})</li>
     *   <li>the expected result – either a {@link BigInteger} or an exception class</li>
     *   <li>a description used as the assertion message</li>
     * </ul>
     */
    Stream<Arguments> toBigIntegerCases() {
        return Stream.of(// true with null converter → ONE
        Arguments.of(Boolean.TRUE, null, BigInteger.ONE, "Boolean.TRUE with null converter should return BigInteger.ONE"), // false with null converter → ZERO
        Arguments.of(Boolean.FALSE, null, BigInteger.ZERO, "Boolean.FALSE with null converter should return BigInteger.ZERO"), // non‑boolean Integer → ClassCastException
        Arguments.of(Integer.valueOf(42), null, ClassCastException.class, "Integer input must cause ClassCastException"), // null source → NullPointerException (already tested, but kept for completeness)
        Arguments.of(null, null, NullPointerException.class, "Null source should cause NullPointerException"), // new Boolean(true) with a non‑null converter → ONE
        Arguments.of(new Boolean(true), mockConverter, BigInteger.ONE, "new Boolean(true) with non‑null converter should return BigInteger.ONE"), // new Boolean(false) with a non‑null converter → ZERO
        Arguments.of(new Boolean(false), mockConverter, BigInteger.ZERO, "new Boolean(false) with non‑null converter should return BigInteger.ZERO"), // String "true" → ClassCastException
        Arguments.of("true", mockConverter, ClassCastException.class, "String input must cause ClassCastException"), // Arbitrary Object → ClassCastException
        Arguments.of(new Object(), mockConverter, ClassCastException.class, "Object input must cause ClassCastException"), // primitive boolean (auto‑boxed) with a converter that would throw if used
        // (the method never uses the converter, so no exception is thrown)
        Arguments.of(true, mockConverter, BigInteger.ONE, "Primitive boolean true (auto‑boxed) should return BigInteger.ONE and ignore the converter"));
    }

    @Test
    void trueConvertsToBigIntegerOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        BigInteger result = BooleanConversions.toBigInteger(source, mockConverter);
        // then
        assertEquals(BigInteger.ONE, result, "Boolean.TRUE should be converted to BigInteger.ONE");
    }

    @Test
    void falseConvertsToBigIntegerZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        BigInteger result = BooleanConversions.toBigInteger(source, mockConverter);
        // then
        assertEquals(BigInteger.ZERO, result, "Boolean.FALSE should be converted to BigInteger.ZERO");
    }

    @Test
    void nullSourceThrowsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toBigInteger(source, mockConverter), "Passing null should result in a NullPointerException because of the cast to Boolean");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("toBigIntegerCases")
    void parameterizedToBigIntegerTests(Object from, Converter converter, Object expected, String description) {
        if (expected instanceof Class) {
            // Expected an exception type
            assertThrows((Class<? extends Throwable>) expected, () -> BooleanConversions.toBigInteger(from, converter), description);
        } else {
            // Expected a successful conversion to BigInteger
            BigInteger result = BooleanConversions.toBigInteger(from, converter);
            assertEquals(expected, result, description);
        }
    }
}
