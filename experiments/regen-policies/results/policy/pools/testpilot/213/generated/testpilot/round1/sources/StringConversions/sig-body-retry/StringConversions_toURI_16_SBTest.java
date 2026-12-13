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
import java.net.URI;

/**
 * Tests for {@link StringConversions#toURI(Object, Converter)}.
 */
public class StringConversions_toURI_16_SBTest {

    @Test
    public void testToURI() {
        // Converter is not used by the implementation, so we can safely pass null.
        com.cedarsoftware.util.convert.Converter dummyConverter = null;

        // 1. Normal, non‑empty URI string should be converted correctly.
        String uriString = "http://example.com:8080/path/to/resource?query=123#fragment";
        URI expected = URI.create(uriString);
        URI actual = StringConversions.toURI(uriString, dummyConverter);
        assertEquals("Non‑empty string should be converted to the correct URI", expected, actual);

        // 2. Empty string should result in null.
        String empty = "";
        assertNull("Empty string should return null", StringConversions.toURI(empty, dummyConverter));

        // 3. Null input should also result in null (StringUtilities.isEmpty treats null as empty).
        assertNull("Null input should return null", StringConversions.toURI(null, dummyConverter));
    }
}
