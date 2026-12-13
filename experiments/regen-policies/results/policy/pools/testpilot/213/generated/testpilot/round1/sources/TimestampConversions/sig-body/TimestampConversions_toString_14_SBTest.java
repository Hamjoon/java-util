package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;

public class TimestampConversions_toString_14_SBTest {

    @Test
    public void testToString() {
        // Millisecond precision (nanos divisible by 1_000_000)
        Timestamp msTimestamp = Timestamp.valueOf("2023-01-02 03:04:05.123");
        String msResult = TimestampConversions.toString(msTimestamp, null);
        assertEquals("2023-01-02T03:04:05.123Z", msResult);

        // Nanosecond precision (nanos NOT divisible by 1_000_000)
        Timestamp nsTimestamp = Timestamp.valueOf("2023-01-02 03:04:05.123456789");
        String nsResult = TimestampConversions.toString(nsTimestamp, null);
        assertEquals("2023-01-02T03:04:05.123456789Z", nsResult);
    }
}
