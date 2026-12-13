package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toInstant_32_STest {

    @Test
    public void testToInstant() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Convert java.util.Date to Instant
        Date date = new Date(1609459200000L); // 2021-01-01T00:00:00Z
        Instant instantFromDate = MapConversions.toInstant(date, converter);
        assertEquals(Instant.ofEpochMilli(date.getTime()), instantFromDate);

        // 2. Convert ISO‑8601 String to Instant
        String iso = "2021-01-01T00:00:00Z";
        Instant instantFromString = MapConversions.toInstant(iso, converter);
        assertEquals(Instant.parse(iso), instantFromString);

        // 3. Convert LocalDateTime (treated as UTC) to Instant
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 0, 0);
        Instant instantFromLdt = MapConversions.toInstant(ldt, converter);
        assertEquals(ldt.toInstant(ZoneOffset.UTC), instantFromLdt);

        // 4. Null input should return null
        assertNull(MapConversions.toInstant(null, converter));
    }
}
