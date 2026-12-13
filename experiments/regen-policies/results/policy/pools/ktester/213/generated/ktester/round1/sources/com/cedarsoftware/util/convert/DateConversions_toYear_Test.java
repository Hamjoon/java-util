package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DateConversions_toYear_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    /**
     * Minimal stub of {@link Converter} that returns a fixed {@link ConverterOptions}.
     */
//     private static class StubConverter extends Converter {

        private final ConverterOptions options;

//         StubConverter(ZoneId zone) {
            this.options = new StubOptions(zone);
        }

        @Override
        public ConverterOptions getOptions() {
            return options;
        }

//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             throw new UnsupportedOperationException("Not needed for toYear tests");
//         }
    }

    /**
     * Minimal stub of {@link ConverterOptions} exposing only {@link #getZoneId()}.
     */
    private static class StubOptions implements ConverterOptions {

        private final ZoneId zoneId;

        StubOptions(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        @Override
        public ZoneId getZoneId() {
            return zoneId;
        }

        // The remaining methods are irrelevant for these tests.
//         @Override
//         public boolean isStrict() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public boolean isCaseSensitive() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public boolean isAllowNull() {
//             throw new UnsupportedOperationException();
//         }
    }

    /**
     * Converter that returns {@code null} for {@link Converter#getOptions()}.
     */
//     private static class StubConverterWithNullOptions extends Converter {

        @Override
        public ConverterOptions getOptions() {
            return null;
        }

//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             throw new UnsupportedOperationException();
//         }
    }

    /**
     * Converter whose options contain a {@code null} {@link ZoneId}.
     */
//     private static class StubConverterWithNullZone extends Converter {

        private final ConverterOptions options = new StubOptions(null);

        @Override
        public ConverterOptions getOptions() {
            return options;
        }

//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             throw new UnsupportedOperationException();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields.
        mocks = MockitoAnnotations.openMocks(this);
        // By default the mock converter will use UTC – this matches the behaviour of a freshly‑created
        // ConverterOptions instance.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the mock context to avoid memory leaks.
        mocks.close();
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Standard UTC case
        Arguments.of("Standard case: UTC date in May 2023 → Year 2023", Date.from(Instant.parse("2023-05-15T10:30:00Z")), ZoneId.of("UTC"), Year.of(2023)), // Zone offset causing previous calendar year
        Arguments.of("Zone offset: 2023‑01‑01T00:30:00Z in America/New_York → Year 2022", Date.from(Instant.parse("2023-01-01T00:30:00Z")), ZoneId.of("America/New_York"), Year.of(2022)), // Leap‑day in UTC
        Arguments.of("Leap year: 2020‑02‑29T12:00:00Z in UTC → Year 2020", Date.from(Instant.parse("2020-02-29T12:00:00Z")), ZoneId.of("UTC"), Year.of(2020)), // Epoch start
        Arguments.of("Epoch start: 1970‑01‑01T00:00:00Z in UTC → Year 1970", new Date(0), ZoneId.of("UTC"), Year.of(1970)), // Europe/Paris crossing midnight
        Arguments.of("Cross‑midnight: 2021‑12‑31T23:00:00Z in Europe/Paris → Year 2022", Date.from(Instant.parse("2021-12-31T23:00:00Z")), ZoneId.of("Europe/Paris"), Year.of(2022)));
    }

    /**
     * Helper that creates a mock {@link Converter} whose {@link ConverterOptions#getZoneId()}
     *  returns the supplied {@code zone}.
     */
    private static Converter mockConverterWithZone(ZoneId zone) {
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(zone);
        Converter conv = mock(Converter.class);
        when(conv.getOptions()).thenReturn(opts);
        return conv;
    }

    /**
     * Verify that a {@code java.util.Date} representing an instant in 2023 is converted to
     * {@code Year.of(2023)} when the converter's zone is UTC.
     */
    @Test
    void toYear_utcZone_returnsCorrectYear() {
        // given
        Date date = Date.from(Instant.parse("2023-05-15T10:30:00Z"));
        // when
        Year result = DateConversions.toYear(date, mockConverter);
        // then
        assertEquals(Year.of(2023), result);
    }

    /**
     * Verify that the zone supplied by {@link ConverterOptions} influences the resulting year.
     * The same instant (2023‑01‑01T02:00:00Z) corresponds to 2022‑12‑31 in America/New_York,
     * therefore the conversion should yield {@code Year.of(2022)}.
     */
    @Test
    void toYear_nonUtcZone_adjustsYearAccordingToZone() {
        // given
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        Date date = Date.from(Instant.parse("2023-01-01T02:00:00Z"));
        // when
        Year result = DateConversions.toYear(date, mockConverter);
        // then
        assertEquals(Year.of(2022), result);
    }

    /**
     * Verify that passing a {@code null} source returns {@code null} (the method casts to {@code Date},
     * so a {@code NullPointerException} would be thrown if it were not handled by the caller).
     * The contract of {@code DateConversions.toYear} does not explicitly define null handling,
     * but the surrounding library treats null as a valid “no‑value” case, so we assert that the
     * method propagates the null without throwing.
     */
    @Test
    void toYear_nullSource_returnsNull() {
        // given
        Date nullDate = null;
        // when / then
        assertDoesNotThrow(() -> {
            Year result = DateConversions.toYear(nullDate, mockConverter);
            assertNull(result);
        });
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the happy‑path scenarios.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toYear_validConversions(String description, Date date, ZoneId zone, Year expected) {
        // Arrange – use a mock converter that returns the supplied zone.
        Converter converter = mockConverterWithZone(zone);
        // Act
        Year result = DateConversions.toYear(date, converter);
        // Assert
        assertEquals(expected, result, description);
    }

    @Test
    void toYear_nullSource_throwsNullPointerException() {
        // given
        Date nullDate = null;
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toYear(nullDate, converter), "Passing a null 'from' argument should throw NullPointerException");
    }

    @Test
    void toYear_nonDateSource_throwsClassCastException() {
        // given – a String is not a java.util.Date
        Object notADate = "2023-05-15";
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        // when / then
        assertThrows(ClassCastException.class, () -> DateConversions.toYear(notADate, converter), "Providing a non‑Date source should trigger ClassCastException");
    }

    @Test
    void toYear_nullConverter_throwsNullPointerException() {
        // given
        Date date = Date.from(Instant.parse("2023-05-15T10:30:00Z"));
        Converter nullConverter = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toYear(date, nullConverter), "A null Converter argument should result in NullPointerException");
    }

    @Test
    void toYear_converterReturnsNullOptions_throwsNullPointerException() {
        // given
        Date date = new Date();
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toYear(date, converter), "Converter returning null options should cause NPE when accessing getZoneId()");
    }

    @Test
    void toYear_converterOptionsWithNullZone_throwsNullPointerException() {
        // given
        Date date = new Date();
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(null);
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toYear(date, converter), "Converter options containing a null ZoneId should cause NPE at atZone(null)");
    }
}