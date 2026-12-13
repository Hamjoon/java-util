package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // A minimal Converter implementation that can turn a String into an Integer.
        Converter converter = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object from, Class<T> to) {
                if (from instanceof String && to == Integer.class) {
                    return (T) Integer.valueOf((String) from);
                }
                // For any other conversion request, return null (YearConversions will fall back to its own logic)
                return null;
            }
        };

        // Direct numeric conversion – no need for the Converter.
        assertEquals((short) 2021, YearConversions.toShort(2021, converter));
        assertEquals((short) -32768, YearConversions.toShort(Short.MIN_VALUE, converter));
        assertEquals((short) 0, YearConversions.toShort(0, converter));

        // String conversion – the Converter should be invoked to parse the String.
        assertEquals((short) 1999, YearConversions.toShort("1999", converter));
        assertEquals((short) -123, YearConversions.toShort("-123", converter));

        // Null handling – YearConversions treats null as 0 (as per its internal toInt implementation).
        assertEquals((short) 0, YearConversions.toShort(null, converter));
    }
}
