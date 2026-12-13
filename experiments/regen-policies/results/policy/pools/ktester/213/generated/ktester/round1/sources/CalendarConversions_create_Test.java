package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_create_Test {

    /**
     * The Converter mock used for all tests.
     */
    @Mock
    private Converter mockConverter;

    /**
     * The ConverterOptions mock returned by {@code mockConverter.getOptions()}.
     */
    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy so that mockConverter.getOptions() returns mockOptions.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test independent.
        reset(mockConverter, mockOptions);
    }

    /**
     * Provides test data for the TimeZone handling group.
     *
     * Each argument consists of:
     * <ul>
     *   <li>epoch milliseconds to pass to {@code create}</li>
     *   <li>the {@link TimeZone} that the mocked {@link ConverterOptions} should return</li>
     *   <li>a description for the test case (used only for readability)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> timeZoneProvider() {
        return Stream.of(// epoch 0 → 1970‑01‑01T00:00:00Z, UTC time‑zone
        org.junit.jupiter.params.provider.Arguments.of(0L, TimeZone.getTimeZone("UTC"), "UTC epoch 0"), // 2021‑01‑01T00:00:00Z expressed in America/New_York (UTC‑5)
        org.junit.jupiter.params.provider.Arguments.of(1_609_459_200_000L, TimeZone.getTimeZone("America/New_York"), "America/New_York epoch 2021‑01‑01"));
    }

    /**
     * Verify that {@code CalendarConversions.create} respects the epoch milliseconds
     * and the time‑zone supplied by the {@link Converter}'s options.
     */
    @Test
    void testCreateRespectsEpochAndTimeZone_Utc() {
        // 2021‑05‑31T12:00:00.123Z
        long epochMilli = 1_620_548_800_123L;
        TimeZone utc = TimeZone.getTimeZone("UTC");
        // Stub the options to return the desired time‑zone.
        when(mockOptions.getTimeZone()).thenReturn(utc);
        Calendar cal = CalendarConversions.create(epochMilli, mockConverter);
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(epochMilli, cal.getTimeInMillis(), "Calendar should contain the exact epoch milliseconds supplied");
        assertEquals(utc, cal.getTimeZone(), "Calendar should be created with the time‑zone from ConverterOptions");
    }

    /**
     * Verify the same behaviour with a non‑UTC time‑zone (Asia/Tokyo) and a different epoch.
     */
    @Test
    void testCreateRespectsEpochAndTimeZone_Tokyo() {
        // 2022‑01‑01T02:45:23.456+09:00
        long epochMilli = 1_640_995_123_456L;
        TimeZone tokyo = TimeZone.getTimeZone("Asia/Tokyo");
        when(mockOptions.getTimeZone()).thenReturn(tokyo);
        Calendar cal = CalendarConversions.create(epochMilli, mockConverter);
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(epochMilli, cal.getTimeInMillis(), "Calendar should contain the exact epoch milliseconds supplied");
        assertEquals(tokyo, cal.getTimeZone(), "Calendar should be created with the time‑zone from ConverterOptions");
    }

    /**
     * Verifies that {@link CalendarConversions#create(long, Converter)} respects the supplied
     * epoch milliseconds and the time‑zone provided by the {@link Converter}'s options.
     *
     * The test is parameterized to cover both UTC and a non‑UTC zone.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("timeZoneProvider")
    void testCreateRespectsEpochAndTimeZone_Param(long epochMilli, TimeZone tz, String _desc) {
        // Arrange: stub the options hierarchy for this specific test case.
        when(mockOptions.getTimeZone()).thenReturn(tz);
        // Act: invoke the method under test.
        Calendar cal = CalendarConversions.create(epochMilli, mockConverter);
        // Assert: basic contract checks.
        assertNotNull(cal, "Calendar should never be null");
        assertEquals(epochMilli, cal.getTimeInMillis(), "Calendar must contain the exact epoch milliseconds supplied");
        assertEquals(tz, cal.getTimeZone(), "Calendar must be created with the time‑zone from ConverterOptions");
    }

    /**
     * When the {@link ConverterOptions#getTimeZone()} returns {@code null},
     * {@link Calendar#getInstance(TimeZone)} throws {@link NullPointerException}.
     */
    @Test
    void testCreateWithNullTimeZone_throwsNPE() {
        // Arrange: a separate mock hierarchy that returns null for the time‑zone.
        Converter converterWithNullTZ = mock(Converter.class);
        ConverterOptions optionsWithNullTZ = mock(ConverterOptions.class);
        when(converterWithNullTZ.getOptions()).thenReturn(optionsWithNullTZ);
        when(optionsWithNullTZ.getTimeZone()).thenReturn(null);
        // Act & Assert: NPE is expected.
        assertThrows(NullPointerException.class, () -> CalendarConversions.create(0L, converterWithNullTZ), "Expected NullPointerException when ConverterOptions returns a null TimeZone");
    }

    /**
     * When the {@code Converter} argument itself is {@code null},
     * the method attempts to call {@code converter.getOptions()} and therefore throws
     * {@link NullPointerException}.
     */
    @Test
    void testCreateWithNullConverter_throwsNPE() {
        // Act & Assert: NPE is expected because the method dereferences a null converter.
        assertThrows(NullPointerException.class, () -> CalendarConversions.create(123_456_789L, null), "Expected NullPointerException when Converter argument is null");
    }
}
