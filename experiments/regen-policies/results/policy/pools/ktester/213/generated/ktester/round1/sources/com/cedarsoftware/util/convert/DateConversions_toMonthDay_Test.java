package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.MonthDay;
import java.util.Calendar;
import java.util.Date;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.time.Instant;

@ExtendWith(MockitoExtension.class)
class DateConversions_toMonthDay_Test {

    // shared for each test
    private Converter converter;

    // Mocks used for the edge‑case tests
    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options (including a ZoneId).
        // The concrete constructor signature may vary; the library provides a
        // no‑arg constructor that supplies default options, but the explicit
        // constructor is also safe.
//         converter = new Converter(new ConverterOptions());
    }

    @Test
    void toMonthDay_convertsDateToMonthDay_usingConverterZone() {
        // given: a specific calendar date (2023‑03‑15) in the default time‑zone
        Calendar cal = Calendar.getInstance();
        cal.set(2023, Calendar.MARCH, 15, 10, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        // when
        MonthDay actual = DateConversions.toMonthDay(date, converter);
        // then
        MonthDay expected = MonthDay.from(date.toInstant().atZone(converter.getOptions().getZoneId()).toLocalDate());
        assertEquals(expected, actual, "MonthDay derived from Date should match the expected value");
    }

    @Test
    void toMonthDay_endOfYearDate() {
        // given: 31‑December‑2021
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date date = cal.getTime();
        // when
        MonthDay actual = DateConversions.toMonthDay(date, converter);
        // then
        MonthDay expected = MonthDay.from(date.toInstant().atZone(converter.getOptions().getZoneId()).toLocalDate());
        assertEquals(expected, actual);
    }

    @Test
    void toMonthDay_nullSourceThrowsNPE() {
        // given a non‑null converter
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toMonthDay(null, converter), "Passing a null source should result in NullPointerException");
    }

    /**
     * Normal conversion where the {@link Converter} supplies a UTC {@code ZoneId}.
     * Expected string representation of the resulting {@link MonthDay} is "--03-15".
     */
    @Test
    void testToMonthDay_NormalUtc() {
        // given
        Date date = new Date(Instant.parse("2023-03-15T10:30:00Z").toEpochMilli());
        // mock a converter that returns UTC as its zone
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // when
        MonthDay result = DateConversions.toMonthDay(date, mockConverter);
        // then
        assertEquals("--03-15", result.toString(), "MonthDay string should match the expected '--03-15' for UTC conversion");
    }

    /**
     * Passing {@code null} as the source object must raise {@link NullPointerException}.
     */
    @Test
    void testToMonthDay_NullFrom() {
        // given a non‑null converter (real instance is fine)
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toMonthDay(null, converter), "Null source should trigger NullPointerException");
    }

    /**
     * Providing an object that is not a {@link Date} (e.g., a {@link String})
     * should cause a {@link ClassCastException} because the method casts the
     * argument to {@code Date} without checking.
     */
    @Test
    void testToMonthDay_InvalidFromType() {
        // given a non‑Date source
        String notADate = "2023-03-15";
        // when / then
        assertThrows(ClassCastException.class, () -> DateConversions.toMonthDay(notADate, converter), "Non‑Date source should cause ClassCastException");
    }

    /**
     * If the {@code converter} argument itself is {@code null}, the method will
     * attempt to dereference it and throw {@link NullPointerException}.
     */
    @Test
    void testToMonthDay_NullConverter() {
        Date date = new Date(Instant.parse("2023-03-15T10:30:00Z").toEpochMilli());
        assertThrows(NullPointerException.class, () -> DateConversions.toMonthDay(date, null), "Null converter should result in NullPointerException");
    }

    /**
     * When {@code converter.getOptions()} returns {@code null}, accessing
     * {@code getZoneId()} on the null reference must throw {@link NullPointerException}.
     */
    @Test
    void testToMonthDay_NullConverterOptions() {
        // given
        Date date = new Date(Instant.parse("2023-03-15T10:30:00Z").toEpochMilli());
        // mock a converter whose getOptions() returns null
        Mockito.when(mockConverter.getOptions()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toMonthDay(date, mockConverter), "Null options inside converter should cause NullPointerException");
    }

    /**
     * If the {@code ZoneId} supplied by the converter is {@code null},
     * {@code atZone(null)} will throw a {@link NullPointerException}
     * (or a {@link java.time.DateTimeException}); we assert that a
     * {@link NullPointerException} (or any {@link RuntimeException}) is thrown.
     */
    @Test
    void testToMonthDay_NullZoneId() {
        // given
        Date date = new Date(Instant.parse("2023-03-15T10:30:00Z").toEpochMilli());
        // mock a converter whose options return a null ZoneId
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(null);
        // when / then
        assertThrows(RuntimeException.class, () -> DateConversions.toMonthDay(date, mockConverter), "Null ZoneId should cause a runtime exception (NPE or DateTimeException)");
    }
}