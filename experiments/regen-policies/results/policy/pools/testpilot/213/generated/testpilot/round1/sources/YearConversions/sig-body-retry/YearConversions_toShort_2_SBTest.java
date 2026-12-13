package com.cedarsoftware.util.convert;

import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Simple Year conversion
        assertEquals((short) 2021, YearConversions.toShort(Year.of(2021), null));

        // String that can be parsed as a Year
        assertEquals((short) 1999, YearConversions.toShort(Year.parse("1999"), null));

        // Negative year conversion
        assertEquals((short) -123, YearConversions.toShort(Year.of(-123), null));

        // Value that exceeds the range of a short – should wrap according to Java casting rules
        // 40000 = 0x9C40, as a short this becomes 0x9C40 - 0x10000 = -25536
        assertEquals((short) -25536, YearConversions.toShort(Year.of(40000), null));

        // Null input should be treated as zero (the implementation of toInt returns 0 for null)
        assertEquals((short) 0, YearConversions.toShort(null, null));
    }
}
