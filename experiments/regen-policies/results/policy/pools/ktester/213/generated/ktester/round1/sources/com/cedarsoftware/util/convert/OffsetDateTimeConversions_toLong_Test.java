package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLong_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Simple mock {@link Converter} that always returns {@link Instant#EPOCH}
     * regardless of the input. It is used for the test case where a custom
     * converter should force the result to zero.
     */
//     private static final class MockConverter extends Converter {

        MockConverter() {
//             super(new ConverterOptions());
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> target) {
            // The conversion contract for this mock is to always return
            // Instant.EPOCH when the target type is Instant, otherwise delegate
            // to the real implementation (which will not be reached in our test).
            if (target == Instant.class) {
                return (T) Instant.EPOCH;
            }
            return super.convert(source, target);
        }
    }

    /**
     * Set up a Converter once for the whole test run.
     */
//     @BeforeAll
    static void setupBeforeAll() {
        // The Converter class provides a no‑arg constructor that creates a default
        // configuration. This is sufficient for the tests that need a Converter.
//         converter = new Converter();
    }

    /**
     * Provides the successful conversion inputs and their expected epoch‑millis.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulConversionProvider() {
        return Stream.of(// Instant directly
        org.junit.jupiter.params.provider.Arguments.of(Instant.ofEpochMilli(1_672_576_496_000L), 1_672_576_496_000L), // OffsetDateTime with +02:00 offset (same instant as above)
        org.junit.jupiter.params.provider.Arguments.of(OffsetDateTime.of(2023, 1, 1, 14, 34, 56, 0, ZoneOffset.ofHours(2)), 1_672_576_496_000L), // java.util.Date
        org.junit.jupiter.params.provider.Arguments.of(new Date(1_672_576_496_000L), 1_672_576_496_000L), // Long representing epoch‑millis
        org.junit.jupiter.params.provider.Arguments.of(Long.valueOf(1_672_576_496_000L), 1_672_576_496_000L), // Integer representing epoch‑seconds (needs conversion to millis)
        org.junit.jupiter.params.provider.Arguments.of(Integer.valueOf(1_672_576_496), 1_672_576_496_000L), // ISO‑8601 string
        org.junit.jupiter.params.provider.Arguments.of("2023-01-01T12:34:56Z", 1_672_576_496_000L));
    }

    /**
     * Verify conversion from {@link OffsetDateTime} to epoch‑millis.
     */
//     @Test
//     void toLong_fromOffsetDateTime_returnsCorrectEpochMilli() {
//         // 2023‑01‑01T12:34:56.789+02:00
//         OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 789_000_000, ZoneOffset.ofHours(2));
//         long expected = odt.toInstant().toEpochMilli();
//         long actual = OffsetDateTimeConversions.toLong(odt, null);
//         assertEquals(expected, actual, "Epoch milli produced from OffsetDateTime should match Instant conversion");
//     }

    /**
     * Verify conversion from {@link java.util.Date} to epoch‑millis.
     */
//     @Test
//     void toLong_fromDate_returnsCorrectEpochMilli() {
//         // Create a Date representing the same instant as above.
//         Instant instant = Instant.ofEpochMilli(1_672_123_496_789L);
//         Date date = new Date(instant.toEpochMilli());
//         long expected = instant.toEpochMilli();
//         long actual = OffsetDateTimeConversions.toLong(date, null);
//         assertEquals(expected, actual, "Epoch milli produced from java.util.Date should match its internal value");
//     }

    /**
     * Verify conversion from a {@link java.time.Instant} to epoch‑millis.
     */
//     @Test
//     void toLong_fromInstant_returnsCorrectEpochMilli() {
//         Instant instant = Instant.parse("2022-12-31T23:59:59.999Z");
//         long expected = instant.toEpochMilli();
//         long actual = OffsetDateTimeConversions.toLong(instant, null);
//         assertEquals(expected, actual, "Epoch milli produced from Instant should be its epoch milli value");
//     }

    /**
     * Verify that a {@code null} source yields {@code 0L} (the default for primitive long)
     * according to the Converter contract.
     */
//     @Test
//     void toLong_fromNull_returnsZero() {
//         long actual = OffsetDateTimeConversions.toLong(null, null);
//         assertEquals(0L, actual, "Conversion of null should return 0 for primitive long output");
//     }

    /**
     * Verify conversion from a {@link java.util.Map} that contains a {@code "time"} key.
     * The Converter can turn such a map into an {@link OffsetDateTime} and then to long.
     */
//     @Test
//     void toLong_fromMapWithTimeKey_returnsCorrectEpochMilli() {
//         // The map follows the format used by the Converter for date‑time objects.
//         // 2020‑09‑13T12:26:40Z
//         long epochMilli = 1_600_000_000_000L;
//         Map<String, Object> map = Map.of("time", epochMilli, "offset", "+00:00");
//         long actual = OffsetDateTimeConversions.toLong(map, null);
//         assertEquals(epochMilli, actual, "Map containing 'time' and 'offset' should be converted to the same epoch milli");
//     }

    /**
     * Parameterised test that covers all successful conversion scenarios
     * described in the JSON test specification.
     *
     * @param from     the source object to be converted
     * @param expected the expected epoch‑millis result
     */
    @ParameterizedTest(name = "{index}: toLong({0}) ⇒ {1}")
    @MethodSource("successfulConversionProvider")
    void toLong_successfulConversions(Object from, long expected) {
        long actual = OffsetDateTimeConversions.toLong(from, null);
        assertEquals(expected, actual, () -> "Conversion of " + from + " should yield " + expected);
    }

//     @Test
//     void toLong_nullSourceAndNullConverter_throwsNullPointerException() {
//         // Both parameters are null – the implementation attempts to call
//         // toInstant on a null source which should raise NPE.
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLong(null, null), "Both arguments null should result in NullPointerException");
//     }

//     @Test
//     void toLong_unsupportedSource_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLong(unsupported, null), "Unsupported source type should cause IllegalArgumentException");
//     }

//     @Test
//     void toLong_invalidIsoString_throwsDateTimeParseException() {
//         // month 13 is invalid
//         String badIso = "2023-13-01T00:00:00Z";
//         assertThrows(DateTimeParseException.class, () -> OffsetDateTimeConversions.toLong(badIso, null), "Invalid ISO‑8601 string should cause DateTimeParseException");
//     }

//     @Test
//     void toLong_longMaxValue_overflows_throwsArithmeticException() {
//         // Long.MAX_VALUE interpreted as epoch seconds will overflow when
//         // multiplied by 1_000 to obtain milliseconds.
//         assertThrows(ArithmeticException.class, () -> OffsetDateTimeConversions.toLong(Long.MAX_VALUE, null), "Overflow when converting huge epoch seconds should raise ArithmeticException");
//     }

//     @Test
//     void toLong_converterThrowsRuntimeException_propagates() {
//         // Create a mock Converter that throws a RuntimeException when asked to
//         // convert anything to an Instant.
//         Converter faulty = Mockito.mock(Converter.class);
//         Mockito.when(faulty.convert(any(), eq(Instant.class))).thenThrow(new RuntimeException("forced failure"));
//         // The source string is a valid ISO‑8601 instant, but the converter will
//         // fail before the parsing logic can be applied.
//         assertThrows(RuntimeException.class, () -> OffsetDateTimeConversions.toLong("2023-01-01T12:34:56Z", faulty), "Exception thrown by the Converter must propagate unchanged");
//     }
}