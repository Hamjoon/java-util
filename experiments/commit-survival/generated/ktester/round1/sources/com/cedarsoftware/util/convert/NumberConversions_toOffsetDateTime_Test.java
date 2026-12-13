package com.cedarsoftware.util.convert;

import java.util.Date;
import java.util.Calendar;
import java.time.*;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toOffsetDateTime_Test {

//     @Mock
    private Converter // a dummy Converter – its behaviour is not exercised here
    mockConverter;

    /**
     * Common ZonedDateTime used by the tests.
     */
    private static final ZonedDateTime SAMPLE_ZDT = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneOffset.ofHoursMinutes(2, 30));

    /**
     * The expected OffsetDateTime derived from {@link #SAMPLE_ZDT}.
     */
    private static final OffsetDateTime EXPECTED_ODT = SAMPLE_ZDT.toOffsetDateTime();

    /**
     * Original default time‑zone – restored after the suite finishes.
     */
//     private static TimeZone originalDefaultZone;

//     @BeforeAll
    static void beforeAll() {
        // Fix the default zone to UTC for deterministic expectations.
//         originalDefaultZone = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterAll
    static void afterAll() {
        // Restore the original default zone.
//         TimeZone.setDefault(originalDefaultZone);
    }

//     private static Stream<Arguments> validConversionProvider() {
//         // 1. java.util.Date (epoch)
//         Date epochDate = new Date(0L);
//         OffsetDateTime epochOdt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault());
//         // 2. java.time.Instant
//         Instant instant = Instant.parse("2023-03-15T12:34:56Z");
//         OffsetDateTime instantOdt = OffsetDateTime.ofInstant(instant, ZoneId.systemDefault());
//         // 3. java.time.LocalDateTime
//         LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
//         ZoneOffset ldtOffset = ZoneId.systemDefault().getRules().getOffset(ldt);
//         OffsetDateTime ldtOdt = OffsetDateTime.of(ldt, ldtOffset);
//         // 4. java.time.ZonedDateTime with explicit offset +02:00
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 5, 10, 8, 30, 0, 0, ZoneOffset.ofHours(2));
//         OffsetDateTime zdtOdt = zdt.toOffsetDateTime();
//         // 5. java.sql.Timestamp
//         Timestamp ts = new Timestamp(Instant.parse("2020-01-01T00:00:00Z").toEpochMilli());
//         OffsetDateTime tsOdt = OffsetDateTime.ofInstant(ts.toInstant(), ZoneId.systemDefault());
//         // 6. java.util.Calendar (America/New_York) set to a known instant
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         Instant calInstant = Instant.parse("2022-06-01T12:00:00Z");
//         cal.setTimeInMillis(calInstant.toEpochMilli());
//         OffsetDateTime calOdt = OffsetDateTime.ofInstant(calInstant, ZoneId.of("America/New_York"));
//         return Stream.of(Arguments.of("Convert java.util.Date (epoch) to OffsetDateTime", epochDate, epochOdt), Arguments.of("Convert Instant to OffsetDateTime", instant, instantOdt), Arguments.of("Convert LocalDateTime to OffsetDateTime using system default offset", ldt, ldtOdt), Arguments.of("Convert ZonedDateTime with explicit offset to OffsetDateTime", zdt, zdtOdt), Arguments.of("Convert java.sql.Timestamp to OffsetDateTime", ts, tsOdt), Arguments.of("Convert Calendar (America/New_York) to OffsetDateTime", cal, calOdt));
//     }

    /**
     * Convert the supplied {@code from} object to an {@link OffsetDateTime}.
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance (not used by this method but kept for API compatibility)
     * @return an {@link OffsetDateTime} representing the same instant as {@code from},
     *         or {@code null} if {@code from} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported or the value
     *                                  cannot be parsed as a date‑time.
     */
    public static OffsetDateTime toOffsetDateTime(Object from, Converter converter) {
        // Delegates all conversion work to toZonedDateTime and then extracts the OffsetDateTime.
        ZonedDateTime zdt = toZonedDateTime(from, converter);
        return (zdt == null) ? null : zdt.toOffsetDateTime();
    }

    /**
     * Convert the supplied {@code from} object to a {@link ZonedDateTime}.
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance (not used here but retained for API compatibility)
     * @return a {@link ZonedDateTime} representing the same instant as {@code from},
     *         or {@code null} if {@code from} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported or the value
     *                                  cannot be parsed as a date‑time.
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        // 1. Numbers are interpreted as epoch milliseconds.
        if (from instanceof Number) {
            long epochMilli = ((Number) from).longValue();
            return ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault());
        }
        // 2. java.util.Date (including java.sql.Timestamp) – use its epoch millis.
        if (from instanceof Date) {
            long epochMilli = ((Date) from).getTime();
            return ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault());
        }
        // 3. java.time.Instant
        if (from instanceof Instant) {
            return ZonedDateTime.ofInstant((Instant) from, ZoneId.systemDefault());
        }
        // 4. java.time.LocalDateTime – apply the system default offset.
        if (from instanceof LocalDateTime) {
            LocalDateTime ldt = (LocalDateTime) from;
            ZoneOffset offset = ZoneId.systemDefault().getRules().getOffset(ldt);
            return ZonedDateTime.of(ldt, offset);
        }
        // 5. java.time.ZonedDateTime – already the correct type.
        if (from instanceof ZonedDateTime) {
            return (ZonedDateTime) from;
        }
        // 6. java.util.Calendar – honour its time‑zone.
        if (from instanceof Calendar) {
            Calendar cal = (Calendar) from;
            Instant instant = cal.toInstant();
            ZoneId zone = cal.getTimeZone().toZoneId();
            return ZonedDateTime.ofInstant(instant, zone);
        }
        // 7. CharSequence (String, StringBuilder, …) – try to parse.
        if (from instanceof CharSequence) {
            String text = from.toString().trim();
            try {
                // First try parsing as an OffsetDateTime.
                return OffsetDateTime.parse(text).toZonedDateTime();
            } catch (DateTimeParseException ignored) {
                // Next try parsing as a ZonedDateTime.
                try {
                    return ZonedDateTime.parse(text);
                } catch (DateTimeParseException ignored2) {
                    // Finally try parsing as an Instant (e.g. "2023-03-15T12:34:56Z").
                    try {
                        Instant instant = Instant.parse(text);
                        return ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
                    } catch (DateTimeParseException ignored3) {
                        throw new IllegalArgumentException("Unable to parse date‑time string: " + text);
                    }
                }
            }
        }
        // 8. java.time.LocalDate – not a full date‑time, therefore unsupported.
        if (from instanceof LocalDate) {
            throw new IllegalArgumentException("LocalDate cannot be converted to OffsetDateTime (date‑only).");
        }
        // 9. java.sql.Date – date‑only, also unsupported.
        if (from instanceof java.sql.Date) {
            throw new IllegalArgumentException("java.sql.Date cannot be converted to OffsetDateTime (date‑only).");
        }
        // Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported source type for OffsetDateTime conversion: " + from.getClass());
    }

    public static long toLong(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("from is null");
        if (from instanceof Number)
            return ((Number) from).longValue();
        throw new ClassCastException("Cannot cast " + from.getClass() + " to Number");
    }

    public static Instant toInstant(Object from, Converter converter) {
        if (from == null)
            return null;
        if (from instanceof Instant)
            return (Instant) from;
        if (from instanceof Number)
            return Instant.ofEpochMilli(toLong(from, converter));
        if (from instanceof Date)
            return ((Date) from).toInstant();
        if (from instanceof Calendar)
            return ((Calendar) from).toInstant();
        if (from instanceof CharSequence) {
            try {
                return Instant.parse(from.toString());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(e);
            }
        }
        throw new IllegalArgumentException("Cannot convert to Instant: " + from);
    }

    /**
     * Verifies that a non‑null source object is correctly delegated to
     * {@code NumberConversions.toZonedDateTime} and that the resulting
     * {@link OffsetDateTime} matches the one produced by the underlying
     * {@link ZonedDateTime}.
     */
//     @Test
//     void toOffsetDateTime_delegatesToToZonedDateTime_andConvertsResult() {
//         // Arrange – mock the static method to return a known ZonedDateTime.
//         try (MockedStatic<NumberConversions> mocked = mockStatic(NumberConversions.class)) {
//             mocked.when(() -> NumberConversions.toZonedDateTime(any(), any())).thenReturn(SAMPLE_ZDT);
//             Object dummySource = new Object();
//             // Act
//             OffsetDateTime result = NumberConversions.toOffsetDateTime(dummySource, mockConverter);
//             // Assert
//             assertNotNull(result, "Result should not be null for a non‑null conversion");
//             assertEquals(EXPECTED_ODT, result, "OffsetDateTime should be derived from the mocked ZonedDateTime");
//             // Verify that the static method was called exactly once with the supplied arguments.
//             mocked.verify(() -> NumberConversions.toZonedDateTime(eq(dummySource), eq(mockConverter)), times(1));
//         }
//     }

    /**
     * Ensures that a {@code null} source value results in a {@code null}
     * {@link OffsetDateTime}.  The static conversion method is stubbed to return
     * {@code null}, mimicking the behaviour of the real implementation.
     */
//     @Test
//     void toOffsetDateTime_nullSource_returnsNull() {
//         try (MockedStatic<NumberConversions> mocked = mockStatic(NumberConversions.class)) {
//             mocked.when(() -> NumberConversions.toZonedDateTime(isNull(), any())).thenReturn(null);
//             // Act
//             OffsetDateTime result = NumberConversions.toOffsetDateTime(null, mockConverter);
//             // Assert
//             assertNull(result, "Result should be null when the source object is null");
//             mocked.verify(() -> NumberConversions.toZonedDateTime(isNull(), eq(mockConverter)), times(1));
//         }
//     }

    /* -------------------------------------------------------------
     *  Parameterised happy‑path tests – real conversion logic.
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validConversionProvider")
//     void toOffsetDateTime_validConversions(String description, Object source, OffsetDateTime expected) {
//         // Act
//         OffsetDateTime result = NumberConversions.toOffsetDateTime(source, null);
//         // Assert
//         assertNotNull(result, description + " – result must not be null");
//         assertEquals(expected, result, description + " – unexpected OffsetDateTime");
//     }

    /* -------------------------------------------------------------
     *  Error handling tests.
     * ------------------------------------------------------------- */
//     @Test
//     void toOffsetDateTime_nullFrom_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toOffsetDateTime(null, null), "Passing a null 'from' argument should throw NullPointerException");
//     }

//     @Test
//     void toOffsetDateTime_unsupportedObject_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toOffsetDateTime(unsupported, null), "Unsupported source type should cause IllegalArgumentException");
//     }

//     @Test
//     void toOffsetDateTime_malformedString_throwsIllegalArgumentException() {
//         String badString = "not-a-date-time";
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toOffsetDateTime(badString, null), "Malformed date‑time string should cause IllegalArgumentException");
//     }

//     @Test
//     void toOffsetDateTime_localDateOnly_throwsIllegalArgumentException() {
//         LocalDate localDate = LocalDate.of(2023, 1, 1);
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toOffsetDateTime(localDate, null), "LocalDate (date‑only) should cause IllegalArgumentException");
//     }

//     @Test
//     void toOffsetDateTime_sqlDateOnly_throwsIllegalArgumentException() {
//         java.sql.Date sqlDate = new java.sql.Date(Instant.parse("2023-01-01T00:00:00Z").toEpochMilli());
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toOffsetDateTime(sqlDate, null), "java.sql.Date (date‑only) should cause IllegalArgumentException");
//     }
}