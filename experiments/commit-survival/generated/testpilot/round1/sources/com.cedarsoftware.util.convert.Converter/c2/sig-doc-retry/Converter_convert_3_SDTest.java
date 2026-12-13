package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Date;
import java.text.SimpleDateFormat;

/**
 * Tests for {@link Converter#convert(Object, Class)} covering a variety of
 * source/target type combinations.
 */
public class Converter_convert_3_SDTest {

    @Test
    public void testConvert() throws Exception {
        // The Converter class requires a ConverterOptions instance; use the default options.
        Converter converter = new Converter(new ConverterOptions());

        // 1. String → Long
        Long fromString = converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), fromString);

        // 2. Double → int (primitive)
        int fromDouble = converter.convert(45.0, int.class);
        assertEquals(45, fromDouble);

        // 3. Boolean → short (primitive) – true should become 1
        short fromTrue = converter.convert(true, short.class);
        assertEquals((short) 1, fromTrue);

        // 4. Boolean → short (primitive) – false should become 0
        short fromFalse = converter.convert(false, short.class);
        assertEquals((short) 0, fromFalse);

        // 5. Map containing "_v" → double (primitive)
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "75.0");
        double fromMap = converter.convert(map, double.class);
        assertEquals(75.0, fromMap, 0.000001);

        // 6. Date → String (default format used by Converter is ISO‑8601)
        Date now = new Date(0L); // epoch
        String dateString = converter.convert(now, String.class);
        // The exact format may vary; we verify that parsing the result yields the same epoch.
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        iso.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        Date parsed = iso.parse(dateString);
        assertEquals(now, parsed);
    }
}
