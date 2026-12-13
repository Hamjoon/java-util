package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.sql.Timestamp;
import java.time.Instant;

@ExtendWith(MockitoExtension.class)
class DateConversions_toString_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    /**
     * Minimal {@link Converter} implementation used in tests.
     */
//     private static class TestConverter implements Converter {

        private final ConverterOptions options;

        TestConverter(ZoneId zoneId) {
            this.options = new SimpleOptions(zoneId);
        }

//         @Override
//         public ConverterOptions getOptions() {
//             return options;
//         }

        // The real Converter has many methods; for our tests they are not needed.
//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             throw new UnsupportedOperationException("Not used in toString tests");
//         }
    }

    /**
     * Converter whose {@code getOptions()} returns {@code null}.
     */
//     private static class NullOptionsConverter extends Converter {

        public NullOptionsConverter() {
            super(null);
        }

        @Override
        public ConverterOptions getOptions() {
            return null;
        }
    }

    /**
     * Minimal {@link ConverterOptions} implementation exposing only {@code getZoneId()}.
     */
    private static class SimpleOptions implements ConverterOptions {

        private final ZoneId zoneId;

        SimpleOptions(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        @Override
        public ZoneId getZoneId() {
            return zoneId;
        }
        // Other option methods are irrelevant for these tests.
    }

    @Nested
    @DisplayName("DateConversions.toString – normal formatting")
    class NormalFormattingTests {

        @Test
        void epochDateUtc() {
            Date date = new Date(0L);
            Converter conv = createConverter(ZoneId.of("UTC"));
            String result = DateConversions.toString(date, conv);
            assertEquals("1970-01-01T00:00:00.000Z", result);
        }

        @Test
        void dateWithMillisInParis() {
            Date date = new Date(1622547801234L);
            Converter conv = createConverter(ZoneId.of("Europe/Paris"));
            String result = DateConversions.toString(date, conv);
            assertEquals("2021-06-01T14:56:41.234+02:00", result);
        }

        @Test
        void dateWithMillisInNewYork() {
            Date date = new Date(1622547801234L);
            Converter conv = createConverter(ZoneId.of("America/New_York"));
            String result = DateConversions.toString(date, conv);
            assertEquals("2021-06-01T09:56:41.234-04:00", result);
        }

        @Test
        void singleDigitMillisecondPadding() {
            // 5 ms after epoch
            Date date = new Date(5L);
            Converter conv = createConverter(ZoneId.of("UTC"));
            String result = DateConversions.toString(date, conv);
            assertEquals("1970-01-01T00:00:00.005Z", result);
        }

        @Test
        void negativeTimestampHandling() {
            Date date = new Date(-123456789L);
            Converter conv = createConverter(ZoneId.of("UTC"));
            String result = DateConversions.toString(date, conv);
            assertEquals("1969-12-30T13:42:23.211Z", result);
        }

        @Test
        void nonHourOffsetZone() {
            Date date = new Date(0L);
            // +05:45
            Converter conv = createConverter(ZoneId.of("Asia/Kathmandu"));
            String result = DateConversions.toString(date, conv);
            assertEquals("1970-01-01T05:45:00.000+05:45", result);
        }

        @Test
        void dstTransitionJustBeforeSpringForward() {
            Instant instant = Instant.parse("2021-03-14T06:59:59Z");
            Date date = new Date(instant.toEpochMilli());
            Converter conv = createConverter(ZoneId.of("America/New_York"));
            String result = DateConversions.toString(date, conv);
            assertEquals("2021-03-14T01:59:59.000-05:00", result);
        }

        @Test
        void dstTransitionJustAfterSpringForward() {
            Instant instant = Instant.parse("2021-03-14T07:00:00Z");
            Date date = new Date(instant.toEpochMilli());
            Converter conv = createConverter(ZoneId.of("America/New_York"));
            String result = DateConversions.toString(date, conv);
            assertEquals("2021-03-14T03:00:00.000-04:00", result);
        }

        @Test
        void timestampSubclassHandling() {
            Timestamp ts = Timestamp.valueOf("2021-06-01 14:56:41.234");
            Converter conv = createConverter(ZoneId.of("Europe/Paris"));
            String result = DateConversions.toString(ts, conv);
            assertEquals("2021-06-01T14:56:41.234+02:00", result);
        }

        @Test
        void farFutureDateYear3000() {
            Instant instant = Instant.parse("3000-01-01T00:00:00Z");
            Date date = new Date(instant.toEpochMilli());
            Converter conv = createConverter(ZoneId.of("UTC"));
            String result = DateConversions.toString(date, conv);
            assertEquals("3000-01-01T00:00:00.000Z", result);
        }
    }

    @Nested
    @DisplayName("DateConversions.toString – exception handling")
    class ExceptionHandlingTests {

        @Test
        void nullFromArgumentThrowsNPE() {
            Converter conv = createConverter(ZoneId.of("UTC"));
            assertThrows(NullPointerException.class, () -> DateConversions.toString(null, conv));
        }

        @Test
        void nonDateFromArgumentThrowsClassCastException() {
            Converter conv = createConverter(ZoneId.of("UTC"));
            assertThrows(ClassCastException.class, () -> DateConversions.toString("2021-01-01", conv));
        }

        @Test
        void nullConverterThrowsNPE() {
            Date date = new Date(0L);
            assertThrows(NullPointerException.class, () -> DateConversions.toString(date, null));
        }

        @Test
        void converterWithNullZoneIdThrowsNPE() {
            Date date = new Date(0L);
            // SimpleOptions will hold null
            Converter conv = createConverter(null);
            assertThrows(NullPointerException.class, () -> DateConversions.toString(date, conv));
        }

        @Test
        void converterGetOptionsReturnsNullThrowsNPE() {
            Date date = new Date(0L);
            Converter conv = mock(Converter.class);
            when(conv.getOptions()).thenReturn(null);
            assertThrows(NullPointerException.class, () -> DateConversions.toString(date, conv));
        }

        @Test
        void dateSubclassThrowsRuntimeExceptionPropagates() {
            // Anonymous subclass that throws from toInstant()
            Date badDate = new Date() {

                @Override
                public Instant toInstant() {
                    throw new RuntimeException("forced failure");
                }
            };
            Converter conv = createConverter(ZoneId.of("UTC"));
            RuntimeException ex = assertThrows(RuntimeException.class, () -> DateConversions.toString(badDate, conv));
            assertEquals("forced failure", ex.getMessage());
        }

        @Test
        void converterZoneIdThrowsIllegalStateExceptionPropagates() {
            // Converter whose getOptions().getZoneId() throws IllegalStateException
            Converter conv = mock(Converter.class);
            ConverterOptions opts = mock(ConverterOptions.class);
            when(conv.getOptions()).thenReturn(opts);
            when(opts.getZoneId()).thenThrow(new IllegalStateException("zone not available"));
            Date date = new Date(0L);
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DateConversions.toString(date, conv));
            assertEquals("zone not available", ex.getMessage());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: Converter -> ConverterOptions -> ZoneId
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test for isolation
        reset(mockConverter, mockOptions);
    }

    /**
     * Helper that creates a real {@link Converter} instance bound to the supplied {@link ZoneId}.
     *
     * @param zoneId the zone to be used by the converter (may be {@code null})
     * @return a {@link Converter} ready for use in tests
     */
    private static Converter createConverter(ZoneId zoneId) {
        return new Converter(new SimpleOptions(zoneId));
    }

    @Test
    void toString_formatsDateInUtcZone() {
        // GIVEN
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        // 2023‑01‑01T12:34:56.789Z  (epoch millis = 1672578896789)
        Date date = new Date(1672578896789L);
        // WHEN
        String result = DateConversions.toString(date, mockConverter);
        // THEN
        // Expected pattern: yyyy-MM-dd'T'HH:mm:ss.SSS+HH:MM (UTC uses "Z")
        assertEquals("2023-01-01T12:34:56.789+00:00", result);
    }

    @Test
    void toString_formatsDateInNewYorkZone() {
        // GIVEN
        ZoneId newYork = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(newYork);
        // Same instant as above: 2023‑01‑01T12:34:56.789Z
        Date date = new Date(1672578896789L);
        // WHEN
        String result = DateConversions.toString(date, mockConverter);
        // THEN
        // In winter New York is UTC‑05:00, so local time is 07:34:56.789‑05:00
        assertEquals("2023-01-01T07:34:56.789-05:00", result);
    }
}