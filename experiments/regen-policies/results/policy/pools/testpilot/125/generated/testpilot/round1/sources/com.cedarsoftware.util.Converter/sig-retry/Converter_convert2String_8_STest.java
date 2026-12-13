package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Converter#convert2String(Object)}.
 */
public class Converter_convert2String_8_STest {

    /** Simple POJO used for conversion testing. */
    public static class Sample {
        private final String name;
        private final int id;

        public Sample(String name, int id) {
            this.name = name;
            this.id = id;
        }

        @Override
        public String toString() {
            return "Sample{name='" + name + "', id=" + id + '}';
        }
    }

    @Test
    public void testConvert2String() {
        // A collection of diverse objects to exercise the conversion logic.
        Object[] samples = new Object[] {
                null,
                42,
                "hello world",
                true,
                new int[]{1, 2, 3},
                new String[]{"a", "b", "c"},
                Arrays.asList(10, 20, 30),
                Collections.singletonMap("key", "value"),
                new Sample("demo", 7)
        };

        for (Object sample : samples) {
            // Use the generic Convert utility to obtain the expected String representation.
            String expected = Convert.convert(sample, String.class);
            // Use the specific Converter implementation under test.
            String actual   = Converter.convert2String(sample);
            assertEquals("convert2String mismatch for instance: " + sample, expected, actual);
        }
    }
}
