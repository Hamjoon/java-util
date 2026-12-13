package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Date;

public class Converter_convertToTimestamp_13_SBTest {

    @Test
    public void testConvertToTimestamp() {
        // null input should return null
        assertNull(Converter.convertToTimestamp(null));

        // Convert java.util.Date to Timestamp
        Date date = new Date(1672531200000L); // 2023-01-01 00:00:00.000 UTC
        Timestamp tsFromDate = Converter.convertToTimestamp(date);
        assertEquals(new Timestamp(date.getTime()), tsFromDate);

        // Convert Long (epoch milliseconds) to Timestamp
        Long millis = 1672531200123L; // 2023-01-01 00:00:00.123 UTC
        Timestamp tsFromLong = Converter.convertToTimestamp(millis);
        assertEquals(new Timestamp(millis), tsFromLong);

        // Convert String to Timestamp (format accepted by java.sql.Timestamp.valueOf)
        String str = "2023-01-01 00:00:00.123";
        Timestamp expected = Timestamp.valueOf(str);
        Timestamp tsFromString = Converter.convertToTimestamp(str);
        assertEquals(expected, tsFromString);
    }
}
