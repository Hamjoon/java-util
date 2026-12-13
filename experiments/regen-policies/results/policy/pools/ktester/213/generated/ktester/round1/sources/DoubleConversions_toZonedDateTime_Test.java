package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toZonedDateTime_Test {

    /**
     * Mocked converter used for the first test case.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mocked options returned by the mocked converter.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Holds the {@link AutoCloseable} returned by {@link MockitoAnnotations#openMocks(Object)}.
     */
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required because we use @Mock fields without @InjectMocks).
        mocks = MockitoAnnotations.openMocks(this);
        // Common stubbing for the mocked converter:
        //   * It must return the mocked options.
        //   * The options must return a known ZoneId (UTC in this case).
        //   * Any conversion request for an Instant should return a fixed Instant.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(Instant.parse("2023-01-01T12:34:56Z"));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release the Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Verifies that {@code DoubleConversions.toZonedDateTime} obtains an {@link Instant}
     * via the supplied {@link Converter} and then applies the zone from the converter's
     * {@link ConverterOptions}.
     */
    @Test
    void testToZonedDateTimeUsesMockedConverterAndZone() {
        // The actual value of the source object is irrelevant because the converter is mocked.
        Object dummySource = new Object();
        ZonedDateTime result = DoubleConversions.toZonedDateTime(dummySource, mockConverter);
        assertNotNull(result, "Resulting ZonedDateTime should not be null");
        assertEquals(ZoneId.of("UTC"), result.getZone(), "ZonedDateTime should use the zone supplied by ConverterOptions");
        assertEquals(Instant.parse("2023-01-01T12:34:56Z"), result.toInstant(), "ZonedDateTime should represent the Instant returned by the mocked Converter");
    }

    /**
     * Uses a real {@link Converter} (with default conversion logic) to ensure that an
     * {@link Instant} source is correctly transformed into a {@link ZonedDateTime}
     * respecting the zone configured in {@link ConverterOptions}.
     */
    @Test
    void testToZonedDateTimeFromInstantWithRealConverter() {
        // Create a mock ConverterOptions that returns the desired ZoneId.
        ConverterOptions realOptions = mock(ConverterOptions.class);
        when(realOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        // Build a real Converter using the mocked options.
        Converter realConverter = new Converter(realOptions);
        Instant sourceInstant = Instant.parse("2022-12-31T23:00:00Z");
        ZonedDateTime result = DoubleConversions.toZonedDateTime(sourceInstant, realConverter);
        assertNotNull(result, "Resulting ZonedDateTime should not be null");
        assertEquals(sourceInstant, result.toInstant(), "The instant part of the result must match the source Instant");
        assertEquals(ZoneId.of("America/New_York"), result.getZone(), "The zone of the result must match the zone configured in ConverterOptions");
    }

    /**
     * Ensures that passing a {@code null} {@link Converter} results in a {@link NullPointerException},
     * because the implementation attempts to call {@code converter.getOptions()}.
     */
    @Test
    void test_toZonedDateTime_nullConverter() {
        Instant source = Instant.now();
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(source, null), "Calling toZonedDateTime with a null Converter should throw NullPointerException");
    }
}
