package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toCalendar_Test {

    /**
     * Converter used for all tests – created once because its construction is relatively expensive.
     */
    private static Converter CONVERTER;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now has a no‑arg constructor that uses default options.
//         CONVERTER = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        CONVERTER = null;
    }

    /**
     * Supplies the positive conversion scenarios.
     */
    private static List<Arguments> positiveCases() {
        ZoneId defaultZone = ZoneId.systemDefault();
        return List.of(// ---- primitive / wrapper numbers -------------------------------------------------
        Arguments.of("Long primitive", 123456789L, 123456789L), Arguments.of("Integer wrapper", Integer.valueOf(42), 42L), Arguments.of("String numeric", "987654321", 987654321L), // ---- java.util types ------------------------------------------------------------
        Arguments.of("java.util.Date", new Date(1609459200000L), 1609459200000L), Arguments.of("java.util.Calendar", calendarWithMillis(1640995200000L), 1640995200000L), // ---- java.time types ------------------------------------------------------------
        Arguments.of("Instant", Instant.ofEpochMilli(1234567890L), 1234567890L), Arguments.of("LocalDateTime (system default zone)", LocalDateTime.ofInstant(Instant.ofEpochMilli(1632000000000L), defaultZone), 1632000000000L), Arguments.of("ZonedDateTime (UTC)", ZonedDateTime.ofInstant(Instant.ofEpochMilli(1632000000000L), ZoneId.of("UTC")), 1632000000000L), Arguments.of("OffsetDateTime (UTC)", OffsetDateTime.ofInstant(Instant.ofEpochMilli(1632000000000L), ZoneOffset.UTC), 1632000000000L), Arguments.of("Year (system default zone)", Year.of(2021), Year.of(2021).atDay(1).atStartOfDay(defaultZone).toInstant().toEpochMilli()), // ---- additional types -----------------------------------------------------------
        Arguments.of("LocalDate (system default zone)", LocalDate.of(2023, 5, 20), LocalDate.of(2023, 5, 20).atStartOfDay(defaultZone).toInstant().toEpochMilli()), Arguments.of("ZonedDateTime (America/New_York)", ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneId.of("America/New_York")), ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneId.of("America/New_York")).toInstant().toEpochMilli()), Arguments.of("OffsetDateTime (UTC‑5)", OffsetDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneOffset.ofHours(-5)), OffsetDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli()), Arguments.of("Year 2022 (system default zone)", Year.of(2022), Year.of(2022).atDay(1).atStartOfDay(defaultZone).toInstant().toEpochMilli()), Arguments.of("Timestamp", Timestamp.valueOf("2023-03-15 12:30:45.123"), Timestamp.valueOf("2023-03-15 12:30:45.123").getTime()), Arguments.of("BigInteger within long range", new BigInteger("1234567890123"), 1234567890123L), Arguments.of("BigDecimal with fraction (truncated)", new BigDecimal("9876543210.99"), 9876543210L), Arguments.of("AtomicLong", new AtomicLong(555L), 555L), Arguments.of("AtomicInteger", new AtomicInteger(777), 777L), Arguments.of("StringBuilder", new StringBuilder("44444444"), 44444444L), Arguments.of("Double (fraction truncated)", Double.valueOf(1234.56), 1234L), Arguments.of("Float (fraction truncated)", Float.valueOf(78.9f), 78L), Arguments.of("Byte wrapper", Byte.valueOf((byte) -12), -12L), Arguments.of("Short wrapper", Short.valueOf((short) 32000), 32000L), // ---- custom object with custom converter ----------------------------------------
        Arguments.of("Custom object with custom converter", new Object() {

            @Override
            public String toString() {
                return "custom";
            }
        }, 999L));
    }

    private static List<Arguments> exceptionCases() {
        return List.of(Arguments.of("BigInteger overflow", new BigInteger("9223372036854775808"), NumberFormatException.class), Arguments.of("BigDecimal overflow", new BigDecimal("9223372036854775808"), NumberFormatException.class), Arguments.of("Double.NaN", Double.NaN, IllegalArgumentException.class), Arguments.of("Double.POSITIVE_INFINITY", Double.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of("AtomicBoolean (unsupported)", new AtomicBoolean(true), IllegalArgumentException.class), Arguments.of("String with non‑numeric characters", "123abc", NumberFormatException.class), Arguments.of("Hexadecimal string", "0x10", NumberFormatException.class), Arguments.of("Object with toString() returning null", new Object() {

            @Override
            public String toString() {
                return null;
            }
        }, NullPointerException.class), Arguments.of("Converter returns null for long conversion", 123L, NullPointerException.class));
    }

    /**
     * Creates a {@link Calendar} set to the supplied epoch millis (UTC).
     */
    private static Calendar calendarWithMillis(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Supplies a custom {@link Converter} that returns {@code null} for the long
     * conversion – used to verify that a {@link NullPointerException} is thrown
     * before the {@link Calendar} is created.
     */
//     private static Converter nullReturningConverter() {
//         // Use the no‑arg constructor for the real converter.
//         Converter real = new Converter();
//         Converter spy = Mockito.spy(real);
//         Mockito.doReturn(null).when(spy).convert(Mockito.any(), Mockito.eq(Long.class));
//         return spy;
//     }

    private static List<Arguments> nullReturningExceptionCase() {
        return List.of(Arguments.of("Converter returns null for long conversion", 123L));
    }

    @Test
    void toCalendar_fromLong_returnsMatchingCalendar() {
        long epochMillis = 1_632_000_000_000L;
        Calendar result = NumberConversions.toCalendar(epochMillis, CONVERTER);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTimeInMillis());
    }

    @Test
    void toCalendar_fromStringNumber_returnsMatchingCalendar() {
        String epochString = "1632000000000";
        Calendar result = NumberConversions.toCalendar(epochString, CONVERTER);
        assertNotNull(result);
        assertEquals(Long.parseLong(epochString), result.getTimeInMillis());
    }

    @Test
    void toCalendar_fromDate_returnsMatchingCalendar() {
        Date date = new Date(1_632_000_000_000L);
        Calendar result = NumberConversions.toCalendar(date, CONVERTER);
        assertNotNull(result);
        assertEquals(date.getTime(), result.getTimeInMillis());
    }

    @Test
    void toCalendar_fromInstant_returnsMatchingCalendar() {
        Instant instant = Instant.ofEpochMilli(1_632_000_000_000L);
        Calendar result = NumberConversions.toCalendar(instant, CONVERTER);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTimeInMillis());
    }

    @Test
    void toCalendar_fromLocalDateTime_returnsMatchingCalendar() {
        LocalDateTime ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(1_632_000_000_000L), ZoneId.systemDefault());
        Calendar result = NumberConversions.toCalendar(ldt, CONVERTER);
        assertNotNull(result);
        assertEquals(ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), result.getTimeInMillis());
    }

    @Test
    void toCalendar_fromCalendar_returnsMatchingCalendar() {
        Calendar source = Calendar.getInstance();
        source.setTimeInMillis(1_632_000_000_000L);
        Calendar result = NumberConversions.toCalendar(source, CONVERTER);
        assertNotNull(result);
        assertEquals(source.getTimeInMillis(), result.getTimeInMillis());
        assertEquals(source.getClass(), result.getClass());
    }

    @Test
    void toCalendar_fromZonedDateTime_returnsMatchingCalendar() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_632_000_000_000L), ZoneId.of("UTC"));
        Calendar result = NumberConversions.toCalendar(zdt, CONVERTER);
        assertNotNull(result);
        assertEquals(zdt.toInstant().toEpochMilli(), result.getTimeInMillis());
    }

    @Test
    void toCalendar_fromOffsetDateTime_returnsMatchingCalendar() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(1_632_000_000_000L), ZoneOffset.UTC);
        Calendar result = NumberConversions.toCalendar(odt, CONVERTER);
        assertNotNull(result);
        assertEquals(odt.toInstant().toEpochMilli(), result.getTimeInMillis());
    }

    @Test
    void toCalendar_fromYear_returnsMatchingCalendar() {
        Year year = Year.of(2021);
        Calendar result = NumberConversions.toCalendar(year, CONVERTER);
        assertNotNull(result);
        ZonedDateTime expected = year.atDay(1).atStartOfDay(ZoneId.systemDefault());
        assertEquals(expected.toInstant().toEpochMilli(), result.getTimeInMillis());
    }

    /* --------------------------------------------------------------
     *  Negative / edge test – verify behaviour when the source value is null.
     *  According to Converter's contract, null is converted to 0 for numeric
     *  primitives, so the resulting Calendar should represent the epoch.
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_fromNull_returnsEpochCalendar() {
        Calendar result = NumberConversions.toCalendar(null, CONVERTER);
        assertNotNull(result);
        assertEquals(0L, result.getTimeInMillis(), "A null source should be treated as 0 and therefore map to the epoch (1970‑01‑01T00:00:00Z).");
    }

    /**
     * Test a wide range of source objects that should be converted successfully
     * into a {@link Calendar} whose epoch‑millis match the expected value.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("positiveCases")
    void toCalendar_positive(String description, Object from, long expectedMillis) {
        Calendar cal = NumberConversions.toCalendar(from, CONVERTER);
        assertNotNull(cal, "Resulting Calendar must not be null");
        assertEquals(expectedMillis, cal.getTimeInMillis(), () -> "Unexpected epoch millis for source: " + description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionCases")
    void toCalendar_exceptions(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.toCalendar(from, CONVERTER), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    @Test
    void toCalendar_customConverterHandlesUnsupportedObject() {
        Object source = new Object() {

            @Override
            public String toString() {
                return "custom";
            }
        };
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(source, Long.class)).thenReturn(999L);
        Calendar cal = NumberConversions.toCalendar(source, mock);
        assertNotNull(cal);
        assertEquals(999L, cal.getTimeInMillis(), "Custom converter should supply the epoch millis for the unsupported object.");
    }

    @Test
    void toCalendar_converterThrowsRuntimeException_isPropagated() {
        Converter exploding = Mockito.mock(Converter.class);
        Mockito.doThrow(new RuntimeException("Conversion failed intentionally")).when(exploding).convert(Mockito.any(), Mockito.any());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> NumberConversions.toCalendar(123L, exploding));
        assertEquals("Conversion failed intentionally", ex.getMessage());
    }

    /**
     * Overrides the default {@link #exceptionCases()} entry that expects a
     * {@code NullPointerException} when the converter returns {@code null}.
     * The test method uses this helper to inject the special converter.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullReturningExceptionCase")
    void toCalendar_nullReturningConverter(String description, Object from) {
        Converter nullConv = nullReturningConverter();
        assertThrows(NullPointerException.class, () -> NumberConversions.toCalendar(from, nullConv), () -> "Expected NullPointerException when converter returns null for: " + description);
    }
}