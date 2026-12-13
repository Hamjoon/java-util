package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;

class TimestampConversions_toDuration_Test {

    /**
     * Converter instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions gives us the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release reference – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Supplies the different illegal argument combinations described in the JSON test case.
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// 1. Both parameters null – the cast to Timestamp succeeds (null) but timestamp.toInstant() NPEs
        Arguments.of(null, null, NullPointerException.class, "Pass null 'from' and null 'converter' – expect NullPointerException"), // 2. Wrong type (String) – cast fails before any method call
        Arguments.of("2023-01-01", null, ClassCastException.class, "Pass a String instead of Timestamp – expect ClassCastException"), // 3. Wrong type (java.util.Date) – cast fails before any method call
        Arguments.of(new Date(), null, ClassCastException.class, "Pass a java.util.Date instead of Timestamp – expect ClassCastException"));
    }

    @Test
    void toDuration_returnsCorrectDuration_forValidTimestamp() {
        // GIVEN: a known Timestamp value
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:34:56.789");
        // WHEN: converting to Duration via the static method
        Duration actual = TimestampConversions.toDuration(ts, converter);
        // THEN: the result must equal the duration between the epoch and the timestamp's instant
        Instant expectedInstant = ts.toInstant();
        Duration expected = Duration.between(Instant.EPOCH, expectedInstant);
        assertEquals(expected, actual, "Duration should represent the elapsed time since the epoch");
    }

    @Test
    void toDuration_throwsNullPointerException_whenSourceIsNull() {
        // GIVEN: a null source object (converter is non‑null, but it is irrelevant)
        Object nullSource = null;
        // WHEN / THEN: a NullPointerException is expected because the method casts directly to Timestamp
        assertThrows(NullPointerException.class, () -> TimestampConversions.toDuration(nullSource, converter), "Calling toDuration with a null source should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("exceptionCases")
    void test_toDuration_exceptions(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // The method does not use the converter, but we still pass the supplied value
        assertThrows(expectedException, () -> TimestampConversions.toDuration(from, conv), description);
    }
}