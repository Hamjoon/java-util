package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toAtomicLong_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no state leaks between tests.
        converter = null;
    }

    /**
     * Supplies the invalid input combinations together with the expected
     * exception type. The order matches the JSON description.
     */
//     private static Stream<Arguments> provideInvalidInputs() {
//         // a valid Converter instance for the cases that need one
//         Converter validConverter = new Converter(new ConverterOptions());
//         return Stream.of(// 1. Null converter – should raise NullPointerException (any non‑null source)
//         Arguments.of("123", null, NullPointerException.class, "Null converter should cause NPE"), // 2. Unsupported type (Boolean) – IllegalArgumentException
//         Arguments.of(Boolean.TRUE, validConverter, IllegalArgumentException.class, "Boolean source is not convertible to long"), // 3. Non‑numeric string – NumberFormatException
//         Arguments.of("abc", validConverter, NumberFormatException.class, "Non‑numeric string cannot be parsed as long"), // 4. Overflowing BigInteger – ArithmeticException
//         Arguments.of(new BigInteger("123456789012345678901234567890"), validConverter, ArithmeticException.class, "BigInteger exceeding long range should overflow"));
//     }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        Long source = 123L;
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsParsedValue() {
        String source = "456";
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(456L, result.get());
    }

    @Test
    void toAtomicLong_fromInteger_returnsLongValue() {
        Integer source = 78;
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(78L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZero() {
        Object source = null;
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_fromLocalDate_returnsEpochDay() {
        // LocalDate is converted to a long representing epoch day.
        // one day after epoch
        LocalDate source = LocalDate.of(1970, 1, 2);
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(1L, result.get());
    }

    /**
     * Parameterised test that checks the method throws the expected exception
     * for a variety of invalid inputs.
     *
     * @param from            the source object supplied to {@code toAtomicLong}
     * @param conv            the {@link Converter} instance (may be {@code null})
     * @param expectedType    the type of exception we expect
     * @param description     a short description (used only for readability)
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideInvalidInputs")
    void testToAtomicLongExceptions(Object from, Converter conv, Class<? extends Throwable> expectedType, String description) {
        assertThrows(expectedType, () -> LocalDateConversions.toAtomicLong(from, conv), () -> "Expected " + expectedType.getSimpleName() + " for case: " + description);
    }
}