package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toLocalDateTime(Object, Converter)}.
 */
public class StringConversions_toLocalDateTime_30_STest {

    @Test
    public void testToLocalDateTime() {
        // 1️⃣ Direct LocalDateTime – should be returned unchanged.
        LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 12, 34, 56);
        assertSame("When the source is already a LocalDateTime it must be returned as‑is",
                expected,
                StringConversions.toLocalDateTime(expected, null));

        // 2️⃣ java.util.Date – must be converted using the system default zone.
        Date date = Date.from(expected.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime fromDate = StringConversions.toLocalDateTime(date, null);
        assertEquals("Date should be converted to the same LocalDateTime", expected, fromDate);

        // 3️⃣ ISO‑8601 String – should be parsed correctly.
        String isoString = "2023-05-17T12:34:56";
        LocalDateTime fromString = StringConversions.toLocalDateTime(isoString, null);
        assertEquals("ISO‑8601 string should be parsed to the expected LocalDateTime", expected, fromString);

        // 4️⃣ Unsupported type – the supplied Converter must be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(12345), Mockito.eq(LocalDateTime.class)))
               .thenReturn(expected);

        LocalDateTime fromUnsupported = StringConversions.toLocalDateTime(12345, mockConverter);
        assertEquals("When the type is unsupported the Converter should supply the result",
                     expected, fromUnsupported);
        Mockito.verify(mockConverter).convert(12345, LocalDateTime.class);
    }
}
