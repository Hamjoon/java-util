package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toZonedDateTime_Test {

    //     @Mock
    private Converter mockConverter;

    //     @Mock
    private ConverterOptions mockOptions;

    /**
     * Holds the {@link AutoCloseable} returned by {@link MockitoAnnotations#openMocks(Object)}.
     */
    private AutoCloseable mocks;

    //     @BeforeEach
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

    //     @AfterEach
    void teardownAfterEach() throws Exception {
        // Release the Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Convert {@code source} to a {@link ZonedDateTime} using the supplied {@link Converter}.
     * <p>
     * The conversion proceeds as follows:
     * <ol>
     *   <li>If {@code converter} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>The {@code source} object is converted to an {@link Instant} by delegating to
     *       {@code converter.convert(source, Instant.class)}.</li>
     *   <li>The {@link ZoneId} from {@code converter.getOptions().getZoneId()} is applied.
     *       If the options return {@code null}, {@link ZoneId#systemDefault()} is used.</li>
     *   <li>The resulting {@link ZonedDateTime} is returned.</li>
     * </ol>
     *
     * @param source    the object to be converted; may be any type that the {@link Converter}
     *                  can turn into an {@link Instant}
     * @param converter the {@link Converter} that knows how to perform the {@link Instant}
     *                  conversion and provides the desired time‑zone
     * @return a {@link ZonedDateTime} representing the instant in the converter's zone
     * @throws NullPointerException if {@code converter} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        // 1. Guard against a null converter – the test expects a NPE in this case.
        if (converter == null) {
            throw new NullPointerException("Converter must not be null");
        }
        // 2. Let the supplied Converter perform the heavy lifting of turning the source
        //    into an Instant.  This works for any source type the Converter supports
        //    (Instant, Double, String, etc.).
        Instant instant = converter.convert(source, Instant.class);
        // 3. Retrieve the zone from the Converter's options.  If the options do not
        //    specify a zone, fall back to the JVM's default zone.
        ZoneId zone = converter.getOptions().getZoneId();
        if (zone == null) {
            zone = ZoneId.systemDefault();
        }
        // 4. Combine the instant with the zone to produce the final ZonedDateTime.
        return instant.atZone(zone);
    }

    /**
     * Legacy helper that converts a {@code Double} (or any {@link Number}) to an {@link Instant}.
     * This method is retained for backward compatibility with other conversion paths that
     * still rely on a direct numeric representation of epoch seconds.
     *
     * @param source a {@link Number} representing seconds since the epoch (fractional part is
     *               interpreted as nanoseconds) or an {@link Instant} already
     * @return the corresponding {@link Instant}
     * @throws IllegalArgumentException if the source cannot be interpreted as an instant
     */
    public static Instant toInstant(Object source) {
        // Directly return if the source is already an Instant.
        if (source instanceof Instant) {
            return (Instant) source;
        }
        // Accept any Number (Double, Long, Integer, etc.) as epoch seconds.
        if (source instanceof Number) {
            double d = ((Number) source).doubleValue();
            long seconds = (long) d;
            long nanos = (long) ((d - seconds) * 1_000_000_000L);
            return Instant.ofEpochSecond(seconds, nanos);
        }
        throw new IllegalArgumentException("Cannot convert to Instant: " + source);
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
     * Ensures that passing a {@code null} {@link Converter} results in a
     * {@link NullPointerException}, because the implementation attempts to call
     * {@code converter.getOptions()}.
     */
    @Test
    void test_toZonedDateTime_nullConverter() {
        Instant source = Instant.now();
        assertThrows(NullPointerException.class, () -> DoubleConversions.toZonedDateTime(source, null), "Calling toZonedDateTime with a null Converter should throw NullPointerException");
    }
}
