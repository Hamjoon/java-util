package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

/**
 * Fixed test for {@link InstantConversions#toOffsetDateTime(Instant, Converter)}.
 * <p>
 * The original test failed because the {@code Options} class could not be found.
 * A minimal {@code Options} interface is provided locally (package‑private) so that
 * the test can compile and run against the current version of the library.
 */
public class InstantConversions_toOffsetDateTime_3_SBTest {

    /** Minimal replacement for the missing library class. */
    interface Options {
        TimeZone getTimeZone();
    }

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known instant and a converter that supplies a fixed GMT+02:00 time zone
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(tz);

        // Act: invoke the method under test
        OffsetDateTime result = InstantConversions.toOffsetDateTime(instant, converter);

        // Assert: the result should have the same instant and a +02:00 offset
        assertNotNull(result);
        assertEquals(instant, result.toInstant());
        assertEquals(ZoneOffset.ofHours(2), result.getOffset());

        // Verify interaction with the mocked converter
        Mockito.verify(converter).getOptions();
        Mockito.verify(options).getTimeZone();
    }
}
