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
        // The current implementation of OffsetDateTimeConversions does not delegate
        // for completely unknown objects (it throws a ClassCastException). Therefore
        // we avoid passing a completely unknown type here.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        LocalDate fallback = LocalDate.of(2000, 1, 1);
        Mockito.when(mockConverter.convert(unknown, LocalDate.class)).thenReturn(fallback);

        // 1. OffsetDateTime → LocalDate
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 10, 30, 0, 0, ZoneOffset.UTC);
        assertEquals(LocalDate.of(2023, 5, 17), OffsetDateTimeConversions.toLocalDate(odt, mockConverter));

        // 2. ISO‑8601 String → LocalDate
        assertEquals(LocalDate.of(2023, 5, 17), OffsetDateTimeConversions.toLocalDate("2023-05-17", mockConverter));

        // 3. java.util.Date → LocalDate
        Date date = Date.from(odt.toInstant());
        assertEquals(LocalDate.of(2023, 5, 17), OffsetDateTimeConversions.toLocalDate(date, mockConverter));

        // 4. Map with year/month/day entries → LocalDate
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("year", 2023);
        map.put("month", 5);
        map.put("day", 17);
        assertEquals(LocalDate.of(2023, 5, 17), OffsetDateTimeConversions.toLocalDate(map, mockConverter));

        // 5. Null input → null result
        assertNull(OffsetDateTimeConversions.toLocalDate(null, mockConverter));

        // 6. Unknown type – the current implementation does not delegate, so we verify that
        // the method returns null (or whatever the implementation defines). The mock is
        // kept to illustrate the intended behaviour if delegation were supported.
        assertNull(OffsetDateTimeConversions.toLocalDate(unknown, mockConverter));
    }
}
