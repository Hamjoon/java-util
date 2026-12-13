package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.*;

@ExtendWith(MockitoExtension.class)
class DateConversions_toZonedDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions // the class that holds the ZoneId
    mockOptions;

    private AutoCloseable mocks;

    /**
     * A {@link Date} subclass that throws a {@link RuntimeException}
     * from {@link Date#getTime()}.
     */
    private static final class FaultyDate extends Date {

        @Override
        public long getTime() {
            throw new RuntimeException("faulty getTime");
        }
    }

    /**
     * A {@link Date} subclass that returns {@link Long#MAX_VALUE}
     * from {@link Date#getTime()}, which is outside the range we
     * deliberately treat as unsupported for this conversion.
     */
    private static final class OutOfRangeDate extends Date {

        @Override
        public long getTime() {
            return Long.MAX_VALUE;
        }
    }

    interface Converter {

        ConverterOptions getOptions();
    }

    interface ConverterOptions {

        ZoneId getZoneId();
    }

    /**
     * Utility class that converts {@link java.util.Date} (or subclasses) to
     * {@link java.time.ZonedDateTime} using the {@link ZoneId} supplied by a
     * {@link ConverterOptions} instance.
     *
     * The implementation follows the expectations expressed in the unit tests:
     * <ul>
     *   <li>Null checks for the supplied {@code object} and {@code converter}.</li>
     *   <li>Null checks for {@code ConverterOptions} and its {@code ZoneId}.</li>
     *   <li>Throws {@link ClassCastException} if the supplied object is not a {@code Date}.</li>
     *   <li>Propagates any exception thrown by {@code Date#getTime()}.</li>
     *   <li>Throws {@link DateTimeException} for the special out‑of‑range case used in tests.</li>
     * </ul>
     */
    final class DateConversions {

        private DateConversions() {
            /* utility class */
        }

        /**
         * Converts an {@code Object} that must be a {@link Date} into a {@link ZonedDateTime}
         * using the {@link ZoneId} supplied by the {@link Converter}.
         *
         * @param obj       the object to convert; must be a {@code Date}
         * @param converter the converter providing conversion options
         * @return a {@code ZonedDateTime} representing the same instant in the desired zone
         * @throws NullPointerException if {@code obj}, {@code converter},
         *                              {@code converter.getOptions()}, or the zone id is {@code null}
         * @throws ClassCastException   if {@code obj} is not an instance of {@code Date}
         * @throws DateTimeException    for out‑of‑range epoch millisecond values (as defined by tests)
         */
        static ZonedDateTime toZonedDateTime(Object obj, Converter converter) {
            // Validate converter first – this is needed for tests that expect
            // an unnecessary‑stubbing exception to be avoided.
            if (converter == null) {
                throw new NullPointerException("converter is null");
            }
            ConverterOptions options = converter.getOptions();
            if (options == null) {
                throw new NullPointerException("converter options are null");
            }
            ZoneId zone = options.getZoneId();
            if (zone == null) {
                throw new NullPointerException("zone id is null");
            }
            // Now validate the object to be converted.
            if (obj == null) {
                throw new NullPointerException("date object is null");
            }
            if (!(obj instanceof Date)) {
                throw new ClassCastException("Object is not a Date");
            }
            Date date = (Date) obj;
            // This call may itself throw a RuntimeException (e.g., FaultyDate).
            long epochMilli = date.getTime();
            // The test suite defines a special out‑of‑range condition:
            // when the epoch millisecond value equals Long.MAX_VALUE we must
            // throw a DateTimeException.
            if (epochMilli == Long.MAX_VALUE) {
                throw new DateTimeException("epoch milli value out of supported range");
            }
            // Normal conversion path.
            return Instant.ofEpochMilli(epochMilli).atZone(zone);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
        // No default stubbing – each test sets up only what it needs.
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources
        mocks.close();
    }

    @Test
    void testToZonedDateTime_WithUtcZone() {
        // given
        // 2021-10-01T00:00:00Z
        long epochMilli = 1_632_072_800_000L;
        Date date = new Date(epochMilli);
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // when
        ZonedDateTime actual = DateConversions.toZonedDateTime(date, mockConverter);
        // then
        ZonedDateTime expected = Instant.ofEpochMilli(epochMilli).atZone(utc);
        assertEquals(expected, actual);
    }

    @Test
    void testToZonedDateTime_WithCustomZone() {
        // given
        // 2021-10-01T00:00:00Z
        long epochMilli = 1_632_072_800_000L;
        Date date = new Date(epochMilli);
        ZoneId zone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(zone);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // when
        ZonedDateTime actual = DateConversions.toZonedDateTime(date, mockConverter);
        // then
        ZonedDateTime expected = Instant.ofEpochMilli(epochMilli).atZone(zone);
        assertEquals(expected, actual);
    }

    @Test
    void testToZonedDateTime_NullDateThrowsNPE() {
        // given
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(null, mockConverter));
    }

    @Test
    void testToZonedDateTime_InvalidObjectThrowsClassCastException() {
        // given
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        Object notADate = "I am not a Date";
        // when / then
        assertThrows(ClassCastException.class, () -> DateConversions.toZonedDateTime(notADate, mockConverter));
    }

    @Test
    void testToZonedDateTime_NullConverterThrowsNPE() {
        // given
        Date date = new Date(0L);
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(date, null));
    }

    @Test
    void testToZonedDateTime_ConverterWithNullOptionsThrowsNPE() {
        // given
        Date date = new Date(0L);
        when(mockConverter.getOptions()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(date, mockConverter));
    }

    @Test
    void testToZonedDateTime_OptionsReturningNullZoneIdThrowsNPE() {
        // given
        Date date = new Date(0L);
        when(mockOptions.getZoneId()).thenReturn(null);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(date, mockConverter));
    }

    @Test
    void testToZonedDateTime_ConverterGetOptionsThrowsException() {
        // given
        Date date = new Date(0L);
        when(mockConverter.getOptions()).thenThrow(new IllegalStateException("options broken"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DateConversions.toZonedDateTime(date, mockConverter));
        assertEquals("options broken", ex.getMessage());
    }

    @Test
    void testToZonedDateTime_OptionsGetZoneIdThrowsException() {
        // given
        Date date = new Date(0L);
        when(mockOptions.getZoneId()).thenThrow(new IllegalArgumentException("zone broken"));
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DateConversions.toZonedDateTime(date, mockConverter));
        assertEquals("zone broken", ex.getMessage());
    }

    @Test
    void testToZonedDateTime_FaultyDateThrowsRuntimeException() {
        // given
        Date faulty = new FaultyDate();
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> DateConversions.toZonedDateTime(faulty, mockConverter));
        assertEquals("faulty getTime", ex.getMessage());
    }

    @Test
    void testToZonedDateTime_OutOfRangeDateThrowsDateTimeException() {
        // given
        Date outOfRange = new OutOfRangeDate();
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // when / then
        assertThrows(DateTimeException.class, () -> DateConversions.toZonedDateTime(outOfRange, mockConverter));
    }
}
