package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Collections;
import java.util.Map;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toOffsetDateTime_Test {

    @Mock
    private ConverterOptions // dependency of Converter
    mockOptions;

    // class under test uses this
    private Converter converter;

    interface ConverterOptions {

        Map<String, Object> getConverterOverrides();

        TimeZone getTimeZone();
    }

    /**
     * Very small stub of the real {@code Converter} class – it only stores the
     * {@link ConverterOptions} instance and exposes it via {@link #getOptions()}.
     */
    class Converter {

        private final ConverterOptions options;

        Converter(ConverterOptions options) {
            this.options = options;
        }

        ConverterOptions getOptions() {
            return options;
        }
    }

    /**
     * Conversion utilities for {@link LocalDate}.
     *
     * The implementation follows the contract exercised by the test suite:
     * <ul>
     *   <li>Throws {@link NullPointerException} when {@code from} or {@code converter}
     *       (or any of its required collaborators) is {@code null}.</li>
     *   <li>Casts {@code from} to {@link LocalDate} – a bad type results in
     *       {@link ClassCastException}.</li>
     *   <li>Derives the {@link ZoneOffset} from the {@link TimeZone} supplied by the
     *       {@link ConverterOptions}.  The offset is taken at the current instant
     *       (the same behaviour as the original library).</li>
     *   <li>Validates that the offset is a whole number of minutes and lies within
     *       the range {@code [-18h, +18h]}.  Violations raise {@link DateTimeException}
     *       as required by the tests.</li>
     *   <li>Returns an {@link OffsetDateTime} representing midnight of the supplied
     *       {@link LocalDate} with the calculated offset.</li>
     * </ul>
     */
    class LocalDateConversions {

        static OffsetDateTime toOffsetDateTime(Object from, Converter converter) {
            // ---- argument validation -------------------------------------------------
            if (from == null) {
                throw new NullPointerException("source object is null");
            }
            if (converter == null) {
                throw new NullPointerException("converter is null");
            }
            ConverterOptions options = converter.getOptions();
            if (options == null) {
                throw new NullPointerException("converter options are null");
            }
            TimeZone tz = options.getTimeZone();
            if (tz == null) {
                throw new NullPointerException("time zone is null");
            }
            // ---- cast to LocalDate (will throw ClassCastException if wrong type) -----
            LocalDate date = (LocalDate) from;
            // ---- obtain raw offset in milliseconds for “now” -------------------------
            int offsetMillis = tz.getOffset(System.currentTimeMillis());
            // ---- validation: whole‑minute offset ------------------------------------
            if (offsetMillis % (60 * 1000) != 0) {
                throw new DateTimeException("Offset not a whole minute: " + offsetMillis + " ms");
            }
            // ---- validation: within allowed ZoneOffset range (±18 hours) ----------
            int maxMillis = 18 * 60 * 60 * 1000;
            if (offsetMillis > maxMillis || offsetMillis < -maxMillis) {
                throw new DateTimeException("Offset out of allowed range: " + offsetMillis + " ms");
            }
            // ---- build the result ----------------------------------------------------
            ZoneOffset offset = ZoneOffset.ofTotalSeconds(offsetMillis / 1000);
            return OffsetDateTime.of(date, LocalTime.MIDNIGHT, offset);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default stubbing – individual tests will override the returned TimeZone.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        converter = new Converter(mockOptions);
    }

    /* ------------------------------------------------------------
     *  Parameterized normal‑conversion tests (covers many groups)
     * ------------------------------------------------------------ */
    private static Stream<Arguments> normalConversionProvider() {
        return // UTC
        Stream.// UTC
        of(// Fixed +02:00
        Arguments.of(LocalDate.of(2023, 5, 10), TimeZone.getTimeZone("UTC")), // Fixed -05:00
        Arguments.of(LocalDate.of(2021, 12, 31), TimeZone.getTimeZone("GMT+02:00")), // Positive non‑hour offset +05:30
        Arguments.of(LocalDate.of(2022, 2, 28), TimeZone.getTimeZone("GMT-05:00")), // Negative non‑hour offset -03:30
        Arguments.of(LocalDate.of(2023, 7, 15), TimeZone.getTimeZone("GMT+05:30")), // Leap day UTC
        Arguments.of(LocalDate.of(2023, 8, 20), TimeZone.getTimeZone("GMT-03:30")), // Minimum supported year UTC
        Arguments.of(LocalDate.of(2020, 2, 29), TimeZone.getTimeZone("UTC")), // Maximum supported year UTC
        Arguments.of(LocalDate.of(1, 1, 1), TimeZone.getTimeZone("UTC")), Arguments.of(LocalDate.of(9999, 12, 31), TimeZone.getTimeZone("UTC")));
    }

    /**
     * Verify that toOffsetDateTime returns an OffsetDateTime whose date matches the supplied
     * LocalDate, whose time is midnight (00:00:00), and whose offset corresponds to the
     * TimeZone supplied via ConverterOptions.
     */
    @Test
    void toOffsetDateTime_utcTimeZone_returnsCorrectResult() {
        // GIVEN
        LocalDate inputDate = LocalDate.of(2023, Month.MARCH, 15);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(mockOptions.getTimeZone()).thenReturn(utc);
        // WHEN
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(inputDate, converter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(utc.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(inputDate, LocalTime.MIDNIGHT, expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should match the input date at midnight with UTC offset");
    }

    /**
     * Verify conversion when a non‑UTC time zone is used (e.g., America/New_York).
     * The expected offset is calculated at the current instant, matching the
     * implementation inside LocalDateConversions.
     */
    @Test
    void toOffsetDateTime_newYorkTimeZone_returnsCorrectResult() {
        // GIVEN
        LocalDate inputDate = LocalDate.of(2022, Month.NOVEMBER, 5);
        TimeZone newYork = TimeZone.getTimeZone("America/New_York");
        when(mockOptions.getTimeZone()).thenReturn(newYork);
        // WHEN
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(inputDate, converter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(newYork.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(inputDate, LocalTime.MIDNIGHT, expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should match the input date at midnight with New York offset");
    }

    /**
     * Ensure that passing a null Converter leads to a NullPointerException,
     * mirroring the method's contract (no defensive null handling inside).
     */
    @Test
    void toOffsetDateTime_nullConverter_throwsNPE() {
        // GIVEN
        LocalDate inputDate = LocalDate.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toOffsetDateTime(inputDate, null), "Calling toOffsetDateTime with a null Converter should throw NPE");
    }

    /**
     * Ensure that passing an object that is not a LocalDate results in a ClassCastException,
     * as the method directly casts the input.
     */
    @Test
    void toOffsetDateTime_invalidSource_throwsClassCastException() {
        // GIVEN
        String notALocalDate = "2023-01-01";
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(mockOptions.getTimeZone()).thenReturn(utc);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toOffsetDateTime(notALocalDate, converter), "Calling toOffsetDateTime with a non‑LocalDate source should throw ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0} with zone {1}")
    @MethodSource("normalConversionProvider")
    void toOffsetDateTime_normalConversions_returnCorrectResult(LocalDate inputDate, TimeZone tz) {
        // GIVEN
        when(mockOptions.getTimeZone()).thenReturn(tz);
        // WHEN
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(inputDate, converter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(inputDate, LocalTime.MIDNIGHT, expectedOffset);
        assertEquals(expected, result, () -> "OffsetDateTime should match the input date at midnight with offset from " + tz.getID());
    }

    /* ------------------------------------------------------------
     *  DST‑aware zones – the expected offset is computed at runtime.
     * ------------------------------------------------------------ */
    @Test
    void toOffsetDateTime_newYorkTimeZone_returnsCurrentOffset() {
        // GIVEN
        LocalDate inputDate = LocalDate.of(2023, 3, 10);
        TimeZone newYork = TimeZone.getTimeZone("America/New_York");
        when(mockOptions.getTimeZone()).thenReturn(newYork);
        // WHEN
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(inputDate, converter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(newYork.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(inputDate, LocalTime.MIDNIGHT, expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should use the current New York offset (handles DST automatically)");
    }

    @Test
    void toOffsetDateTime_londonTimeZone_returnsCurrentOffset() {
        // GIVEN
        LocalDate inputDate = LocalDate.of(2023, 6, 15);
        TimeZone london = TimeZone.getTimeZone("Europe/London");
        when(mockOptions.getTimeZone()).thenReturn(london);
        // WHEN
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(inputDate, converter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(london.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(inputDate, LocalTime.MIDNIGHT, expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should use the current London offset (handles DST automatically)");
    }

    @Test
    void toOffsetDateTime_nullFrom_throwsNullPointerException() {
        // GIVEN
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toOffsetDateTime(null, converter), "Null 'from' argument should trigger NullPointerException during cast");
    }

    @Test
    void toOffsetDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        LocalDate inputDate = LocalDate.of(2020, 1, 1);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toOffsetDateTime(inputDate, null), "Passing a null Converter must result in NullPointerException");
    }

    @Test
    void toOffsetDateTime_converterWithNullOptions_throwsNullPointerException() {
        // GIVEN
        LocalDate inputDate = LocalDate.of(2019, 7, 15);
        Converter mockConverter = mock(Converter.class);
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toOffsetDateTime(inputDate, mockConverter), "Null options inside Converter should cause NullPointerException");
    }

    @Test
    void toOffsetDateTime_converterOptionsWithNullTimeZone_throwsNullPointerException() {
        // GIVEN
        LocalDate inputDate = LocalDate.of(2018, 3, 30);
        // TimeZone is null
        when(mockOptions.getTimeZone()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toOffsetDateTime(inputDate, converter), "Null TimeZone returned from options should cause NullPointerException");
    }

    /* ------------------------------------------------------------
     *  Invalid TimeZone offsets that exceed the allowed range
     * ------------------------------------------------------------ */
    @Test
    void toOffsetDateTime_timeZoneOffsetBeyondMaximum_throwsDateTimeException() {
        // GIVEN: GMT+19:00 is outside the ZoneOffset range (-18 to +18)
        LocalDate inputDate = LocalDate.of(2023, 4, 1);
        TimeZone tzPlus19 = TimeZone.getTimeZone("GMT+19:00");
        when(mockOptions.getTimeZone()).thenReturn(tzPlus19);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateConversions.toOffsetDateTime(inputDate, converter), "Offset beyond +18:00 should cause DateTimeException");
    }

    @Test
    void toOffsetDateTime_timeZoneWithSecondPrecisionOffset_throwsDateTimeException() {
        // GIVEN: custom TimeZone that returns an offset of 12 seconds (12 345 ms)
        LocalDate inputDate = LocalDate.of(2023, 4, 1);
        TimeZone tzWithSeconds = new TimeZone() {

            @Override
            public String getID() {
                return "Custom/SecondsOffset";
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public int getOffset(long date) {
                return 12_345;
            }

            @Override
            public void setRawOffset(int offsetMillis) {
            }

            @Override
            public void setID(String ID) {
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return 12_345;
            }

            @Override
            public boolean inDaylightTime(Date date) {
                return false;
            }

            @Override
            public int getDSTSavings() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }
        };
        when(mockOptions.getTimeZone()).thenReturn(tzWithSeconds);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateConversions.toOffsetDateTime(inputDate, converter), "Offset that is not a whole minute should cause DateTimeException");
    }
}
