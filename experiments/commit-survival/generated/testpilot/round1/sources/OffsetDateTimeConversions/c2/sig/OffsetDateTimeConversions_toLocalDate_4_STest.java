package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toLocalDate_4_STest {

    @Test
    public void testToLocalDate() {
        // Mock a Converter – it will only be used for an unknown type.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        LocalDate fallback = LocalDate.of(2000, 1, 1);
        Mockito.when(mockConverter.convert(unknown, LocalDate.class)).thenReturn(fallback);

        // 1. Unknown type – should delegate to the converter.
        assertEquals(fallback, OffsetDateTimeConversions.toLocalDate(unknown, mockConverter));

        // 2. OffsetDateTime → LocalDate
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 10, 30, 0, 0, ZoneOffset.UTC);
        assertEquals(LocalDate.of(2023, 5, 17), OffsetDateTimeConversions.toLocalDate(odt, mockConverter));

        // 3. ISO‑8601 String → LocalDate
        assertEquals(LocalDate.of(2023, 5, 17), OffsetDateTimeConversions.toLocalDate("2023-05-17", mockConverter));

        // 4. java.util.Date → LocalDate
        Date date = Date.from(odt.toInstant());
        assertEquals(LocalDate.of(2023, 5, 17), OffsetDateTimeConversions.toLocalDate(date, mockConverter));

        // 5. Map with year/month/day entries → LocalDate
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("year", 2023);
        map.put("month", 5);
        map.put("day", 17);
        assertEquals(LocalDate.of(2023, 5, 17), OffsetDateTimeConversions.toLocalDate(map, mockConverter));

        // 6. Null input → null result
        assertNull(OffsetDateTimeConversions.toLocalDate(null, mockConverter));
    }
}
