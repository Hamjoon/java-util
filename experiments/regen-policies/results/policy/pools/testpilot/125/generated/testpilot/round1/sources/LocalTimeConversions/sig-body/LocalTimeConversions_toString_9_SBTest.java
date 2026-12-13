package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toString_9_SBTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789); // 13:45:30.123456789

        // Act
        String formatted = LocalTimeConversions.toString(time, mockConverter);

        // Assert – correct ISO‑8601 formatting
        assertEquals("13:45:30.123456789", formatted);

        // Additional check: passing null should result in a NullPointerException
        try {
            LocalTimeConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when converting null LocalTime");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
