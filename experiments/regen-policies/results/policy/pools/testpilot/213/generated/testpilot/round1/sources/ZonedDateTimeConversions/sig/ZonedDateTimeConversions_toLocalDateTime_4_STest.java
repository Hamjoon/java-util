package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // 1️⃣ Direct conversion from a ZonedDateTime instance (no Converter needed)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789, ZoneId.of("UTC"));
        LocalDateTime expected = zdt.toLocalDateTime();

        LocalDateTime actualFromZdt = ZonedDateTimeConversions.toLocalDateTime(zdt, null);
        assertEquals("Conversion from ZonedDateTime should yield its LocalDateTime", expected, actualFromZdt);

        // 2️⃣ Conversion from a String via a mocked Converter
        String stringInput = "2023-05-10T15:30:45.123456789Z[UTC]";
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion contract: String -> ZonedDateTime
        Mockito.when(mockConverter.convert(stringInput, ZonedDateTime.class)).thenReturn(zdt);

        LocalDateTime actualFromString = ZonedDateTimeConversions.toLocalDateTime(stringInput, mockConverter);
        assertEquals("Conversion from String using Converter should yield the same LocalDateTime", expected, actualFromString);
        // Verify that the mock was indeed called as expected
        Mockito.verify(mockConverter).convert(stringInput, ZonedDateTime.class);

        // 3️⃣ Null input should safely return null (no exception)
        assertNull("Null input should result in null output", ZonedDateTimeConversions.toLocalDateTime(null, mockConverter));
    }
}
