package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.function.Supplier;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLongZero_Test {

    /**
     * A mock {@link Converter} – the implementation is irrelevant for this method.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Provides a stream of arguments representing every scenario described in the
     * supplied JSON test cases.  Each {@link Arguments} tuple contains:
     * <ul>
     *   <li>the {@code from} object (may be {@code null})</li>
     *   <li>a {@link Converter} instance (may be {@code null}, a regular mock, or a throwing mock)</li>
     *   <li>a human‑readable description for the assertion message</li>
     * </ul>
     */
    private static Stream<Arguments> provideToLongZeroCases() {
        // Regular mock – already defined in the test class (will be injected by JUnit)
        // For the static method source we cannot reference the instance field, so we will
        // create a fresh mock inside the test method when needed.
        // Throwing converter – any interaction should result in an exception.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        return Stream.of(// group: toLongZero behavior
        Arguments.of(null, null, "Both parameters null – should return LONG_ZERO"), Arguments.of(123, null, "Non‑null Integer with null converter – should return LONG_ZERO"), Arguments.of("some string", Mockito.mock(Converter.class), "String with mock converter – should return LONG_ZERO"), Arguments.of(new Date(), Mockito.mock(Converter.class), "Date with mock converter – should return LONG_ZERO"), // group: toLongZero additional scenarios
        Arguments.of(9876543210L, null, "Primitive long value with null converter – should return LONG_ZERO"), Arguments.of(true, Mockito.mock(Converter.class), "Boolean true with mock converter – should return LONG_ZERO"), Arguments.of(new BigDecimal("12345.6789"), Mockito.mock(Converter.class), "BigDecimal with mock converter – should return LONG_ZERO"), Arguments.of(new BigInteger("999999999999999999"), null, "BigInteger with null converter – should return LONG_ZERO"), Arguments.of(new AtomicLong(42L), Mockito.mock(Converter.class), "AtomicLong with mock converter – should return LONG_ZERO"), Arguments.of(new Object[] { 1, 2, 3 }, null, "Object array with null converter – should return LONG_ZERO"), Arguments.of(new Object(), null, "Generic Object with null converter – should return LONG_ZERO"), Arguments.of(DayOfWeek.MONDAY, Mockito.mock(Converter.class), "Enum constant with mock converter – should return LONG_ZERO"), Arguments.of(null, throwingConverter, "Null from with throwing converter – should return LONG_ZERO without invoking converter"), Arguments.of((Supplier<Integer>) () -> 5, null, "Supplier functional interface with null converter – should return LONG_ZERO"));
    }

    @Test
    void toLongZero_returnsZero_whenFromIsNull() {
        // GIVEN
        Object from = null;
        // WHEN
        Long result = NumberConversions.toLongZero(from, mockConverter);
        // THEN
        assertEquals(Long.valueOf(0L), result, "toLongZero should return 0L for null input");
    }

    @Test
    void toLongZero_returnsZero_forVariousInputTypes() {
        // GIVEN
        Object[] diverseInputs = { // Integer
        123, // Double
        45.67, // String
        "987", new java.math.BigInteger("12345678901234567890"), new java.math.BigDecimal("12345.6789"), java.time.LocalDate.now(), java.time.LocalDateTime.now(), java.time.ZonedDateTime.now(), java.util.Date.from(java.time.Instant.now()), java.sql.Timestamp.from(java.time.Instant.now()), java.util.Calendar.getInstance(), true, 'c', new AtomicInteger(5), new AtomicLong(10L), new AtomicBoolean(true) };
        for (Object from : diverseInputs) {
            // WHEN
            Long result = NumberConversions.toLongZero(from, mockConverter);
            // THEN
            assertEquals(Long.valueOf(0L), result, () -> "toLongZero should return 0L for input of type " + (from == null ? "null" : from.getClass()));
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToLongZeroCases")
    void toLongZero_returnsZero_forAllScenarios(Object from, Converter converter, String description) {
        // WHEN
        Long result = NumberConversions.toLongZero(from, converter);
        // THEN
        assertEquals(Long.valueOf(0L), result, description);
    }
}
