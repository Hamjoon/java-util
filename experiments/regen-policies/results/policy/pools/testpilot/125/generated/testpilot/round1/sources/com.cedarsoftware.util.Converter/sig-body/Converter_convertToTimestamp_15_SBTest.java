package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Date;

public class Converter_convertToTimestamp_15_SBTest {

    @Test
    public void testConvertToTimestamp() {
        // 1. Convert from java.util.Date
        Date date = new Date(1622548800123L); // 2021-06-01 12:00:00.123 UTC
        Timestamp tsFromDate = Converter.convertToTimestamp(date);
        assertEquals(new Timestamp(date.getTime()), tsFromDate);

        // 2. Convert from Long (epoch milliseconds)
        Long epoch = 1622548800123L;
        Timestamp tsFromLong = Converter.convertToTimestamp(epoch);
        assertEquals(new Timestamp(epoch), tsFromLong);

        // 3. Convert from String in the format accepted by Timestamp.valueOf
        String str = "2021-06-01 12:00:00.123";
        Timestamp tsFromString = Converter.convertToTimestamp(str);
        Timestamp expected = Timestamp.valueOf(str);
        assertEquals(expected, tsFromString);

        // 4. Convert from null should return null
        assertNull(Converter.convertToTimestamp(null));
    }
}
