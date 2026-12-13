package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/* NOTE: The original test passed `null` as the `Converter` argument for the
 * LocalDate conversion.  The implementation of `LocalDateConversions.toOffsetDateTime`
 * unconditionally calls `converter.getOptions()`, which caused a
 * NullPointerException.  The fix is to always supply a (mock) `Converter`
 * instance and stub its `getOptions()` method so that the conversion logic can
 * execute without NPEs.
 */
public class LocalDateConversions_toOffsetDateTime_5_STest {

    @Test
    public void testToOffsetDateTime() {
        // --------------------------------------------------------------------
        // 1. Direct conversion from a LocalDate – should become start‑of‑day at UTC.
        // --------------------------------------------------------------------
        // Create a mock Converter that safely returns a mock Options object.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        LocalDate localDate = LocalDate.of(2020, 5, 15);
        OffsetDateTime expectedFromLocalDate = OffsetDateTime.of(2020, 5, 15,
                0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime actualFromLocalDate = LocalDateConversions.toOffsetDateTime(localDate, mockConverter);
        assertEquals("LocalDate should be converted to OffsetDateTime at start of day UTC",
                expectedFromLocalDate, actualFromLocalDate);

        // --------------------------------------------------------------------
        // 2. When the source object is not a type the method knows about,
        //    it must delegate to the supplied Converter.
        // --------------------------------------------------------------------
        Object unknown = new Object();
        OffsetDateTime expectedFromConverter = OffsetDateTime.now();
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(OffsetDateTime.class)))
                .thenReturn(expectedFromConverter);

        OffsetDateTime actualFromConverter = LocalDateConversions.toOffsetDateTime(unknown, mockConverter);
        assertSame("Result should be the exact instance returned by the mock Converter",
                expectedFromConverter, actualFromConverter);
        Mockito.verify(mockConverter).convert(unknown, OffsetDateTime.class);

        // --------------------------------------------------------------------
        // 3. Null source should result in null output (no conversion attempted).
        // --------------------------------------------------------------------
        assertNull("Null input should produce null output",
                LocalDateConversions.toOffsetDateTime(null, mockConverter));
    }
}
