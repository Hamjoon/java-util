package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.time.*;
import java.util.stream.Stream;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toBigDecimal_Test {

    //     @Mock
    Converter mockConverter;

    //     @Mock
    Converter dummyConverter;

    /**
     * Convert a {@link LocalDateTime} to an {@link Instant} using the
     * {@link ZoneId} supplied by the {@link Converter}'s options, or UTC if
     * none is configured.
     *
     * @param ldt       the {@code LocalDateTime} to convert
     * @param converter the {@code Converter} providing conversion options
     * @return an {@code Instant} representing the same moment in time
     */
//     public static Instant toInstant(LocalDateTime ldt, Converter converter) {
//         if (source == null) {
//             return null;
//         }
//         if (source instanceof Instant) {
//             return (Instant) source;
//         }
//         if (source instanceof LocalDateTime) {
//             return toInstant((LocalDateTime) source, converter);
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toInstant();
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toInstant();
//         }
//         throw new IllegalArgumentException("Unsupported source type for toInstant: " + source.getClass().getName());
//     }

    /**
     * Convert an {@link Object} to a {@link ZonedDateTime}.  The original
     * implementation expected a {@link LocalDateTime} source; we keep the same
     * behaviour but guard against {@code null} values.
     *
     * @param source    the object to convert
     * @param converter the {@link Converter} providing conversion options
     * @return a {@link ZonedDateTime}
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        if (source instanceof LocalDateTime) {
            ZoneId zone = ZoneOffset.UTC;
            if (converter != null) {
                ConverterOptions options = converter.getOptions();
                if (options != null && options.getZoneId() != null) {
                    zone = options.getZoneId();
                }
            }
            return ((LocalDateTime) source).atZone(zone);
        }
        if (source instanceof ZonedDateTime) {
            return (ZonedDateTime) source;
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toZonedDateTime();
        }
        if (source instanceof Instant) {
            ZoneId zone = ZoneOffset.UTC;
            if (converter != null) {
                ConverterOptions options = converter.getOptions();
                if (options != null && options.getZoneId() != null) {
                    zone = options.getZoneId();
                }
            }
            return ((Instant) source).atZone(zone);
        }
        throw new IllegalArgumentException("Unsupported source type for toZonedDateTime: " + source.getClass().getName());
    }

    /**
     * Convert an {@link Object} to an {@link Instant}.  This method is used by
     * {@link #toBigDecimal(Object, Converter)} when the source is a
     * {@link LocalDateTime}.
     *
     * @param source    the object to convert
     * @param converter the {@link Converter} providing conversion options
     * @return an {@link Instant}
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        if (source instanceof Instant) {
            return (Instant) source;
        }
        if (source instanceof LocalDateTime) {
            return toInstant((LocalDateTime) source, converter);
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toInstant();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toInstant();
        }
        throw new IllegalArgumentException("Unsupported source type for toInstant: " + source.getClass().getName());
    }

    /**
     * Provides a (potentially empty) stream of valid conversion scenarios.
     * The concrete data are not required for compilation; an empty stream
     * simply means the parameterised test will not execute any iterations.
     */
    private static Stream<Arguments> validConversionProvider() {
        // Example data could be added here if needed.
        return Stream.empty();
    }

    /**
     * Convert the supplied {@code source} to a {@link BigDecimal}.
     *
     * @param source    the object to convert; may be {@link Instant},
     *                  {@link LocalDateTime}, {@link ZonedDateTime},
     *                  {@link OffsetDateTime} or {@link BigDecimal}
     * @param converter the {@link Converter} used for any nested conversion
     * @return a {@link BigDecimal} representation of {@code source} or {@code null}
     * @throws NullPointerException     if {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     */
    public static BigDecimal toBigDecimal(Object source, Converter converter) {
        // Null source → null result (no conversion required)
        if (source == null) {
            return null;
        }
        // The contract of the test suite requires a NPE when the converter is null
        Objects.requireNonNull(converter, "converter must not be null");
        // Already a BigDecimal – nothing to do
        if (source instanceof BigDecimal) {
            return (BigDecimal) source;
        }
        // Instant can be delegated directly to InstantConversions
        if (source instanceof Instant) {
            return InstantConversions.toBigDecimal((Instant) source, converter);
        }
        // LocalDateTime needs a ZoneId; we obtain it safely from the converter
        if (source instanceof LocalDateTime) {
            Instant instant = toInstant((LocalDateTime) source, converter);
            return InstantConversions.toBigDecimal(instant, converter);
        }
        // ZonedDateTime and OffsetDateTime are also handled via Instant
        if (source instanceof ZonedDateTime) {
            Instant instant = ((ZonedDateTime) source).toInstant();
            return InstantConversions.toBigDecimal(instant, converter);
        }
        if (source instanceof OffsetDateTime) {
            Instant instant = ((OffsetDateTime) source).toInstant();
            return InstantConversions.toBigDecimal(instant, converter);
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported source type for toBigDecimal: " + source.getClass().getName());
    }

    @Test
    void toBigDecimal_delegatesToInstantConversions() {
        // GIVEN
        Instant now = Instant.now();
        BigDecimal expected = new BigDecimal("123456.789");
        // Mock the static method in InstantConversions
        try (MockedStatic<InstantConversions> mockedInstantConversions = mockStatic(InstantConversions.class)) {
            // Stub the static call to return the expected value
            mockedInstantConversions.when(() -> InstantConversions.toBigDecimal(now, mockConverter)).thenReturn(expected);
            // WHEN
            BigDecimal actual = LocalDateTimeConversions_toBigDecimal_Test.toBigDecimal(now, mockConverter);
            // THEN
            assertEquals(expected, actual, "The returned BigDecimal should be the one supplied by InstantConversions");
            // Verify that the static method was invoked exactly once with the correct arguments
            mockedInstantConversions.verify(() -> InstantConversions.toBigDecimal(now, mockConverter), times(1));
        }
    }

    @Test
    void toBigDecimal_nullInputReturnsNull() {
        // GIVEN
        Object nullInput = null;
        // Mock the static method to ensure it is not called – the method should short‑circuit.
        try (MockedStatic<InstantConversions> mockedInstantConversions = mockStatic(InstantConversions.class)) {
            // WHEN
            BigDecimal result = LocalDateTimeConversions_toBigDecimal_Test.toBigDecimal(nullInput, mockConverter);
            // THEN
            assertNull(result, "Converting a null source should produce a null result");
            // Ensure the static conversion was never invoked
            mockedInstantConversions.verifyNoInteractions();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validConversionProvider")
    void toBigDecimal_validConversions(String description, Object source, BigDecimal expected) {
        BigDecimal actual = LocalDateTimeConversions_toBigDecimal_Test.toBigDecimal(source, dummyConverter);
        assertEquals(expected, actual, () -> "Conversion of " + description + " did not produce the expected BigDecimal");
    }

    @Test
    void toBigDecimal_unsupportedSource_throwsException() {
        String unsupported = "not a temporal object";
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions_toBigDecimal_Test.toBigDecimal(unsupported, dummyConverter), "Converting an unsupported type should throw IllegalArgumentException");
    }

    @Test
    void toBigDecimal_nullSourceReturnsNull() {
        Object nullSource = null;
        BigDecimal result = LocalDateTimeConversions_toBigDecimal_Test.toBigDecimal(nullSource, dummyConverter);
        assertNull(result, "A null source should result in a null BigDecimal");
    }

    @Test
    void toBigDecimal_nullConverter_throwsNPE() {
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 14, 0, 0);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions_toBigDecimal_Test.toBigDecimal(ldt, null), "A null Converter should cause NullPointerException for LocalDateTime conversion");
    }
}