package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_8_SBDTest {

    @Test
    public void testConvert2String() {
        // 1. Null input should return an empty string
        assertEquals("null input should return empty string", "", Converter.convert2String(null));

        // 2. Default conversion of an Integer
        Integer intVal = 42;
        assertEquals("Integer conversion to string", "42", Converter.convert2String(intVal));

        // 3. Default conversion of a Boolean
        Boolean boolVal = Boolean.TRUE;
        assertEquals("Boolean conversion to string", "true", Converter.convert2String(boolVal));

        // 4. Default conversion of a Double
        Double doubleVal = 3.14;
        assertEquals("Double conversion to string", "3.14", Converter.convert2String(doubleVal));
    }
}
