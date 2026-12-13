package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.OffsetTime;

import static org.junit.Assert.*;

public class StringConversions_toOffsetTime_37_STest {

    @Test
    public void testToOffsetTime() {
        // The library now requires a ConverterOptions instance when constructing a Converter.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // 1️⃣ Convert an ISO‑8601 offset‑time string.
        String isoString = "12:34:56+02:00";
        OffsetTime expected = OffsetTime.parse(isoString);
        OffsetTime fromString = StringConversions.toOffsetTime(isoString, converter);
        assertEquals("String should be parsed to the correct OffsetTime", expected, fromString);

        // 2️⃣ Pass an already‑converted OffsetTime – the method should return the same instance.
        OffsetTime now = OffsetTime.now();
        OffsetTime fromOffsetTime = StringConversions.toOffsetTime(now, converter);
        assertSame("When the source is already an OffsetTime it must be returned unchanged", now, fromOffsetTime);

        // 3️⃣ Null input should yield null (no NPE).
        assertNull("Null input must produce null output", StringConversions.toOffsetTime(null, converter));
    }
}
