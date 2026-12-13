package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Date;
import java.time.ZoneId;
import org.mockito.Mockito;

public class NumberConversions_toSqlDate_30_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange – mock the Converter and its Options
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // 1) UTC zone – epoch 0 should map to 1970‑01‑01
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Date utcDate = NumberConversions.toSqlDate(0L, converter);
        assertEquals(Date.valueOf("1970-01-01"), utcDate);

        // 2) America/New_York zone – epoch 0 is 1969‑12‑31 19:00 local, so date part is 1969‑12‑31
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        Date nyDate = NumberConversions.toSqlDate(0L, converter);
        assertEquals(Date.valueOf("1969-12-31"), nyDate);
    }
}
