package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.Date;
import java.time.ZoneId;
import java.time.LocalDateTime;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.Instant;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toTimestamp_Test {

    private static Converter converter;

    private static Converter defaultConverter;

//     private static final class SimpleConverter extends Converter {

        SimpleConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (source instanceof LocalDateTime && target == Instant.class) {
                return target.cast(((LocalDateTime) source).atZone(ZoneId.systemDefault()).toInstant());
            }
            return super.convert(source, target);
        }
    }

    /**
     * Simple holder for the data required by the parameterised tests.
     */
    private static final class TimestampCase {

        private final String description;

        private final Object from;

        // either a Timestamp or a Class<? extends Throwable>
        private final Object expected;

        // may be null → use defaultConverter
        private final Converter converter;

        TimestampCase(String description, Object from, Object expected, Converter converter) {
            this.description = description;
            this.from = from;
            this.expected = expected;
            this.converter = converter;
        }

        String description() {
            return description;
        }

        Object from() {
            return from;
        }

        Object expected() {
            return expected;
        }

        Converter converter() {
            return converter;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The library’s Converter class does not provide a public no‑arg constructor.
        // For the purposes of these tests we can pass {@code null} – the
        // BigIntegerConversions implementation treats a {@code null} converter as a request
        // for the default conversion behaviour.
        converter = null;
        defaultConverter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        defaultConverter = null;
    }

    private static Stream<TimestampCase> validConversionCases() {
        // Example of a successful conversion – Instant → Timestamp
        Instant now = Instant.now();
        Timestamp expected = Timestamp.from(now);
        return Stream.of(new TimestampCase("Instant to Timestamp", now, expected, null));
    }

    private static Stream<TimestampCase> additionalConversionCases() {
        // Example where the source type is unsupported and we expect an IllegalArgumentException
        return Stream.of(new TimestampCase("Unsupported type throws IAE", "not a date", IllegalArgumentException.class, null));
    }

    private static Stream<TimestampCase> exceptionCases() {
        // Example of a null source – the method under test throws NullPointerException
        return Stream.of(new TimestampCase("Null source throws NPE", null, NullPointerException.class, null));
    }

    @Test
    void toTimestamp_fromInstant_returnsEquivalentTimestamp() {
        // GIVEN
        Instant now = Instant.now();
        // WHEN
        Timestamp ts = BigIntegerConversions.toTimestamp(now, converter);
        // THEN
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(Timestamp.from(now), ts, "Timestamp should represent the same instant");
    }

    @Test
    void toTimestamp_fromDate_returnsEquivalentTimestamp() {
        // GIVEN
        Date date = new Date();
        // WHEN
        Timestamp ts = BigIntegerConversions.toTimestamp(date, converter);
        // THEN
        assertNotNull(ts, "Timestamp should not be null");
        Timestamp expected = new Timestamp(date.getTime());
        assertEquals(expected, ts, "Timestamp should match the Date's milliseconds value");
    }

    @Test
    void toTimestamp_fromNull_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toTimestamp(nullObj, converter), "Converting a null source should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionCases")
    void validConversions(TimestampCase tc) {
        Object source = tc.from();
        Converter conv = tc.converter() == null ? defaultConverter : tc.converter();
        Timestamp result = BigIntegerConversions.toTimestamp(source, conv);
        assertNotNull(result, "Resulting Timestamp must not be null");
        assertEquals(tc.expected(), result, () -> "Unexpected Timestamp for case: " + tc.description());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalConversionCases")
    void additionalConversions(TimestampCase tc) {
        Object source = tc.from();
        Converter conv = tc.converter() == null ? defaultConverter : tc.converter();
        if (tc.expected() instanceof Class<?> exClass) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> expectedEx = (Class<? extends Throwable>) exClass;
            assertThrows(expectedEx, () -> BigIntegerConversions.toTimestamp(source, conv), () -> "Expected exception for case: " + tc.description());
        } else {
            Timestamp result = BigIntegerConversions.toTimestamp(source, conv);
            assertNotNull(result, "Resulting Timestamp must not be null");
            assertEquals(tc.expected(), result, () -> "Unexpected Timestamp for case: " + tc.description());
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCases")
    void exceptionScenarios(TimestampCase tc) {
        Object source = tc.from();
        Converter conv = tc.converter() == null ? defaultConverter : tc.converter();
        @SuppressWarnings("unchecked")
        Class<? extends Throwable> expectedEx = (Class<? extends Throwable>) tc.expected();
        assertThrows(expectedEx, () -> BigIntegerConversions.toTimestamp(source, conv), () -> "Expected exception for case: " + tc.description());
    }
}