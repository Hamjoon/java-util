package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_create_Test {

    @Mock
    private Converter // mock of the Converter passed to the method
    mockConverter;

    @Mock
    private ConverterOptions // mock of the ConverterOptions returned by Converter#getOptions()
    mockOptions;

    // for closing MockitoAnnotations
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields (MockitoExtension already does this, but we keep the reference
        // to allow explicit close in @AfterEach for completeness).
        mocks = MockitoAnnotations.openMocks(this);
        // Default stubbing: the converter returns an options object whose time zone is UTC.
        // Use lenient stubbing so that tests which do not need these interactions do not
        // trigger UnnecessaryStubbingException.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
        lenient().when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources.
        if (mocks != null) {
            mocks.close();
        }
    }

    private static Stream<Arguments> provideEpochAndTimeZone() {
        return Stream.of(// Unix epoch, UTC
        Arguments.of(0L, "UTC"), // Positive epoch, New York (America/New_York) – 2021‑07‑01T00:00:00‑04:00
        Arguments.of(1_625_097_600_000L, "America/New_York"), // Negative epoch, Tokyo (Asia/Tokyo) – 1969‑12‑31T15:00:00+09:00
        Arguments.of(-86_400_000L, "Asia/Tokyo"), // Maximum long value
        Arguments.of(Long.MAX_VALUE, "UTC"), // Minimum long value
        Arguments.of(Long.MIN_VALUE, "Europe/London"), // Non‑standard half‑hour offset (GMT+00:45)
        Arguments.of(0L, "GMT+00:45"));
    }

    @Test
    void create_usesProvidedEpochAndTimeZone() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        // (the mockConverter has already been stubbed to return UTC)
        // WHEN
        Calendar result = CalendarConversions.create(epochMilli, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar must be created with the Converter's time zone");
        assertEquals(epochMilli, result.getTimeInMillis(), "Calendar should contain the exact epoch‑millis supplied");
    }

    @Test
    void create_respectsNonUtcTimeZone() {
        // GIVEN
        TimeZone pst = TimeZone.getTimeZone("America/Los_Angeles");
        when(mockOptions.getTimeZone()).thenReturn(pst);
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        // WHEN
        Calendar cal = CalendarConversions.create(epochMilli, mockConverter);
        // THEN
        assertEquals(pst, cal.getTimeZone(), "Calendar must be created with the time zone supplied by ConverterOptions");
        assertEquals(epochMilli, cal.getTimeInMillis(), "Calendar should retain the supplied epoch‑millis regardless of time zone");
    }

    @Test
    void create_nullConverter_throwsNullPointerException() {
        // GIVEN
        long epochMilli = System.currentTimeMillis();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.create(epochMilli, null), "Passing a null Converter should result in NPE");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for normal and extreme epoch values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] epoch={0}, tz={1}")
    @MethodSource("provideEpochAndTimeZone")
    void create_variousEpochs_andTimeZones(long epochMilli, String tzId) {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone(tzId);
        when(mockOptions.getTimeZone()).thenReturn(tz);
        // WHEN
        Calendar cal = CalendarConversions.create(epochMilli, mockConverter);
        // THEN
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(tz, cal.getTimeZone(), () -> "Expected time zone " + tzId + " but got " + cal.getTimeZone().getID());
        assertEquals(epochMilli, cal.getTimeInMillis(), () -> "Calendar timeInMillis should match the supplied epoch value");
    }

    /* -------------------------------------------------------------
     *  Exception handling tests for null options / null time zone
     * ------------------------------------------------------------- */
    @Test
    void create_converterWithNullOptions_throwsNullPointerException() {
        // GIVEN
        long epochMilli = 123L;
        // simulate options == null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.create(epochMilli, mockConverter), "If Converter.getOptions() returns null, NPE should be thrown");
    }

    @Test
    void create_optionsWithNullTimeZone_throwsNullPointerException() {
        // GIVEN
        long epochMilli = 456L;
        // simulate time zone == null
        when(mockOptions.getTimeZone()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.create(epochMilli, mockConverter), "If ConverterOptions.getTimeZone() returns null, NPE should be thrown");
    }
}
