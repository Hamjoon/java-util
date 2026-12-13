package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.function.Consumer;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toMap_Test {

    private Converter converter;

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1/+2
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5/‑4
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    @BeforeEach
    void setupBeforeEach() {
        // By default we use a real Converter – individual tests replace it with a mock
        converter = new Converter(new DefaultConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent
        converter = null;
    }

    /**
     * Helper that creates a {@link Calendar} with the supplied fields.
     * The {@code month} argument is 1‑based (January == 1) to make the test data more readable.
     */
    private Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // month is 0‑based in Calendar, so we subtract 1
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Utility assertion that the map returned by {@code CalendarConversions.toMap}
     * contains the expected string representation for the supplied calendar.
     */
    private void assertMapContainsCalendarString(Calendar cal) {
        Map<String, Object> map = CalendarConversions.toMap(cal, converter);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.CALENDAR));
        String expected = converter.convert(cal, String.class);
        assertEquals(expected, map.get(MapConversions.CALENDAR));
    }

    private static Stream<Arguments> successfulCases() {
        return Stream.of(// ---------- basic scenarios ----------
        Arguments.of("null source with IdentityConverter → null value", null, (Consumer<Converter>) conv -> when(conv.convert(eq(null), eq(String.class))).thenReturn(null), null), Arguments.of("GregorianCalendar → ISO‑8601 string", new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(2023, Calendar.APRIL, 15, 12, 30, 0);
                set(Calendar.MILLISECOND, 0);
            }
        }, (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenAnswer(inv -> "2023-04-15T12:30:00.000Z"), "2023-04-15T12:30:00.000Z"), Arguments.of("java.util.Date → ISO‑8601 string", Date.from(Instant.parse("2023-04-15T12:30:00Z")), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("2023-04-15T12:30:00.000Z"), "2023-04-15T12:30:00.000Z"), Arguments.of("well‑formed date‑time string passes through unchanged", "2023-04-15T12:30:00Z", (Consumer<Converter>) conv -> when(conv.convert(eq("2023-04-15T12:30:00Z"), eq(String.class))).thenReturn("2023-04-15T12:30:00Z"), "2023-04-15T12:30:00Z"), Arguments.of("numeric object converted via toString", 12345, (Consumer<Converter>) conv -> when(conv.convert(eq(12345), eq(String.class))).thenReturn("12345"), "12345"), // ---------- additional date/time types ----------
        Arguments.of("Instant → ISO‑8601 UTC string", Instant.parse("2023-04-15T12:30:00Z"), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("2023-04-15T12:30:00Z"), "2023-04-15T12:30:00Z"), Arguments.of("LocalDate → ISO date string", LocalDate.of(2023, 4, 15), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("2023-04-15"), "2023-04-15"), Arguments.of("LocalTime → ISO time string", LocalTime.of(12, 30, 45), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("12:30:45"), "12:30:45"), Arguments.of("ZonedDateTime retains offset", ZonedDateTime.of(LocalDateTime.of(2023, 4, 15, 12, 30, 0), ZoneId.of("America/New_York")), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("2023-04-15T12:30:00-04:00"), "2023-04-15T12:30:00-04:00"), Arguments.of("OffsetDateTime preserves explicit offset", OffsetDateTime.of(LocalDateTime.of(2023, 4, 15, 12, 30, 0), ZoneOffset.ofHours(-5)), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("2023-04-15T12:30:00-05:00"), "2023-04-15T12:30:00-05:00"), Arguments.of("YearMonth → year‑month ISO string", YearMonth.of(2023, 4), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("2023-04"), "2023-04"), Arguments.of("Year → four‑digit year string", Year.of(2023), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("2023"), "2023"), Arguments.of("MonthDay → ISO month‑day pattern", MonthDay.of(4, 15), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("--04-15"), "--04-15"), Arguments.of("Timestamp → ISO‑8601 UTC string (fractional seconds dropped)", Timestamp.from(Instant.parse("2023-04-15T12:30:00Z")), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn("2023-04-15T12:30:00Z"), "2023-04-15T12:30:00Z"), // ---------- converter edge cases ----------
        Arguments.of("NullReturningConverter → null map value", LocalDate.of(2023, 4, 15), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenReturn(null), null), Arguments.of("HexConverter transforms integer to lowercase hex", 255, (Consumer<Converter>) conv -> when(conv.convert(eq(255), eq(String.class))).thenReturn("ff"), "ff"));
    }

//     private static Stream<Arguments> exceptionCases() {
//         return Stream.of(// ---------- converter throws ConversionException ----------
//         Arguments.of("ThrowingConverter propagates ConversionException", new Object(), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenThrow(new ConversionException("forced")), ConversionException.class), // ---------- null converter ----------
//         Arguments.of("null converter → NullPointerException", Date.from(Instant.parse("2023-04-15T12:30:00Z")), (Consumer<Converter>) conv -> {
//         }, // No stubbing – we will pass a null reference later
//         NullPointerException.class), // ---------- malformed string input (parsing failure) ----------
//         Arguments.of("malformed ISO string → ConversionException", "2023-02-30T25:61:00Z", (Consumer<Converter>) conv -> when(conv.convert(eq("2023-02-30T25:61:00Z"), eq(String.class))).thenThrow(new ConversionException("invalid date")), ConversionException.class), // ---------- ClassCastConverter returns non‑String ----------
//         Arguments.of("ClassCastConverter returns non‑String → ConversionException", "some text", (Consumer<Converter>) conv -> when(conv.convert(eq("some text"), eq(String.class))).thenAnswer(inv -> (String) (Object) 12345), ConversionException.class), // ---------- RuntimeException thrown by converter ----------
//         Arguments.of("RuntimeExceptionThrowingConverter → RuntimeException", LocalDate.of(2023, 4, 15), (Consumer<Converter>) conv -> when(conv.convert(any(), eq(String.class))).thenThrow(new RuntimeException("unexpected")), RuntimeException.class));
//     }

    @Test
    void testToMapReturnsMapWithCalendarString() {
        Calendar cal = createCalendar(2023, 6, 15, 15, 30, 0, 500, TOKYO);
        // Act
        Map<String, Object> result = CalendarConversions.toMap(cal, converter);
        // Assert – the map must contain exactly one entry with the proper key
        assertEquals(1, result.size(), "Map should contain a single entry");
        assertTrue(result.containsKey(MapConversions.CALENDAR), "Map should contain the key defined by MapConversions.CALENDAR");
        // The value must be the string representation produced by the Converter
        String expected = converter.convert(cal, String.class);
        assertEquals(expected, result.get(MapConversions.CALENDAR), "The map value must be the string representation of the calendar");
    }

    @Test
    void testToMapHandlesDifferentTimeZones() {
        Calendar tokyoCal = createCalendar(1888, 1, 2, 12, 30, 45, 123, TOKYO);
        Calendar parisCal = createCalendar(1969, 12, 31, 23, 59, 59, 999, PARIS);
        Calendar nyCal = createCalendar(1970, 1, 1, 0, 0, 1, 1, NEW_YORK);
        // Verify each calendar independently
        assertMapContainsCalendarString(tokyoCal);
        assertMapContainsCalendarString(parisCal);
        assertMapContainsCalendarString(nyCal);
    }

    @Test
    void testToMapWithNullSource() {
        // When the source object is null the conversion should still produce a map
        // with a null value (the Converter returns null for object‑to‑String conversion).
        Map<String, Object> result = CalendarConversions.toMap(null, converter);
        assertEquals(1, result.size(), "Map should contain a single entry even for null source");
        assertTrue(result.containsKey(MapConversions.CALENDAR), "Key must be present");
        assertNull(result.get(MapConversions.CALENDAR), "Value should be null when source is null");
    }

    /**
     * Successful conversion cases – the map should contain the expected string
     * (or {@code null}) under the {@code MapConversions.CALENDAR} key.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulCases")
    void testToMapSuccessful(String description, Object from, Consumer<Converter> mockSetup, Object expectedValue) {
        // Replace the real converter with a mock and configure it
        converter = mock(Converter.class);
        mockSetup.accept(converter);
        // Act
        Map<String, Object> result = CalendarConversions.toMap(from, converter);
        // Assert
        assertEquals(1, result.size(), "Map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.CALENDAR), "Map must contain the CALENDAR key");
        assertEquals(expectedValue, result.get(MapConversions.CALENDAR), description);
    }

    /**
     * Exception‑propagation cases – {@code toMap} must let the exception bubble up.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionCases")
//     void testToMapException(String description, Object from, Consumer<Converter> mockSetup, Class<? extends Throwable> expectedException) {
//         // Replace the real converter with a mock and configure it
//         converter = mock(Converter.class);
//         mockSetup.accept(converter);
//         // Act & Assert
//         Throwable thrown = assertThrows(expectedException, () -> CalendarConversions.toMap(from, converter), description);
//         // For ConversionException we also verify that the cause is preserved (optional)
//         if (expectedException == ConversionException.class && thrown.getCause() != null) {
//             assertNotNull(thrown.getCause(), "ConversionException should have a cause");
//         }
//     }

    @Test
    void testToMapWithNullConverter() {
        // The JSON expects a NullPointerException when the converter argument itself is null.
        assertThrows(NullPointerException.class, () -> CalendarConversions.toMap(Date.from(Instant.parse("2023-04-15T12:30:00Z")), null));
    }
}