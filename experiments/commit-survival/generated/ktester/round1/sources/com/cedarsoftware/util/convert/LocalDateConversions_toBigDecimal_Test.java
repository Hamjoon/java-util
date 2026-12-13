package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toBigDecimal_Test {

    /**
     * Mocked Converter – its behaviour is not relevant for this test.
     */
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        mockConverter = mock(Converter.class);
        mockConverter = mock(Converter.class);
    }

    /**
     * Supplies all *valid* conversion scenarios from the JSON spec.
     */
    private static List<Arguments> validConversionProvider() {
        List<Arguments> list = new ArrayList<>();
        // 1. Instant input
        Instant instant1 = Instant.parse("2021-10-01T00:00:00Z");
        list.add(Arguments.of("Convert a plain Instant to BigDecimal (epoch‑second 1633046400)", instant1, instant1, "1633046400"));
        // 2. java.util.Date input
        Date date = new Date(1633046400000L);
        Instant instantFromDate = Instant.ofEpochMilli(1633046400000L);
        list.add(Arguments.of("Convert java.util.Date (epoch‑millis) to BigDecimal", date, instantFromDate, "1633046400"));
        // 3. java.sql.Timestamp input (nanosecond precision)
        Timestamp ts = Timestamp.from(Instant.parse("2021-10-01T12:34:56.789Z"));
        // retains nanos
        Instant instantFromTs = ts.toInstant();
        list.add(Arguments.of("Convert Timestamp with nanos – expected 1633083296.789", ts, instantFromTs, "1633083296.789"));
        // 4. LocalDateTime input (UTC assumed)
        LocalDateTime ldt = LocalDateTime.of(2021, 10, 1, 12, 34, 56);
        Instant instantFromLdt = ldt.toInstant(ZoneOffset.UTC);
        list.add(Arguments.of("Convert LocalDateTime (UTC) to epoch‑second 1633083296", ldt, instantFromLdt, "1633083296"));
        // 5. Long (epoch‑millis) input
        Long epochMillis = 1633046400000L;
        Instant instantFromLong = Instant.ofEpochMilli(epochMillis);
        list.add(Arguments.of("Convert Long epoch‑millis to epoch‑second 1633046400", epochMillis, instantFromLong, "1633046400"));
        // 6. ISO‑8601 String input
        String isoString = "2021-10-01T12:34:56Z";
        Instant instantFromString = Instant.parse(isoString);
        list.add(Arguments.of("Convert ISO‑8601 UTC string to epoch‑second 1633083296", isoString, instantFromString, "1633083296"));
        // 7. Calendar input (UTC)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1633046400000L);
        Instant instantFromCal = Instant.ofEpochMilli(cal.getTimeInMillis());
        list.add(Arguments.of("Convert Calendar (UTC) to epoch‑second 1633046400", cal, instantFromCal, "1633046400"));
        // 8. ZonedDateTime input (+02:00 offset)
        ZonedDateTime zdt = ZonedDateTime.of(2021, 10, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        // 2021‑10‑01T10:34:56Z
        Instant instantFromZdt = zdt.toInstant();
        list.add(Arguments.of("Convert ZonedDateTime +02:00 to epoch‑second 1633084496", zdt, instantFromZdt, "1633084496"));
        // 9. OffsetDateTime input (-05:00 offset)
        OffsetDateTime odt = OffsetDateTime.of(2021, 10, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5));
        // 2021‑10‑01T17:34:56Z
        Instant instantFromOdt = odt.toInstant();
        list.add(Arguments.of("Convert OffsetDateTime -05:00 to epoch‑second 1633105896", odt, instantFromOdt, "1633105896"));
        // 10. AtomicLong input (epoch‑millis)
        AtomicLong atomic = new AtomicLong(1633046400000L);
        Instant instantFromAtomic = Instant.ofEpochMilli(atomic.get());
        list.add(Arguments.of("Convert AtomicLong (epoch‑millis) to epoch‑second 1633046400", atomic, instantFromAtomic, "1633046400"));
        // 11. BigInteger input (epoch‑millis)
        BigInteger bigInt = new BigInteger("1633046400000");
        Instant instantFromBigInt = Instant.ofEpochMilli(bigInt.longValueExact());
        list.add(Arguments.of("Convert BigInteger (epoch‑millis) to epoch‑second 1633046400", bigInt, instantFromBigInt, "1633046400"));
        // 12. LocalDate input (start‑of‑day UTC)
        LocalDate ld = LocalDate.of(2021, 10, 1);
        Instant instantFromLd = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
        list.add(Arguments.of("Convert LocalDate (start‑of‑day UTC) to epoch‑second 1633046400", ld, instantFromLd, "1633046400"));
        return list;
    }

    /**
     * Supplies all *error* conversion scenarios from the JSON spec.
     */
    private static List<Arguments> errorConversionProvider() {
        List<Arguments> list = new ArrayList<>();
        // Null input → NullPointerException
        list.add(Arguments.of("Null source object should cause NullPointerException", null, NullPointerException.class));
        // Unsupported type (Boolean)
        list.add(Arguments.of("Boolean source should cause IllegalArgumentException", Boolean.TRUE, IllegalArgumentException.class));
        // LocalTime input – not supported
        list.add(Arguments.of("LocalTime input should cause IllegalArgumentException", LocalTime.of(12, 34, 56), IllegalArgumentException.class));
        // BigDecimal input – not supported
        list.add(Arguments.of("BigDecimal source should cause IllegalArgumentException", new BigDecimal("1633046400.123"), IllegalArgumentException.class));
        // Malformed ISO‑8601 strings – DateTimeParseException
        list.add(Arguments.of("Invalid month in ISO‑8601 string should cause DateTimeParseException", "2021-13-01T00:00:00Z", DateTimeParseException.class));
        list.add(Arguments.of("Invalid hour in ISO‑8601 string should cause DateTimeParseException", "2021-10-01T25:00:00Z", DateTimeParseException.class));
        // Empty string – DateTimeParseException
        list.add(Arguments.of("Empty ISO‑8601 string should cause DateTimeParseException", "", DateTimeParseException.class));
        // Unsupported numeric type (Integer)
        list.add(Arguments.of("Integer source should cause IllegalArgumentException", 123456789, IllegalArgumentException.class));
        // ISO‑8601 string without zone offset – DateTimeParseException
        list.add(Arguments.of("String without zone offset should cause DateTimeParseException", "2021-10-01T12:34:56", DateTimeParseException.class));
        return list;
    }

    @Test
    void toBigDecimal_delegatesToInstantAndInstantConversions() {
        // GIVEN
        Object source = "any source value";
        Instant instant = Instant.ofEpochSecond(1_234_567L);
        BigDecimal expected = new BigDecimal("12345.6789");
        // Mock static methods of LocalDateConversions (only toInstant) and InstantConversions.
        try (MockedStatic<LocalDateConversions> mockedLocal = Mockito.mockStatic(LocalDateConversions.class);
            MockedStatic<InstantConversions> mockedInstant = Mockito.mockStatic(InstantConversions.class)) {
            // Let the real toBigDecimal method execute, but stub the dependent static calls.
            mockedLocal.when(() -> LocalDateConversions.toInstant(source, mockConverter)).thenReturn(instant);
            // Ensure other static calls on LocalDateConversions fall back to the real implementation.
            mockedLocal.when(() -> LocalDateConversions.toBigDecimal(source, mockConverter)).thenCallRealMethod();
            mockedInstant.when(() -> InstantConversions.toBigDecimal(instant, mockConverter)).thenReturn(expected);
            // WHEN
            BigDecimal actual = LocalDateConversions.toBigDecimal(source, mockConverter);
            // THEN
            assertEquals(expected, actual, "The returned BigDecimal must match the stubbed value.");
            // Verify the delegation chain.
            mockedLocal.verify(() -> LocalDateConversions.toInstant(source, mockConverter), times(1));
            mockedInstant.verify(() -> InstantConversions.toBigDecimal(instant, mockConverter), times(1));
        }
    }

    /* --------------------------------------------------------------
     *  2️⃣  Parameterised tests – valid conversions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toBigDecimal_validInputs(String description, Object source, Instant instantFromSource, String expectedBigDecimal) {
        // Arrange – mock the static collaborators.
        try (MockedStatic<LocalDateConversions> mockedLocal = Mockito.mockStatic(LocalDateConversions.class);
            MockedStatic<InstantConversions> mockedInstant = Mockito.mockStatic(InstantConversions.class)) {
            // toInstant should return the pre‑computed Instant that corresponds to the source.
            mockedLocal.when(() -> LocalDateConversions.toInstant(source, mockConverter)).thenReturn(instantFromSource);
            // The focal method must call the real implementation.
            mockedLocal.when(() -> LocalDateConversions.toBigDecimal(source, mockConverter)).thenCallRealMethod();
            // InstantConversions.toBigDecimal returns the expected BigDecimal.
            BigDecimal expected = new BigDecimal(expectedBigDecimal);
            mockedInstant.when(() -> InstantConversions.toBigDecimal(instantFromSource, mockConverter)).thenReturn(expected);
            // Act
            BigDecimal actual = LocalDateConversions.toBigDecimal(source, mockConverter);
            // Assert
            assertEquals(expected, actual, description);
        }
    }

    /* --------------------------------------------------------------
     *  3️⃣  Parameterised tests – error handling
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorConversionProvider")
    void toBigDecimal_errorScenarios(String description, Object source, Class<? extends Throwable> expectedException) {
        try (MockedStatic<LocalDateConversions> mockedLocal = Mockito.mockStatic(LocalDateConversions.class)) {
            // toInstant is expected to throw the supplied exception.
            mockedLocal.when(() -> LocalDateConversions.toInstant(source, mockConverter)).thenThrow(expectedException);
            // The method under test must be called as‑is.
            mockedLocal.when(() -> LocalDateConversions.toBigDecimal(source, mockConverter)).thenCallRealMethod();
            // Act & Assert
            assertThrows(expectedException, () -> LocalDateConversions.toBigDecimal(source, mockConverter), description);
        }
    }
}