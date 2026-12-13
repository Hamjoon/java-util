package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class Converter_convert_3_SDTest {

    @Test
    public void testConvert() {
        // Create a Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // 1. Convert a numeric String to Integer
        Integer intResult = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. Convert an Integer to its String representation
        String strResult = converter.convert(456, String.class);
        assertEquals("456", strResult);

        // 3. Verify null handling – converting null to a reference type returns null
        String nullResult = converter.convert(null, String.class);
        assertNull(nullResult);

        // 4. Convert a String array to a List – the generic type is erased, so we test contents
        String[] sourceArray = {"alpha", "beta", "gamma"};
        List<?> listResult = converter.convert(sourceArray, List.class);
        assertThat(listResult, Matchers.contains("alpha", "beta", "gamma"));
    }
}
