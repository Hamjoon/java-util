package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toTimeZone(Object, Converter)}.
 */
public class StringConversions_toTimeZone_27_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange – a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should yield null
        assertNull("Null source must return null", StringConversions.toTimeZone(null, mockConverter));

        // 2. Blank string (after trim) should also yield null
        assertNull("Blank source must return null", StringConversions.toTimeZone("   \t\n", mockConverter));

        // 3. Valid time‑zone ID – should return the corresponding TimeZone
        TimeZone utc = StringConversions.toTimeZone("UTC", mockConverter);
        assertNotNull("Valid ID must return a TimeZone", utc);
        assertEquals("UTC", utc.getID());

        // 4. Another valid ID with surrounding whitespace – trim must be applied
        TimeZone pst = StringConversions.toTimeZone("  America/Los_Angeles  ", mockConverter);
        assertNotNull(pst);
        assertEquals("America/Los_Angeles", pst.getID());

        // 5. Unknown ID – Java's TimeZone returns GMT for unknown IDs
        TimeZone unknown = StringConversions.toTimeZone("XYZ_NOT_A_TZ", mockConverter);
        assertNotNull("Unknown ID must still return a TimeZone (GMT)", unknown);
        assertEquals("GMT", unknown.getID());

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
