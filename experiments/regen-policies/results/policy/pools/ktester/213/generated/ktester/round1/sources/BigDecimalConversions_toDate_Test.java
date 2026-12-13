package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toDate_Test {

    private Converter converter;

    @Mock
    private Converter // used for custom‑converter test cases
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> toDateConversionProvider() {
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2023‑01‑01T00:00:00Z
        utcCal.setTimeInMillis(1672502400000L);
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        // 2022‑12‑31T23:59:59‑05:00
        nyCal.setTimeInMillis(1672531199000L);
        // Custom converter that parses a String to Instant
        Converter stringToInstant = mock(Converter.class);
        when(stringToInstant.convert(any(), eq(Instant.class))).thenAnswer(invocation -> Instant.parse((String) invocation.getArgument(0)));
        // Custom converter that returns null (to provoke NPE)
        Converter nullReturning = mock(Converter.class);
        when(nullReturning.convert(any(), eq(Instant.class))).thenReturn(null);
        return Stream.of(// java.util.Date
        arguments(new Date(1622548800000L), null, "2021-06-01T12:00:00Z", null, "Date instance should be unchanged"), // java.time.Instant
        arguments(Instant.parse("2022-01-15T08:30:45Z"), null, "2022-01-15T08:30:45Z", null, "Instant should be wrapped directly"), // java.sql.Timestamp
        arguments(Timestamp.valueOf("2023-03-10 14:20:00"), null, "2023-03-10T14:20:00Z", null, "Timestamp (sub‑class of Date) should preserve its instant"), // Calendar (UTC)
        arguments(utcCal, null, "2023-01-01T00:00:00Z", null, "Calendar in UTC should yield its internal instant"), // LocalDateTime (system default zone)
        arguments(LocalDateTime.of(2024, 5, 20, 9, 15, 30), null, ZonedDateTime.of(LocalDateTime.of(2024, 5, 20, 9, 15, 30), ZoneId.systemDefault()).toInstant().toString(), null, "LocalDateTime interpreted in system default zone"), // ZonedDateTime (America/New_York)
        arguments(ZonedDateTime.of(2025, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York")), null, "2026-01-01T04:59:59Z", null, "ZonedDateTime converted respecting its offset"), // OffsetDateTime
        arguments(OffsetDateTime.parse("2022-07-04T12:00:00+02:00"), null, "2022-07-04T10:00:00Z", null, "OffsetDateTime normalised to UTC"), // null source
        arguments(null, null, null, NullPointerException.class, "Null source should raise NPE"), // String with custom converter that parses it
        arguments("2023-08-15T13:45:00Z", stringToInstant, "2023-08-15T13:45:00Z", null, "Custom converter parses ISO‑8601 string to Instant"), // String with custom converter returning null
        arguments("not-a-date", nullReturning, null, NullPointerException.class, "Converter returns null ⇒ NPE"));
    }

    private static Stream<Arguments> toDateAdditionalProvider() {
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        // 2022‑12‑31T23:59:59‑05:00
        nyCal.setTimeInMillis(1672531199000L);
        // Converter that throws IllegalArgumentException
        Converter throwingConverter = mock(Converter.class);
        when(throwingConverter.convert(any(), eq(Instant.class))).thenThrow(new IllegalArgumentException("cannot convert"));
        return Stream.of(// LocalDate → midnight of that day in system default zone
        arguments(LocalDate.of(2022, 12, 31), null, ZonedDateTime.of(LocalDate.of(2022, 12, 31), LocalTime.MIDNIGHT, ZoneId.systemDefault()).toInstant().toString(), null, "LocalDate should become start‑of‑day instant"), // java.sql.Date
        arguments(java.sql.Date.valueOf("2021-07-04"), null, "2021-07-04T00:00:00Z", null, "java.sql.Date should map to midnight UTC"), // Long epoch milliseconds
        arguments(1672531199000L, null, "2022-12-31T23:59:59Z", null, "Long epoch‑ms should be wrapped directly"), // BigInteger epoch seconds
        arguments(new BigInteger("1672531199"), null, "2022-12-31T23:59:59Z", null, "BigInteger seconds → instant"), // BigDecimal with fractional seconds (millis precision)
        arguments(new BigDecimal("1672531199.123456789"), null, "2022-12-31T23:59:59.123Z", null, "BigDecimal fractional seconds → millis (truncated)"), // Calendar with non‑UTC zone (internal millis are UTC)
        arguments(nyCal, null, "2022-12-31T23:59:59Z", null, "Calendar in NY zone should still yield correct instant"), // LocalTime – no date component → NPE
        arguments(LocalTime.of(15, 30, 45), null, null, NullPointerException.class, "LocalTime lacks date → NPE"), // OffsetTime – no date component → NPE
        arguments(OffsetTime.parse("12:34:56+02:00"), null, null, NullPointerException.class, "OffsetTime lacks date → NPE"), // Object with converter that throws IllegalArgumentException
        arguments(new Object(), throwingConverter, null, IllegalArgumentException.class, "Custom converter throws → propagate IllegalArgumentException"));
    }

    private static Stream<Arguments> toDateExceptionProvider() {
        // Converter that returns a non‑Instant object
        Converter badReturn = mock(Converter.class);
        when(badReturn.convert(any(), eq(Instant.class))).thenAnswer(invocation -> (Instant) (Object) "not-an-instant");
        // Converter that throws NullPointerException
        Converter npeConverter = mock(Converter.class);
        when(npeConverter.convert(any(), eq(Instant.class))).thenThrow(new NullPointerException("converter NPE"));
        return Stream.of(// Unsupported Boolean without custom converter
        arguments(Boolean.TRUE, null, IllegalArgumentException.class, "Unsupported Boolean should raise IllegalArgumentException"), // Long.MAX_VALUE – exceeds Instant range
        arguments(Long.MAX_VALUE, null, DateTimeException.class, "Overflow epoch‑ms should raise DateTimeException"), // Huge BigDecimal – far beyond Instant range
        arguments(new BigDecimal("1E30"), null, DateTimeException.class, "Huge BigDecimal epoch seconds should raise DateTimeException"), // Converter returns wrong type → ClassCastException
        arguments("2023-01-01T00:00:00Z", badReturn, ClassCastException.class, "Converter returns non‑Instant → ClassCastException"), // Converter throws NPE → propagate unchanged
        arguments("any", npeConverter, NullPointerException.class, "Converter throws NPE → propagate"));
    }

    @Test
    @DisplayName("toDate converts an Instant to a matching java.util.Date")
    void testToDateFromInstant() {
        Instant now = Instant.now();
        Date result = BigDecimalConversions.toDate(now, converter);
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(Date.from(now), result, "Date should represent the same instant as the source");
    }

    @Test
    @DisplayName("toDate converts a java.util.Date to an equivalent Date instance")
    void testToDateFromDate() {
        Date source = new Date();
        Date result = BigDecimalConversions.toDate(source, converter);
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(source, result, "Result should be equal to the original Date");
    }

    @Test
    @DisplayName("toDate throws NullPointerException when source is null")
    void testToDateFromNull() {
        Object source = null;
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toDate(source, converter), "Converting a null source should result in NPE because Date.from(null) is illegal");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("toDateConversionProvider")
    void testToDateConversion(Object source, Converter conv, String expectedIso, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            Throwable thrown = assertThrows(expectedException, () -> BigDecimalConversions.toDate(source, conv), description);
            if (expectedException == NullPointerException.class) {
                assertNotNull(thrown.getMessage());
            }
        } else {
            Date result = BigDecimalConversions.toDate(source, conv);
            assertNotNull(result, description);
            Instant expectedInstant = Instant.parse(expectedIso);
            assertEquals(Date.from(expectedInstant), result, description + " – resulting Date does not match expected instant");
        }
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("toDateAdditionalProvider")
    void testToDateAdditional(Object source, Converter conv, String expectedIso, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> BigDecimalConversions.toDate(source, conv), description);
        } else {
            Date result = BigDecimalConversions.toDate(source, conv);
            assertNotNull(result, description);
            Instant expectedInstant = Instant.parse(expectedIso);
            assertEquals(Date.from(expectedInstant), result, description);
        }
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("toDateExceptionProvider")
    void testToDateExceptions(Object source, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BigDecimalConversions.toDate(source, conv), description);
    }
}