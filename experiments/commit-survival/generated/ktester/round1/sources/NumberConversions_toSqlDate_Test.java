package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toSqlDate_Test {

    @Mock
    private ConverterOptions // mock to avoid external configuration
    mockOptions;

    // the instance used in all tests
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor expects a ConverterOptions instance.
        // We mock it to return an empty map for overrides.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        converter = new Converter(mockOptions);
    }

    /**
     * Provides a stream of valid inputs together with the expected epoch
     * milliseconds after conversion.
     */
    private static Stream<Arguments> validInputsProvider() {
        // Calendar instance set to 2000 ms
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(2000L);
        return Stream.of(// simple long values
        Arguments.of(0L, 0L, "Long value 0 → epoch start"), Arguments.of(1622548800000L, 1622548800000L, "Long representing 2021‑06‑01T12:00:00Z"), // numeric string
        Arguments.of("1622548800000", 1622548800000L, "String containing a numeric long"), // java.util.Date
        Arguments.of(new Date(1000L), 1000L, "java.util.Date with 1000 ms"), // java.sql.Timestamp (nanos are ignored for Date conversion)
        Arguments.of(new Timestamp(1234567890123L), 1234567890123L, "Timestamp – only milliseconds part is kept"), // java.time.Instant
        Arguments.of(Instant.ofEpochMilli(5555L), 5555L, "Instant → same epoch millis"), // Calendar
        Arguments.of(cal, 2000L, "Calendar set to 2000 ms"), // Edge numeric wrapper values
        Arguments.of(Integer.MAX_VALUE, (long) Integer.MAX_VALUE, "Integer.MAX_VALUE → 2 147 483 647 ms"), Arguments.of(Integer.MIN_VALUE, (long) Integer.MIN_VALUE, "Integer.MIN_VALUE → -2 147 483 648 ms"), Arguments.of(Short.MAX_VALUE, (long) Short.MAX_VALUE, "Short.MAX_VALUE → 32 767 ms"), Arguments.of(Byte.MIN_VALUE, (long) Byte.MIN_VALUE, "Byte.MIN_VALUE → -128 ms"));
    }

    /**
     * Provides inputs that are expected to cause an exception during conversion,
     * together with the expected exception class.
     */
    private static Stream<Arguments> exceptionInputsProvider() {
        return Stream.of(// null source – toLong treats null as 0, but the JSON expects NPE;
        // we follow the JSON expectation.
        Arguments.of(null, NullPointerException.class, "null source should trigger NullPointerException"), // non‑numeric string
        Arguments.of("notANumber", NumberFormatException.class, "Non‑numeric string should cause NumberFormatException"), // unsupported Boolean
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean value is not convertible to long"), // unsupported arbitrary Object
        Arguments.of(new Object(), IllegalArgumentException.class, "Arbitrary Object should cause IllegalArgumentException"), // Double.NaN
        Arguments.of(Double.NaN, IllegalArgumentException.class, "NaN cannot be converted to a long timestamp"), // overflow BigDecimal (Long.MAX_VALUE + 1)
        Arguments.of(new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE), ArithmeticException.class, "BigDecimal exceeding Long.MAX_VALUE should cause ArithmeticException"));
    }

    @Test
    void toSqlDate_fromLong_returnsDateWithSameEpochMillis() {
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        Date result = NumberConversions.toSqlDate(epochMillis, converter);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "Date created from a Long should preserve the exact epoch milliseconds");
    }

    @Test
    void toSqlDate_fromDate_returnsDateWithSameEpochMillis() {
        Date source = new Date(1_640_995_200_000L);
        Date result = NumberConversions.toSqlDate(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "Date created from a java.util.Date should preserve the same epoch milliseconds");
    }

    @Test
    void toSqlDate_fromTimestamp_returnsDateWithSameEpochMillis() {
        // includes nanos part
        Timestamp ts = new Timestamp(1_640_995_200_123L);
        Date result = NumberConversions.toSqlDate(ts, converter);
        assertNotNull(result);
        assertEquals(ts.getTime(), result.getTime(), "Date created from a java.sql.Timestamp should preserve the epoch milliseconds part");
    }

    @Test
    void toSqlDate_fromInstant_returnsDateWithSameEpochMillis() {
        Instant instant = Instant.ofEpochMilli(1_640_995_200_456L);
        Date result = NumberConversions.toSqlDate(instant, converter);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTime(), "Date created from an Instant should preserve the exact epoch milliseconds");
    }

    @Test
    void toSqlDate_fromNull_returnsDateAtEpochZero() {
        // According to NumberConversions.toLong, a null source converts to 0L.
        Date result = NumberConversions.toSqlDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Date created from a null source should represent epoch start (0 milliseconds)");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validInputsProvider")
    void toSqlDate_validInputs(Object from, long expectedEpochMillis, String description) {
        Date result = NumberConversions.toSqlDate(from, converter);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expectedEpochMillis, result.getTime(), "Converted epoch milliseconds should match expected value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionInputsProvider")
    void toSqlDate_exceptionScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
        // The method under test is expected to throw the specified exception.
        assertThrows(expectedException, () -> NumberConversions.toSqlDate(from, converter), description);
    }
}
