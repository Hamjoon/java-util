package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Collections;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ZonedDateTimeConversions#toLocalDateTime(Object, Converter)}.
 *
 * <p>The original test passed {@code null} as the {@code Converter} argument for the
 * direct {@code ZonedDateTime} conversion.  The implementation of
 * {@code toLocalDateTime} unconditionally accesses {@code converter.getOptions()},
 * which caused a {@link NullPointerException}.  The fix supplies a non‑null mock
 * {@code Converter} for every invocation and stubs {@code getOptions()} to return an
 * empty map (the method does not rely on the actual options for these test cases).</p>
 */
public class ZonedDateTimeConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // --------------------------------------------------------------------
        // Common mock Converter – used for all calls to avoid NPEs.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The implementation under test only queries getOptions(); returning an empty map is sufficient.
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // --------------------------------------------------------------------
        // 1️⃣ Direct conversion from a ZonedDateTime instance (no conversion needed)
        // --------------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789, ZoneId.of("UTC"));
        LocalDateTime expected = zdt.toLocalDateTime();

        // Pass the mock converter (even though it is not used for this path)
        LocalDateTime actualFromZdt = ZonedDateTimeConversions.toLocalDateTime(zdt, mockConverter);
        assertEquals("Conversion from ZonedDateTime should yield its LocalDateTime",
                     expected, actualFromZdt);

        // --------------------------------------------------------------------
        // 2️⃣ Conversion from a String via a mocked Converter
        // --------------------------------------------------------------------
        String stringInput = "2023-05-10T15:30:45.123456789Z[UTC]";
        // Define the conversion contract: String -> ZonedDateTime
        Mockito.when(mockConverter.convert(stringInput, ZonedDateTime.class)).thenReturn(zdt);

        LocalDateTime actualFromString = ZonedDateTimeConversions.toLocalDateTime(stringInput, mockConverter);
        assertEquals("Conversion from String using Converter should yield the same LocalDateTime",
                     expected, actualFromString);
        // Verify that the mock was indeed called as expected
        Mockito.verify(mockConverter).convert(stringInput, ZonedDateTime.class);

        // --------------------------------------------------------------------
        // 3️⃣ Null input should safely return null (no exception)
        // --------------------------------------------------------------------
        assertNull("Null input should result in null output",
                   ZonedDateTimeConversions.toLocalDateTime(null, mockConverter));
    }
}
