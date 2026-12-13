package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.Date;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

class TimestampConversions_toBigDecimal_Test {

    /**
     * Converter instance used for all tests.
     */
    private Converter converter;

    /**
     * Simple holder for the parameterized test cases.
     */
    private static class ValidCase {

        private final Timestamp timestamp;

        private final Converter converter;

        private final String description;

        ValidCase(Timestamp timestamp, Converter converter, String description) {
            this.timestamp = timestamp;
            this.converter = converter;
            this.description = description;
        }

        Timestamp timestamp() {
            return timestamp;
        }

        Converter converter() {
            return converter;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The default constructor now requires ConverterOptions.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Supplies the valid test cases defined in the JSON specification.
     */
//     private static Stream<ValidCase> validCasesProvider() {
//         // DummyConverter – behaves like the real Converter; we just reuse the default instance.
//         Converter dummyConverter = new Converter(new ConverterOptions());
//         // IdentityConverter – also just the default; the expected value will be computed via InstantConversions.
//         Converter identityConverter = new Converter(new ConverterOptions());
//         return Stream.of(new ValidCase(Timestamp.valueOf("2023-03-15 12:30:45.123"), dummyConverter, "Convert a normal java.sql.Timestamp to BigDecimal using a dummy Converter"), new ValidCase(Timestamp.from(Instant.EPOCH), identityConverter, "Timestamp representing the epoch should be converted to BigDecimal zero"));
//     }

    @Test
    void toBigDecimal_convertsTimestampToBigDecimal() {
        // GIVEN
        // 2022‑01‑01T00:00:00.123Z
        long epochMilli = 1_642_548_800_123L;
        Timestamp timestamp = new Timestamp(epochMilli);
        Instant instant = timestamp.toInstant();
        // WHEN
        BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, converter);
        // THEN
        // The expected value is produced by the same logic that TimestampConversions delegates to.
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(expected, actual, "TimestampConversions.toBigDecimal should delegate to InstantConversions.toBigDecimal");
    }

    @Test
    void toBigDecimal_nullTimestamp_throwsNullPointerException() {
        // GIVEN
        Timestamp nullTimestamp = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toBigDecimal(nullTimestamp, converter), "Passing a null Timestamp should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validCasesProvider")
    void toBigDecimal_validConversions(ValidCase tc) {
        // GIVEN
        Timestamp ts = tc.timestamp();
        Converter conv = tc.converter();
        // WHEN
        BigDecimal actual = TimestampConversions.toBigDecimal(ts, conv);
        // THEN
        // The method delegates to InstantConversions.toBigDecimal, so we compute the expected value
        // using the same delegate to guarantee correctness without hard‑coding numbers.
        Instant instant = ts.toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, conv);
        assertEquals(expected, actual, "TimestampConversions.toBigDecimal should delegate to InstantConversions.toBigDecimal");
    }

    @Test
    void toBigDecimal_nonTimestampObject_throwsClassCastException() {
        // GIVEN
        // java.util.Date, not java.sql.Timestamp
        Date notATimestamp = new Date();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toBigDecimal(notATimestamp, converter), "Providing a non‑Timestamp object should result in ClassCastException");
    }

    @Test
    void toBigDecimal_nullConverter_throwsNullPointerException() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-03-15 12:30:45.123");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toBigDecimal(ts, null), "Passing a null Converter should cause a NullPointerException");
    }

    @Test
    void toBigDecimal_converterThrowsException_propagatesRuntimeException() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-03-15 12:30:45.123");
        // Create a Mockito mock that throws a RuntimeException whenever any method is invoked.
        Converter exceptionThrowingConverter = Mockito.mock(Converter.class);
        Mockito.doThrow(new RuntimeException("forced exception")).when(exceptionThrowingConverter).convert(any(), any());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> TimestampConversions.toBigDecimal(ts, exceptionThrowingConverter), "A RuntimeException thrown by the Converter should propagate");
        assertEquals("forced exception", ex.getMessage(), "The propagated exception should retain the original message");
    }
}