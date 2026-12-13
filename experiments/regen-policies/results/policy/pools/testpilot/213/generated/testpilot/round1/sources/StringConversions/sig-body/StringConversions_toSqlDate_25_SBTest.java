package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.sql.Date;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toSqlDate(Object, Converter)}.
 */
public class StringConversions_toSqlDate_25_SBTest {

    @Test
    public void testToSqlDate() {
        // ----- Simple ISO date (yyyy‑MM‑dd) -----
        Converter simpleConv = mockConverter(ZoneId.of("UTC"));
        Date simpleResult = StringConversions.toSqlDate("2023-08-15", simpleConv);
        assertEquals(Date.valueOf("2023-08-15"), simpleResult);

        // ----- ISO‑8601 with trailing Z, converted to a different zone (Asia/Tokyo) -----
        // 2023‑08‑15T23:30:00Z is 2023‑08‑16 08:30:00+09:00 in Tokyo, so the local date becomes 2023‑08‑16.
        Converter tokyoConv = mockConverter(ZoneId.of("Asia/Tokyo"));
        Date isoZResult = StringConversions.toSqlDate("2023-08-15T23:30:00Z", tokyoConv);
        assertEquals(Date.valueOf("2023-08-16"), isoZResult);

        // ----- ISO‑8601 without Z (has offset), using UTC zone -----
        // 2023‑08‑15T12:00:00+02:00 => instant 2023‑08‑15T10:00:00Z, date in UTC is 2023‑08‑15.
        Converter utcConv = mockConverter(ZoneId.of("UTC"));
        Date isoOffsetResult = StringConversions.toSqlDate("2023-08-15T12:00:00+02:00", utcConv);
        assertEquals(Date.valueOf("2023-08-15"), isoOffsetResult);

        // ----- Unparseable string – should return null -----
        Date nullResult = StringConversions.toSqlDate("not a date", utcConv);
        assertNull(nullResult);
    }

    /**
     * Creates a Mockito mock of {@link Converter} whose {@code getOptions().getZoneId()}
     * returns the supplied {@link ZoneId}.
     *
     * @param zone the zone to be returned by the mock
     * @return a mocked {@code Converter}
     */
    private static Converter mockConverter(ZoneId zone) {
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zone);
        return converter;
    }
}
