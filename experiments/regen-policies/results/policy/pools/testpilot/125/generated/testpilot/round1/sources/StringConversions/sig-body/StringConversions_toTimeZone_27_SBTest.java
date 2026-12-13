package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import org.mockito.Mockito;

public class StringConversions_toTimeZone_27_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null input must produce null", StringConversions.toTimeZone(null, mockConverter));

        // 2. Blank (whitespace) string should be trimmed to null and return null
        assertNull("Blank string must produce null", StringConversions.toTimeZone("   \t\n", mockConverter));

        // 3. Valid zone ID "UTC"
        TimeZone utc = StringConversions.toTimeZone("UTC", mockConverter);
        assertNotNull("UTC zone must not be null", utc);
        assertEquals("UTC", utc.getID());

        // 4. Valid zone ID with region
        String nyId = "America/New_York";
        TimeZone ny = StringConversions.toTimeZone(nyId, mockConverter);
        assertNotNull("America/New_York zone must not be null", ny);
        assertEquals(nyId, ny.getID());

        // 5. Invalid zone ID should fall back to GMT per TimeZone#getTimeZone contract
        TimeZone unknown = StringConversions.toTimeZone("Invalid/Zone", mockConverter);
        assertNotNull("Result for unknown zone must not be null", unknown);
        assertEquals("GMT", unknown.getID());
    }
}
