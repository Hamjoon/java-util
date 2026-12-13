package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toLocalDate_24_STest {

    @Test
    public void testToLocalDate() {
        // 1. Null input should return null (converter is irrelevant)
        assertNull(MapConversions.toLocalDate(null, null));

        // 2. When the input is already a LocalDate it should be returned unchanged
        LocalDate direct = LocalDate.of(2021, 5, 10);
        assertSame(direct, MapConversions.toLocalDate(direct, null));

        // 3. java.util.Date should be converted to the same LocalDate (date part only)
        Date utilDate = Date.from(direct.atStartOfDay(ZoneId.systemDefault()).toInstant());
        LocalDate fromDate = MapConversions.toLocalDate(utilDate, null);
        assertEquals(direct, fromDate);

        // 4. A String representation should be delegated to the provided Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2022-12-31";
        LocalDate expected = LocalDate.of(2022, 12, 31);
        Mockito.when(mockConverter.convert(dateString, LocalDate.class)).thenReturn(expected);

        LocalDate fromString = MapConversions.toLocalDate(dateString, mockConverter);
        assertEquals(expected, fromString);
        Mockito.verify(mockConverter).convert(dateString, LocalDate.class);
    }
}
