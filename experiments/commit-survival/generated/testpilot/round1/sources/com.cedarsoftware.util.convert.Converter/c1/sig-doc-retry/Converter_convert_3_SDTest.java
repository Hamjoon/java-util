package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link Converter#convert(Object, Class)}.
 */
public class Converter_convert_3_SDTest {

    @Test
    public void testConvert() {
        // Converter requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // 1. String → Long
        Long longResult = converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // 2. Double → int (primitive)
        int intResult = converter.convert(45.7, int.class);
        assertEquals(45, intResult);

        // 3. Map with "_v" key → Double
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "75.0");
        Double doubleResult = converter.convert(map, Double.class);
        assertEquals(Double.valueOf(75.0), doubleResult);

        // 4. Boolean → short (primitive)
        short trueResult = converter.convert(true, short.class);
        short falseResult = converter.convert(false, short.class);
        assertEquals((short) 1, trueResult);
        assertEquals((short) 0, falseResult);
    }
}
