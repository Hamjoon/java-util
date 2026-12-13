package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

public class Converter_convert2AtomicInteger_36_SBTest {

    @Test
    public void testConvert2AtomicInteger() {
        // Case 1: null input should yield an AtomicInteger with value 0
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertEquals("AtomicInteger value should be 0 when input is null", 0, fromNull.get());

        // Case 2: Integer input should be converted to an AtomicInteger with the same numeric value
        Integer sourceInt = Integer.valueOf(123);
        AtomicInteger fromInteger = Converter.convert2AtomicInteger(sourceInt);
        assertNotNull("Result should not be null for Integer input", fromInteger);
        assertEquals("AtomicInteger value should match the Integer input", sourceInt.intValue(), fromInteger.get());

        // Case 3: A numeric String should also be converted correctly (if supported by the Converter)
        String sourceString = "456";
        AtomicInteger fromString = Converter.convert2AtomicInteger(sourceString);
        assertNotNull("Result should not be null for String input", fromString);
        assertEquals("AtomicInteger value should match the numeric String input", Integer.parseInt(sourceString), fromString.get());
    }
}
