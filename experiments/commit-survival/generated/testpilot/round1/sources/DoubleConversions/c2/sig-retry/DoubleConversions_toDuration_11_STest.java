package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;

public class DoubleConversions_toDuration_11_STest {

    @Test
    public void testToDuration() {
        // Double value – fractional part should become nanos
        Double d = 1.5;
        Duration resultFromDouble = DoubleConversions.toDuration(d, null);
        assertEquals(Duration.ofSeconds(1, 500_000_000L), resultFromDouble);

        // String value – parse to Double first (DoubleConversions does not accept raw String)
        String s = "2.75";
        Duration resultFromString = DoubleConversions.toDuration(Double.valueOf(s), null);
        assertEquals(Duration.ofSeconds(2, 750_000_000L), resultFromString);

        // Integer value – should be treated as whole seconds
        Integer i = 3;
        Duration resultFromInteger = DoubleConversions.toDuration(i, null);
        assertEquals(Duration.ofSeconds(3), resultFromInteger);

        // Long value – also whole seconds
        Long l = 4L;
        Duration resultFromLong = DoubleConversions.toDuration(l, null);
        assertEquals(Duration.ofSeconds(4), resultFromLong);
    }
}
