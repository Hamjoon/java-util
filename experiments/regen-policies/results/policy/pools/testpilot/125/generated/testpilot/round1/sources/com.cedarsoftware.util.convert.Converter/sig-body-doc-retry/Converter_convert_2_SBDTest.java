package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;

/**
 * Tests for {@link Converter#convert(Object, Class)}.
 */
public class Converter_convert_2_SBDTest {

    @Test
    public void testConvert() {
        // 1. Create a fresh converter instance with default options
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // 2. Simple built‑in conversion: String -> Integer
        Integer intResult = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 3. Null handling for primitive target types: null -> int should yield 0
        int primitiveInt = converter.convert(null, int.class);
        assertEquals(0, primitiveInt);

        // 4. Register a custom conversion and verify it overrides the default
        //    The custom converter simply returns the constant 999 for any String source.
        converter.addConversion(
                String.class,
                Integer.class,
                (String from, Converter conv, Class<Integer> toType) -> Integer.valueOf(999)
        );
        Integer customResult = converter.convert("any string", Integer.class);
        assertEquals(Integer.valueOf(999), customResult);

        // 5. Verify that an unsupported conversion throws IllegalArgumentException
        try {
            converter.convert(new Object(), LocalDate.class);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
