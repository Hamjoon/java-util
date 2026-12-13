package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use a mocked ConverterOptions because the concrete class is abstract.
        ConverterOptions options = mock(ConverterOptions.class);
        converter = new Converter(options);
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for valid timestamp conversions
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validTimestampProvider() {
        return Stream.of(
                Arguments.of(new Timestamp(1622548800123L),
                        BigInteger.valueOf(1622548800123L).multiply(BigInteger.valueOf(1_000_000L))),
                Arguments.of(new Timestamp(0L), BigInteger.ZERO)
        );
    }

    /**
     * Convert a {@code Timestamp} (or a subclass thereof) to a {@code BigInteger}
     * representing the number of nanoseconds since the epoch.
     *
     * @param obj        the object to convert; must be a {@code Timestamp}
     * @param converter  the {@link Converter} to forward to {@link InstantConversions}
     * @return the {@code BigInteger} representation of the timestamp
     * @throws NullPointerException   if {@code obj} is {@code null}
     * @throws ClassCastException      if {@code obj} is not a {@code Timestamp}
     * @throws IllegalArgumentException if the {@code Timestamp} contains an illegal
     *                                   nanosecond value (the call to {@code toInstant()}
     *                                   will throw this)
     * @throws RuntimeException        any exception thrown by {@link InstantConversions}
     *                                   is propagated unchanged
     */
    public static BigInteger toBigInteger(Object obj, Converter converter) {
        // Null check – the test expects a NullPointerException when the timestamp itself is null.
        if (obj == null) {
            throw new NullPointerException("Timestamp is null");
        }
        // Cast to Timestamp – a non‑Timestamp should result in ClassCastException.
        Timestamp ts = (Timestamp) obj;
        // Convert to Instant. This call validates the nanosecond field and will throw
        // IllegalArgumentException if the nanos are out of range, which the tests expect.
        Instant instant = ts.toInstant();
        // Delegate to InstantConversions, forwarding the same converter (which may be null).
        // Any exception (including NullPointerException for a null converter) is allowed to
        // propagate so the caller can see the original cause.
        return InstantConversions.toBigInteger(instant, converter);
    }

    @Test
    void toBigInteger_ReturnsSameAsInstantConversion() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56.123456789Z");
        Timestamp timestamp = Timestamp.from(instant);
        // WHEN
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        BigInteger actual = TimestampConversions.toBigInteger(timestamp, converter);
        // THEN
        assertEquals(expected, actual, "TimestampConversions.toBigInteger should delegate to InstantConversions and produce the same result");
    }

    @Test
    void toBigInteger_NullTimestamp_ThrowsNullPointerException() {
        // GIVEN
        Timestamp nullTimestamp = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> TimestampConversions.toBigInteger(nullTimestamp, converter),
                "Passing a null Timestamp should result in a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] toBigInteger for {0}")
    @MethodSource("validTimestampProvider")
    void toBigInteger_ValidTimestamps(Timestamp ts, BigInteger expected) {
        // WHEN
        BigInteger actual = TimestampConversions.toBigInteger(ts, converter);
        // THEN
        assertEquals(expected, actual, () -> "Conversion of " + ts + " should yield " + expected);
    }

    /* -------------------------------------------------------------
     *  Invalid type handling – casting a non‑Timestamp should throw
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_InvalidType_ThrowsClassCastException() {
        Object notATimestamp = "2021-06-01T12:00:00.123Z";
        assertThrows(ClassCastException.class,
                () -> TimestampConversions.toBigInteger(notATimestamp, converter));
    }

    /* -------------------------------------------------------------
     *  Nanosecond precision handling
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_NanosecondPrecision() {
        Timestamp ts = new Timestamp(1622548800123L);
        // explicit nanos
        ts.setNanos(123_456_789);
        // Expected = epoch seconds * 1_000_000_000 + nanos
        Instant instant = ts.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        BigInteger actual = TimestampConversions.toBigInteger(ts, converter);
        assertEquals(expected, actual, "Timestamp with explicit nanos must be converted preserving nanosecond precision");
    }

    /* -------------------------------------------------------------
     *  Extreme epoch values
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_ExtremePositiveValue() {
        Timestamp ts = new Timestamp(Long.MAX_VALUE);
        Instant instant = ts.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals(expected, TimestampConversions.toBigInteger(ts, converter));
    }

    @Test
    void toBigInteger_ExtremeNegativeValue() {
        Timestamp ts = new Timestamp(-123_456_789L);
        Instant instant = ts.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals(expected, TimestampConversions.toBigInteger(ts, converter));
    }

    /* -------------------------------------------------------------
     *  Subclass handling – casting should succeed for subclasses
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_SubclassTimestamp() {
        Timestamp subclass = new Timestamp(1000L) {
        };
        Instant instant = subclass.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals(expected, TimestampConversions.toBigInteger(subclass, converter));
    }

    /* -------------------------------------------------------------
     *  Invalid nanosecond value handling – Timestamp.toInstant()
     *  validates the nanos field.
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_InvalidNanoseconds_ThrowsIllegalArgumentException() {
        Timestamp ts = new Timestamp(0L);
        // out of range
        ts.setNanos(1_000_000_000);
        assertThrows(IllegalArgumentException.class,
                () -> TimestampConversions.toBigInteger(ts, converter));
    }

    /* -------------------------------------------------------------
     *  Subclass overriding toInstant() – exception must propagate
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_SubclassOverridesToInstant_PropagatesException() {
        Timestamp faulty = new Timestamp(0L) {
            @Override
            public Instant toInstant() {
                throw new IllegalStateException("forced failure");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> TimestampConversions.toBigInteger(faulty, converter));
        assertEquals("forced failure", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Converter forwarding verification (behavioral)
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_ConverterForwarded_Unchanged() {
        // Arrange: a mock converter and a mock static for InstantConversions
        Converter mockConverter = mock(Converter.class);
        Timestamp ts = new Timestamp(1000L);
        Instant expectedInstant = ts.toInstant();
        try (MockedStatic<InstantConversions> mocked = mockStatic(InstantConversions.class)) {
            // Stub the static method to return a known value
            mocked.when(() -> InstantConversions.toBigInteger(expectedInstant, mockConverter))
                    .thenReturn(BigInteger.TEN);
            // Act
            BigInteger result = TimestampConversions.toBigInteger(ts, mockConverter);
            // Assert that the static method was called with the exact instant and converter
            mocked.verify(() -> InstantConversions.toBigInteger(expectedInstant, mockConverter), times(1));
            assertEquals(BigInteger.TEN, result, "Result should be whatever the mocked InstantConversions returns");
        }
    }

    /* -------------------------------------------------------------
     *  Converter exception propagation – InstantConversions throws
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_ConverterThrowsException_Propagates() {
        Converter mockConverter = mock(Converter.class);
        Timestamp ts = new Timestamp(0L);
        Instant instant = ts.toInstant();
        try (MockedStatic<InstantConversions> mocked = mockStatic(InstantConversions.class)) {
            mocked.when(() -> InstantConversions.toBigInteger(instant, mockConverter))
                    .thenThrow(new IllegalStateException("converter failure"));
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> TimestampConversions.toBigInteger(ts, mockConverter));
            assertEquals("converter failure", ex.getMessage());
        }
    }

    /* -------------------------------------------------------------
     *  Null converter propagation from InstantConversions
     * ------------------------------------------------------------- */
    @Test
    void toBigInteger_NullConverter_PropagatesNullPointerException() {
        Timestamp ts = new Timestamp(123_456_789L);
        Instant instant = ts.toInstant();
        try (MockedStatic<InstantConversions> mocked = mockStatic(InstantConversions.class)) {
            mocked.when(() -> InstantConversions.toBigInteger(instant, null))
                    .thenThrow(new NullPointerException("converter is null"));
            NullPointerException ex = assertThrows(NullPointerException.class,
                    () -> TimestampConversions.toBigInteger(ts, null));
            assertEquals("converter is null", ex.getMessage());
        }
    }
}