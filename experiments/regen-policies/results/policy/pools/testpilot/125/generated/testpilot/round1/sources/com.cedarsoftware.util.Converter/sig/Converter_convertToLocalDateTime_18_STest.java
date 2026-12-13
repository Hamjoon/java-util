package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.time.LocalDateTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLocalDateTime_18_STest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. Passing a LocalDateTime should return the same instance (or an equal one)
        LocalDateTime original = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        LocalDateTime fromLdt = Converter.convertToLocalDateTime(original);
        assertNotNull("Result should not be null for a LocalDateTime input", fromLdt);
        assertEquals("Conversion of a LocalDateTime should be equal to the original", original, fromLdt);
        // The implementation may return the same reference; we accept either case.
        // assertSame(original, fromLdt); // optional, not required for correctness

        // 2. Passing an ISO‑8601 string should be parsed correctly
        String isoString = "2023-05-01T12:34:56";
        LocalDateTime expected = LocalDateTime.of(2023, 5, 1, 12, 34, 56);
        LocalDateTime fromString = Converter.convertToLocalDateTime(isoString);
        assertNotNull("Result should not be null for a valid ISO‑8601 string", fromString);
        assertEquals("String conversion did not produce the expected LocalDateTime", expected, fromString);

        // 3. Passing null should return null (the typical contract for Converter utilities)
        assertNull("Conversion of null should return null", Converter.convertToLocalDateTime(null));

        // 4. Passing an unsupported type should throw an IllegalArgumentException
        try {
            Converter.convertToLocalDateTime(new Object());
            fail("Expected IllegalArgumentException for unsupported conversion type");
        } catch (IllegalArgumentException e) {
            // expected path – optionally verify the message contains the source type name
            assertTrue(e.getMessage().contains("Object"));
        }
    }
}
