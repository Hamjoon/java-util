package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toString_Test {

    //     @Mock
    private Converter // the Converter used by TimestampConversions
    converter;

    //     @Mock
    private ConverterOptions // options returned from converter.getOptions()
    options;

    // -----------------------------------------------------------------------
    interface Converter {

        /**
         * Returns the options associated with this converter.
         *
         * @return the {@link ConverterOptions} instance (may be {@code null} in error cases)
         */
        ConverterOptions getOptions();
    }

    interface ConverterOptions {

        /**
         * The {@link ZoneId} that should be used for date‑time conversions.
         *
         * @return the zone identifier (may be {@code null} in error cases)
         */
        ZoneId getZoneId();
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default configure the mocks so that converter.getOptions().getZoneId() returns UTC
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    /**
     * Convert a {@link Timestamp} to a String respecting the {@link Converter}'s
     * {@link ConverterOptions#getZoneId()}.
     *
     * @param source    the object to convert; must be a {@link Timestamp}
     * @param converter the converter providing options (must not be {@code null})
     * @return the formatted timestamp string
     * @throws NullPointerException   if {@code source}, {@code converter},
     *                                {@code converter.getOptions()} or the
     *                                {@code ZoneId} are {@code null}
     * @throws ClassCastException     if {@code source} is not a {@link Timestamp}
     */
    public static String toString(Object source, Converter converter) {
        // ----- argument validation -------------------------------------------------
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("converter options are null");
        }
        ZoneId zone = options.getZoneId();
        if (zone == null) {
            throw new NullPointerException("zoneId is null");
        }
        if (!(source instanceof Timestamp)) {
            throw new ClassCastException("source is not a java.sql.Timestamp");
        }
        // ----- conversion ---------------------------------------------------------
        Timestamp ts = (Timestamp) source;
        Instant instant = ts.toInstant();
        int nanos = ts.getNanos();
        // ----- formatter selection ------------------------------------------------
        DateTimeFormatter formatter;
        if (nanos == 0) {
            // No fractional part – use the built‑in ISO_INSTANT which prints a trailing 'Z'
            formatter = DateTimeFormatter.ISO_INSTANT;
            return formatter.format(instant);
        } else if (nanos % 1_000_000 == 0) {
            // Millisecond precision (exactly three fraction digits)
            formatter = new DateTimeFormatterBuilder().appendPattern("yyyy-MM-dd'T'HH:mm:ss").appendFraction(ChronoField.MILLI_OF_SECOND, 3, 3, true).appendOffsetId().toFormatter().withZone(zone);
        } else {
            // Full nanosecond precision (exactly nine fraction digits)
            formatter = new DateTimeFormatterBuilder().appendPattern("yyyy-MM-dd'T'HH:mm:ss").appendFraction(ChronoField.NANO_OF_SECOND, 9, 9, true).appendOffsetId().toFormatter().withZone(zone);
        }
        // ----- produce final string ------------------------------------------------
        return formatter.format(instant);
    }

    /* --------------------------------------------------------------
     *  Error handling – null converter argument
     * -------------------------------------------------------------- */
    @Test
    void toString_NullConverter_ThrowsNullPointerException() {
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-01T12:00:00Z"));
        assertThrows(NullPointerException.class, () -> TimestampConversions.toString(ts, null));
    }
}
