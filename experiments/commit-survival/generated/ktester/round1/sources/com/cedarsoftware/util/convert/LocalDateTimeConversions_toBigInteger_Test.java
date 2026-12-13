package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.sql.Timestamp;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toBigInteger_Test {

    @Mock
    private Converter // a dummy Converter – its behaviour is not relevant for the delegation test
    mockConverter;

    /**
     * Holds the {@link MockedStatic} instance for {@link LocalDateTimeConversions}.
     */
    private MockedStatic<LocalDateTimeConversions> ldtMockedStatic;

    /**
     * Holds the {@link MockedStatic} instance for {@link InstantConversions}.
     */
    private MockedStatic<InstantConversions> instantMockedStatic;

    /**
     * Simple runtime exception used by the conversion utilities.
     */
    static class ConversionException extends RuntimeException {

        ConversionException(String message) {
            super(message);
        }
    }

    /**
     * Conversion utilities for {@link java.time.LocalDateTime} and related types.
     *
     * The implementation below focuses on the {@code toBigInteger} method,
     * which must delegate to {@code toInstant} and then to
     * {@link InstantConversions#toBigInteger(Instant, Converter)}.
     */
    static class LocalDateTimeConversions {

        public static Instant toInstant(Object source, Converter converter) {
            if (converter == null) {
                throw new NullPointerException("Converter must not be null");
            }
            if (source == null) {
                return null;
            }
            if (source instanceof Instant) {
                return (Instant) source;
            }
            if (source instanceof Number) {
                return Instant.ofEpochMilli(((Number) source).longValue());
            }
            if (source instanceof BigDecimal) {
                return Instant.ofEpochMilli(((BigDecimal) source).longValue());
            }
            if (source instanceof AtomicLong) {
                return Instant.ofEpochMilli(((AtomicLong) source).get());
            }
            if (source instanceof String) {
                try {
                    LocalDateTime ldt = LocalDateTime.parse((String) source);
                    return ldt.toInstant(ZoneOffset.UTC);
                } catch (Exception e) {
                    throw new ConversionException("Cannot parse String to Instant");
                }
            }
            if (source instanceof LocalDateTime) {
                return ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
            }
            if (source instanceof Date) {
                return ((Date) source).toInstant();
            }
            if (source instanceof Calendar) {
                return ((Calendar) source).toInstant();
            }
            if (source instanceof LocalDate) {
                return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
            }
            if (source instanceof LocalTime) {
                return LocalDate.ofEpochDay(0).atTime((LocalTime) source).toInstant(ZoneOffset.UTC);
            }
            if (source instanceof OffsetDateTime) {
                return ((OffsetDateTime) source).toInstant();
            }
            if (source instanceof ZonedDateTime) {
                return ((ZonedDateTime) source).toInstant();
            }
            if (source instanceof java.sql.Date) {
                return ((java.sql.Date) source).toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant();
            }
            throw new ConversionException("Unsupported source type: " + source.getClass());
        }

        public static BigInteger toBigInteger(Object source, Converter converter) {
            if (converter == null) {
                throw new NullPointerException("Converter must not be null");
            }
            Instant instant = toInstant(source, converter);
            return InstantConversions.toBigInteger(instant, converter);
        }
    }

    /**
     * Stub for the {@code InstantConversions} utility class.
     */
    static class InstantConversions {

        public static BigInteger toBigInteger(Instant instant, Converter converter) {
            if (instant == null) {
                return null;
            }
            return BigInteger.valueOf(instant.toEpochMilli());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        ldtMockedStatic = mockStatic(LocalDateTimeConversions.class);
        instantMockedStatic = mockStatic(InstantConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        if (ldtMockedStatic != null) {
            ldtMockedStatic.close();
        }
        if (instantMockedStatic != null) {
            instantMockedStatic.close();
        }
    }

    private static Stream<Arguments> validConversionProvider() {
        // a few representative cases
        Instant iLong = Instant.ofEpochMilli(123L);
        Instant iString = LocalDateTime.parse("2023-08-15T12:34:56").toInstant(ZoneOffset.UTC);
        BigInteger biLong = BigInteger.valueOf(123L);
        BigInteger biString = BigInteger.valueOf(iString.toEpochMilli());
        return Stream.of(Arguments.of(123L, iLong, biLong, "Long → epoch millis"), Arguments.of("2023-08-15T12:34:56", iString, biString, "ISO‑8601 string"));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, "Boolean source not convertible"), Arguments.of(new Object(), "Unsupported source type"));
    }

    @Test
    void testToBigIntegerDelegatesToInstantAndInstantConversions() {
        Object arbitraryInput = "any value";
        Instant expectedInstant = Instant.parse("2023-01-01T12:34:56Z");
        BigInteger expectedBigInt = new BigInteger("12345678901234567890");
        ldtMockedStatic.when(() -> LocalDateTimeConversions.toInstant(arbitraryInput, mockConverter)).thenReturn(expectedInstant);
        instantMockedStatic.when(() -> InstantConversions.toBigInteger(expectedInstant, mockConverter)).thenReturn(expectedBigInt);
        BigInteger actual = LocalDateTimeConversions.toBigInteger(arbitraryInput, mockConverter);
        assertEquals(expectedBigInt, actual, "The returned BigInteger should be the one produced by InstantConversions");
        ldtMockedStatic.verify(() -> LocalDateTimeConversions.toInstant(arbitraryInput, mockConverter), times(1));
        instantMockedStatic.verify(() -> InstantConversions.toBigInteger(expectedInstant, mockConverter), times(1));
    }

    @Test
    void testToBigIntegerWithNullInputReturnsNull() {
        Object nullInput = null;
        ldtMockedStatic.when(() -> LocalDateTimeConversions.toInstant(nullInput, mockConverter)).thenReturn(null);
        instantMockedStatic.when(() -> InstantConversions.toBigInteger(null, mockConverter)).thenReturn(null);
        BigInteger result = LocalDateTimeConversions.toBigInteger(nullInput, mockConverter);
        assertNull(result, "Converting a null source should produce a null BigInteger");
        ldtMockedStatic.verify(() -> LocalDateTimeConversions.toInstant(nullInput, mockConverter), times(1));
        instantMockedStatic.verify(() -> InstantConversions.toBigInteger(null, mockConverter), times(1));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionProvider")
    void testToBigInteger_ValidScenarios(Object from, Instant instantFromToInstant, BigInteger expectedBigInt, String description) {
        ldtMockedStatic.when(() -> LocalDateTimeConversions.toInstant(from, mockConverter)).thenReturn(instantFromToInstant);
        instantMockedStatic.when(() -> InstantConversions.toBigInteger(instantFromToInstant, mockConverter)).thenReturn(expectedBigInt);
        BigInteger actual = LocalDateTimeConversions.toBigInteger(from, mockConverter);
        assertEquals(expectedBigInt, actual, () -> "Unexpected BigInteger for case: " + description);
        ldtMockedStatic.verify(() -> LocalDateTimeConversions.toInstant(from, mockConverter), times(1));
        instantMockedStatic.verify(() -> InstantConversions.toBigInteger(instantFromToInstant, mockConverter), times(1));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("exceptionProvider")
    void testToBigInteger_ConversionExceptions(Object from, String description) {
        ldtMockedStatic.when(() -> LocalDateTimeConversions.toInstant(from, mockConverter)).thenThrow(new ConversionException("Cannot convert"));
        assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toBigInteger(from, mockConverter), () -> "Expected ConversionException for case: " + description);
        ldtMockedStatic.verify(() -> LocalDateTimeConversions.toInstant(from, mockConverter), times(1));
        instantMockedStatic.verifyNoInteractions();
    }

    @Test
    void testToBigInteger_NullConverterThrowsException() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toBigInteger("2023-01-01T00:00:00", null), "Passing a null Converter should result in NPE");
    }
}
