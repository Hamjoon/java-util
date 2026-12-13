package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link InstantConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because the mocked
 * {@link Converter} did not return a {@link ConverterOptions} instance (its
 * {@code getOptions()} method returned {@code null}).  The conversion logic
 * accesses {@code converter.getOptions().getZoneId()}, so we must provide a
 * non‑null {@code ConverterOptions} that supplies a {@link ZoneId}.
 *
 * This version creates a mock {@code ConverterOptions}, stubs its {@code getZoneId()}
 * method to return the system default zone, and then stubs the mock {@code Converter}
 * to return that options object.  With this setup the conversion methods work
 * correctly for all supported input types.
 */
public class InstantConversions_toLocalDateTime_13_STest {

    @Test
    public void testToLocalDateTime() {
        // ----- Arrange -------------------------------------------------------
        // Mock Converter and its options so that getZoneId() is available.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // A deterministic instant for reproducible expectations.
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        LocalDateTime expectedFromInstant = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

        // ----- Act & Assert for Instant input --------------------------------
        LocalDateTime resultFromInstant = InstantConversions.toLocalDateTime(instant, mockConverter);
        assertEquals("Instant should be converted to correct LocalDateTime",
                     expectedFromInstant, resultFromInstant);

        // ----- Act & Assert for java.util.Date input -------------------------
        Date date = Date.from(instant);
        LocalDateTime resultFromDate = InstantConversions.toLocalDateTime(date, mockConverter);
        assertEquals("Date should be converted to correct LocalDateTime",
                     expectedFromInstant, resultFromDate);

        // ----- Act & Assert for LocalDateTime input (unchanged) ---------------
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime resultFromLdt = InstantConversions.toLocalDateTime(now, mockConverter);
        assertSame("LocalDateTime input should be returned unchanged", now, resultFromLdt);

        // ----- Act & Assert for null input (returns null) --------------------
        LocalDateTime resultFromNull = InstantConversions.toLocalDateTime(null, mockConverter);
        assertNull("Null input should return null", resultFromNull);
    }
}
