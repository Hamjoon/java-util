package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class YearConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Use a default Converter instance (the library already knows how to convert a String to an Integer).
        Converter converter = new Converter(new ConverterOptions());

        // Direct numeric conversion – no need for the Converter.
        assertEquals((short) 2021, YearConversions.toShort(2021, converter));
        assertEquals((short) -32768, YearConversions.toShort(Short.MIN_VALUE, converter));
        assertEquals((short) 0, YearConversions.toShort(0, converter));

        // String conversion – the Converter should parse the String.
        assertEquals((short) 1999, YearConversions.toShort("1999", converter));
        assertEquals((short) -123, YearConversions.toShort("-123", converter));

        // Null handling – YearConversions treats null as 0 (as per its internal toInt implementation).
        assertEquals((short) 0, YearConversions.toShort(null, converter));
    }
}
