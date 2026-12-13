package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalTime;

public class LocalTimeConversions_toString_9_STest {

    @Test
    public void testToString() {
        // Test conversion of a LocalTime instance to its ISO‑8601 string representation
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        String timeString = LocalTimeConversions.toString(time, (Converter) null);
        assertEquals("13:45:30.123456789", timeString);

        // Test that an unsupported type returns null (the method should gracefully handle it)
        String unsupported = LocalTimeConversions.toString(Integer.valueOf(5), (Converter) null);
        assertNull(unsupported);
    }
}
