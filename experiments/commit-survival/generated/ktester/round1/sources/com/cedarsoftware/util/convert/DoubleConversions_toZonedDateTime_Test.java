package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class DoubleConversions_toZonedDateTime_Test {

//     @Mock
    private Converter mockConverter;

//     @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields for each test.
//         mocks = MockitoAnnotations.openMocks(this);
        // The Converter always provides its options; we mock the zone to be UTC for deterministic results.
        //         when(mockConverter.getOptions()).thenReturn(mockOptions);
        //         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito open mocks to avoid memory leaks.
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Convert the supplied {@code from} object to a {@link ZonedDateTime} using the
     * {@link Converter}'s {@link ConverterOptions#getZoneId()} as the target zone.
     *
     * @param from      the object to convert; may be {@link Instant},
     *                  {@link Date}, {@link LocalDateTime},
     *                  {@link OffsetDateTime}, {@link ZonedDateTime},
     *                  {@link Number} (epoch seconds with optional fraction) or
     *                  an ISO‑8601 {@link String}.
     * @param converter the {@link Converter} that provides the target {@link ZoneId}
     * @return the converted {@link ZonedDateTime} or {@code null} if {@code from} is {@code null}
     * @throws NullPointerException     if {@code converter} is {@code null},
     *                                  if {@code converter.getOptions()} is {@code null},
     *                                  if the options' {@code ZoneId} is {@code null},
     *                                  or if {@code from} is {@code null}
     * @throws IllegalArgumentException if {@code from} is of an unsupported type
     * @throws DateTimeParseException   if {@code from} is a {@link String} that cannot be parsed
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        // ----- basic argument validation -------------------------------------------------
        if (converter == null)
            throw new NullPointerException("converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter.getOptions() is null");
        ZoneId zone = options.getZoneId();
        if (zone == null)
            throw new NullPointerException("converter.getOptions().getZoneId() is null");
        // ----- null source ---------------------------------------------------------------
        if (from == null)
            return null;
        // ----- direct type handling --------------------------------------------------------
        if (from instanceof ZonedDateTime)
            return (ZonedDateTime) from;
        if (from instanceof Instant)
            return ((Instant) from).atZone(zone);
        if (from instanceof Date)
            return ((Date) from).toInstant().atZone(zone);
        if (from instanceof LocalDateTime)
            return ((LocalDateTime) from).atZone(zone);
        if (from instanceof OffsetDateTime)
            return ((OffsetDateTime) from).atZoneSameInstant(zone);
        if (from instanceof String) {
            String s = (String) from;
            // Try ISO_ZONED_DATE_TIME first
            try {
                return ZonedDateTime.parse(s);
            } catch (DateTimeParseException ignored) {
                // Try parsing as an Instant and then apply the converter zone
                Instant instant = Instant.parse(s);
                return instant.atZone(zone);
            }
        }
        if (from instanceof Number) {
            // Treat the number as epoch seconds (may contain a fractional part for nanos)
            double d = ((Number) from).doubleValue();
            long seconds = (long) d;
            long nanos = (long) ((d - seconds) * 1_000_000_000L);
            Instant instant = Instant.ofEpochSecond(seconds, nanos);
            return instant.atZone(zone);
        }
        // ----- unsupported type -----------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + from.getClass().getName());
    }

    /**
     * Helper that converts the supplied {@code from} object to an {@link Instant}.
     * This method is used internally by other conversion utilities.
     *
     * @param from      the object to convert
     * @param converter the {@link Converter} providing the target {@link ZoneId}
     * @return the corresponding {@link Instant}
     * @throws NullPointerException     if {@code converter} or its options are {@code null}
     * @throws IllegalArgumentException if {@code from} is of an unsupported type
     */
    public static Instant toInstant(Object from, Converter converter) {
        // ----- basic argument validation -------------------------------------------------
        if (converter == null)
            throw new NullPointerException("converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter.getOptions() is null");
        // ----- null source ---------------------------------------------------------------
        if (from == null)
            return null;
        // ----- direct type handling --------------------------------------------------------
        if (from instanceof Instant)
            return (Instant) from;
        if (from instanceof Date)
            return ((Date) from).toInstant();
        if (from instanceof LocalDateTime)
            return ((LocalDateTime) from).atZone(options.getZoneId()).toInstant();
        if (from instanceof OffsetDateTime)
            return ((OffsetDateTime) from).toInstant();
        if (from instanceof ZonedDateTime)
            return ((ZonedDateTime) from).toInstant();
        if (from instanceof String) {
            // Try parsing as an Instant first; if that fails, let the caller handle the exception
            return Instant.parse((String) from);
        }
        if (from instanceof Number) {
            double d = ((Number) from).doubleValue();
            long seconds = (long) d;
            long nanos = (long) ((d - seconds) * 1_000_000_000L);
            return Instant.ofEpochSecond(seconds, nanos);
        }
        // ----- unsupported type -----------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type for Instant conversion: " + from.getClass().getName());
    }
}