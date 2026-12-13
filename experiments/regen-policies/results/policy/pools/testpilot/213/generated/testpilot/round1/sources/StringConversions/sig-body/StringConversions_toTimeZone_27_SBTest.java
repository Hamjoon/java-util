package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.TimeZone;

/**
 * Tests for {@link StringConversions#toTimeZone(Object, Converter)}.
 */
public class StringConversions_toTimeZone_27_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null input must produce null", StringConversions.toTimeZone(null, mockConverter));

        // 2. Blank (whitespace only) input should be trimmed to null and return null
        assertNull("Blank input must produce null", StringConversions.toTimeZone("   \t\n", mockConverter));

        // 3. Valid time‑zone ID should be resolved correctly
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone resultUtc = StringConversions.toTimeZone("UTC", mockConverter);
        assertNotNull("Valid ID must not return null", resultUtc);
        assertEquals("UTC ID should be resolved correctly", utc.getID(), resultUtc.getID());

        // 4. Valid ID with surrounding whitespace should be trimmed before lookup
        TimeZone resultTrimmed = StringConversions.toTimeZone("  GMT  ", mockConverter);
        TimeZone expectedGmt = TimeZone.getTimeZone("GMT");
        assertNotNull("Trimmed valid ID must not return null", resultTrimmed);
        assertEquals("Whitespace should be trimmed before lookup", expectedGmt.getID(), resultTrimmed.getID());

        // 5. Unknown ID should fall back to GMT (the behaviour of TimeZone.getTimeZone)
        TimeZone resultUnknown = StringConversions.toTimeZone("Invalid/Zone", mockConverter);
        assertNotNull("Unknown ID must still return a TimeZone (fallback to GMT)", resultUnknown);
        assertEquals("Unknown ID should fallback to GMT", "GMT", resultUnknown.getID());

        // 6. Ensure the converter argument is not used (no interactions expected)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
