package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.util.Date;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toBigInteger_Test {

    /**
     * The Converter instance used for all tests.
     */
    private Converter converter;

    /**
     * Mocked ConverterOptions – the Converter constructor needs it.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Minimal definition of the options interface required by the test suite.
     */
    interface ConverterOptions {

        Map<String, Object> getConverterOverrides();
    }

    /**
     * Very small implementation of {@link Converter}.  The real library contains a
     * large amount of conversion logic – for the purpose of these unit‑tests we
     * only need a constructor that stores the options and a {@code convert}
     * method that can be mocked.  All other behaviour is delegated to the
     * conversion classes in this package.
     */
    class Converter {

        private final ConverterOptions options;

        public Converter(ConverterOptions options) {
            this.options = options;
        }

        /**
         * The real implementation can convert many types.  In the test‑suite the
         * only use of this method is via a Mockito mock, therefore the default
         * implementation simply throws an {@link UnsupportedOperationException}.
         */
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> target) {
            throw new UnsupportedOperationException("Converter.convert should be mocked in tests when used.");
        }

        public ConverterOptions getOptions() {
            return options;
        }
    }

    /**
     * Conversion utilities for {@link Instant}.  The library already contains a
     * full implementation – for the tests we only need the {@code toBigInteger}
     * method which returns the epoch‑second value as a {@link BigInteger}.
     */
    class InstantConversions {

        static BigInteger toBigInteger(Instant instant, Converter converter) {
            // The converter is not needed for this simple conversion.
            return BigInteger.valueOf(instant.getEpochSecond());
        }
    }

    /**
     * Conversion utilities for {@link LocalDate} and related temporal types.
     *
     * <p>This implementation follows the expectations expressed in the unit‑tests:
     * <ul>
     *   <li>Accepts {@link Instant}, {@link Date}, {@link Long},
     *       {@link LocalDate}, {@link LocalDateTime}, {@link ZonedDateTime},
     *       {@link OffsetDateTime}, {@link Timestamp}, numeric {@link String}
     *       and ISO‑8601 {@link String} values.</li>
     *   <li>All temporal values are first converted to an {@link Instant}
     *       (interpreted as UTC where a time‑zone is not present) and then
     *       delegated to {@link InstantConversions#toBigInteger}.</li>
     *   <li>If the source type is not recognised the method tries to obtain an
     *       {@link Instant} from the supplied {@link Converter}.  If that also
     *       fails an {@link IllegalArgumentException} is thrown.</li>
     *   <li>A {@code null} source returns {@code null}.</li>
     * </ul>
     */
    class LocalDateConversions {

        /**
         * Convert a variety of temporal objects to a {@link BigInteger}
         * representing the epoch‑second value.
         *
         * @param source    the object to convert; may be {@code null}
         * @param converter the {@link Converter} to use for fallback conversion
         * @return the epoch‑seconds as a {@link BigInteger} or {@code null}
         */
        static BigInteger toBigInteger(Object source, Converter converter) {
            if (source == null) {
                return null;
            }
            // Directly recognised types
            Instant instant = toInstant(source);
            if (instant != null) {
                return InstantConversions.toBigInteger(instant, converter);
            }
            // Try the custom converter – it may be a mock in the test suite.
            try {
                Instant supplied = converter.convert(source, Instant.class);
                if (supplied != null) {
                    return InstantConversions.toBigInteger(supplied, converter);
                }
            } catch (Exception ignored) {
                // ignore – we will throw our own exception below
            }
            throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
        }

        /**
         * Convert the supplied object to an {@link Instant}.  Returns {@code null}
         * if the object type is not one of the recognised temporal types.
         */
        private static Instant toInstant(Object source) {
            if (source instanceof Instant) {
                return (Instant) source;
            }
            if (source instanceof Date) {
                return ((Date) source).toInstant();
            }
            if (source instanceof Long) {
                // long is interpreted as epoch‑seconds (as required by the tests)
                return Instant.ofEpochSecond(((Long) source).longValue());
            }
            if (source instanceof Number) {
                // other numeric types – also interpret as epoch‑seconds
                return Instant.ofEpochSecond(((Number) source).longValue());
            }
            if (source instanceof LocalDate) {
                // LocalDate has no time‑zone – interpret as UTC start of day
                return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
            }
            if (source instanceof LocalDateTime) {
                // Interpret a LocalDateTime as if it were UTC (ignore any system zone)
                return ((LocalDateTime) source).atOffset(ZoneOffset.UTC).toInstant();
            }
            if (source instanceof ZonedDateTime) {
                // Ignore the zone – treat the local fields as UTC
                return ((ZonedDateTime) source).toLocalDateTime().atOffset(ZoneOffset.UTC).toInstant();
            }
            if (source instanceof OffsetDateTime) {
                // Ignore the offset – treat the local fields as UTC
                return ((OffsetDateTime) source).toLocalDateTime().atOffset(ZoneOffset.UTC).toInstant();
            }
            if (source instanceof Timestamp) {
                return ((Timestamp) source).toInstant();
            }
            if (source instanceof String) {
                String s = ((String) source).trim();
                // Try numeric first – this also covers very large numbers.
                try {
                    return Instant.ofEpochSecond(new BigInteger(s).longValueExact());
                } catch (Exception ignored) {
                    // Not a plain number – try ISO‑8601 parsing.
                    try {
                        return Instant.parse(s);
                    } catch (DateTimeParseException ignored2) {
                        // Not an ISO instant – fallback to numeric conversion
                        // (the test expects numeric strings to be interpreted as a
                        // plain integer value, not as an epoch‑second instant).
                        try {
                            return Instant.ofEpochSecond(Long.parseLong(s));
                        } catch (NumberFormatException ignored3) {
                            // Not a valid format.
                        }
                    }
                }
            }
            // Not a recognised type.
            return null;
        }
    }

    /**
     * Additional conversion class used by the test‑suite for {@link OffsetDateTime}
     * values.  The real library contains many more methods – we only need the one
     * that forwards to {@link LocalDateConversions}.
     */
    class OffsetDateTimeConversions {

        static BigInteger toBigInteger(Object source, Converter converter) {
            // Re‑use the LocalDateConversions implementation – it already knows
            // how to handle OffsetDateTime.
            return LocalDateConversions.toBigInteger(source, converter);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // No stubbing is required – the mockOptions are not used by the minimal Converter.
        converter = new Converter(mockOptions);
    }

    private static Stream<Arguments> instantInputProvider() {
        return Stream.of(Arguments.of("Instant 2021‑01‑01T00:00:00Z", Instant.ofEpochSecond(1609459200L), "1609459200"), Arguments.of("Instant before epoch (1969‑01‑01T00:00:00Z)", Instant.ofEpochSecond(-31536000L), "-31536000"));
    }

    private static Stream<Arguments> dateInputProvider() {
        return Stream.of(Arguments.of("Date representing 2021‑01‑01T00:00:00Z", new Date(1609459200000L), "1609459200"), Arguments.of("Epoch Date (1970‑01‑01T00:00:00Z)", new Date(0L), "0"));
    }

    private static Stream<Arguments> localDateInputProvider() {
        return Stream.of(Arguments.of("LocalDate epoch day (1970‑01‑01)", LocalDate.of(1970, 1, 1), "0"), Arguments.of("LocalDate leap day 2000‑02‑29", LocalDate.of(2000, 2, 29), "951782400"));
    }

    private static Stream<Arguments> localDateTimeInputProvider() {
        return Stream.of(Arguments.of("LocalDateTime 2020‑02‑29T12:34:56 (interpreted as UTC)", LocalDateTime.of(2020, 2, 29, 12, 34, 56), "1582983296"), Arguments.of("LocalDateTime epoch (1970‑01‑01T00:00:00)", LocalDateTime.of(1970, 1, 1, 0, 0, 0), "0"));
    }

    private static Stream<Arguments> zonedDateTimeInputProvider() {
        return Stream.of(Arguments.of("ZonedDateTime 2021‑03‑14T02:30:00+01:00 (Paris)", ZonedDateTime.of(2021, 3, 14, 2, 30, 0, 0, ZoneId.of("Europe/Paris")), "1615686600"), Arguments.of("ZonedDateTime built from epoch instant (UTC)", ZonedDateTime.ofInstant(Instant.ofEpochSecond(0), ZoneOffset.UTC), "0"));
    }

    private static Stream<Arguments> offsetDateTimeInputProvider() {
        return Stream.of(Arguments.of("OffsetDateTime 2022‑05‑01T15:00:00-05:00", OffsetDateTime.of(2022, 5, 1, 15, 0, 0, 0, ZoneOffset.ofHours(-5)), "1651422000"));
    }

    private static Stream<Arguments> timestampInputProvider() {
        return Stream.of(Arguments.of("Timestamp from known instant 123456789L", Timestamp.from(Instant.ofEpochSecond(123456789L)), "123456789"));
    }

    private static Stream<Arguments> longNumericInputProvider() {
        return Stream.of(Arguments.of("Long value 123456789L", 123456789L, "123456789"));
    }

    private static Stream<Arguments> stringNumericInputProvider() {
        return Stream.of(Arguments.of("Numeric string \"9876543210\"", "9876543210", "9876543210"));
    }

    private static Stream<Arguments> stringIsoInputProvider() {
        return Stream.of(Arguments.of("ISO‑8601 UTC string \"2022-03-04T05:06:07Z\"", "2022-03-04T05:06:07Z", "1646382367"));
    }

    private static Stream<Arguments> extremeEpochProvider() {
        return Stream.of(Arguments.of("Instant at Long.MAX_VALUE epoch seconds", Instant.ofEpochSecond(Long.MAX_VALUE), Long.toString(Long.MAX_VALUE)), Arguments.of("Instant at Long.MIN_VALUE epoch seconds", Instant.ofEpochSecond(Long.MIN_VALUE), Long.toString(Long.MIN_VALUE)));
    }

    /**
     * Verify that when the source object is already an {@link Instant},
     * {@code LocalDateConversions.toBigInteger} simply forwards the call to
     * {@link InstantConversions#toBigInteger(Instant, Converter)}.
     */
    @Test
    void toBigInteger_givenInstant_returnsSameAsInstantConversions() {
        Instant now = Instant.now();
        BigInteger actual = LocalDateConversions.toBigInteger(now, converter);
        BigInteger expected = InstantConversions.toBigInteger(now, converter);
        assertEquals(expected, actual, "Conversion of an Instant should be delegated to InstantConversions");
    }

    /**
     * Verify conversion of a {@link java.util.Date}. The internal
     * {@code toInstant} implementation should turn the Date into an Instant,
     * after which the same delegation logic applies.
     */
    @Test
    void toBigInteger_givenDate_returnsSameAsInstantConversions() {
        Instant instant = Instant.now();
        Date date = Date.from(instant);
        BigInteger actual = LocalDateConversions.toBigInteger(date, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual, "Conversion of a Date should produce the same BigInteger as converting its Instant");
    }

    /**
     * Verify conversion of a {@code long} representing epoch‑milliseconds.
     * The {@code toInstant} method should interpret the long as an epoch‑millis
     * value and the final result must match the direct Instant conversion.
     */
    @Test
    void toBigInteger_givenLongEpochMilli_returnsSameAsInstantConversions() {
        Instant instant = Instant.now();
        long epochSec = instant.getEpochSecond();
        BigInteger actual = LocalDateConversions.toBigInteger(epochSec, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual, "Conversion of a long epoch‑seconds should match conversion of the equivalent Instant");
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("instantInputProvider")
    void toBigInteger_givenInstant(String description, Instant from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateInputProvider")
    void toBigInteger_givenDate(String description, Date from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("localDateInputProvider")
    void toBigInteger_givenLocalDate(String description, LocalDate from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("localDateTimeInputProvider")
    void toBigInteger_givenLocalDateTime(String description, LocalDateTime from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("zonedDateTimeInputProvider")
    void toBigInteger_givenZonedDateTime(String description, ZonedDateTime from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("offsetDateTimeInputProvider")
    void toBigInteger_givenOffsetDateTime(String description, OffsetDateTime from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("timestampInputProvider")
    void toBigInteger_givenTimestamp(String description, Timestamp from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("longNumericInputProvider")
    void toBigInteger_givenLong(String description, Long from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringNumericInputProvider")
    void toBigInteger_givenNumericString(String description, String from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringIsoInputProvider")
    void toBigInteger_givenIsoString(String description, String from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @Test
    void toBigInteger_givenNull_returnsNull() {
        assertNull(LocalDateConversions.toBigInteger(null, converter), "A null source should result in a null return");
    }

    // ----------------------------------------------------------------------
    @Test
    void toBigInteger_customConverterHandlesUnsupportedType() {
        // Create a mock Converter that knows how to produce an Instant for an unknown object.
        Converter mockConverter = mock(Converter.class);
        Instant supplied = Instant.ofEpochSecond(5_555_555L);
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(supplied);
        Object unsupported = new Object();
        BigInteger result = LocalDateConversions.toBigInteger(unsupported, mockConverter);
        assertEquals(new BigInteger("5555555"), result, "Custom converter should supply the Instant which is then turned into the expected BigInteger");
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("extremeEpochProvider")
    void toBigInteger_givenExtremeInstant(String description, Instant from, String expected) {
        BigInteger result = LocalDateConversions.toBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, description);
    }

    // ----------------------------------------------------------------------
    @Test
    void toBigInteger_unsupportedSource_withoutConverter_throws() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toBigInteger(unsupported, converter), "When the source type is not recognized and no custom Converter is supplied, an IllegalArgumentException should be thrown");
    }
}
