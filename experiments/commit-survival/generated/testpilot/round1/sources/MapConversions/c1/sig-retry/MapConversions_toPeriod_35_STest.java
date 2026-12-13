package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.Period;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toPeriod_35_STest {

    @Test
    public void testToPeriod() {
        // The Converter class requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // 1️⃣  Pass a Period instance – the method should return the same object.
        Period original = Period.of(5, 6, 7);
        Period fromPeriod = MapConversions.toPeriod(original, converter);
        assertSame("When a Period is supplied, the same instance should be returned", original, fromPeriod);

        // 2️⃣  Pass an ISO‑8601 period string – the method should parse it.
        String isoString = "P2Y3M4D";
        Period expectedFromString = Period.of(2, 3, 4);
        Period fromString = MapConversions.toPeriod(isoString, converter);
        assertEquals("ISO‑8601 string should be parsed to the correct Period", expectedFromString, fromString);

        // 3️⃣  Pass a map with year/month/day entries – the method should build a Period.
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("years", 1);
        map.put("months", 2);
        map.put("days", 3);
        Period expectedFromMap = Period.of(1, 2, 3);
        Period fromMap = MapConversions.toPeriod(map, converter);
        assertEquals("Map with keys 'years','months','days' should be converted to the correct Period",
                     expectedFromMap, fromMap);
    }
}
