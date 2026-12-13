package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;

/**
 * Tests for {@link OffsetDateTimeConversions#toLong(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // Arrange: a known OffsetDateTime instance (UTC) and a dummy Converter (not used by the method)
        OffsetDateTime odt = OffsetDateTime.parse("2020-01-02T03:04:05.123Z");
        Converter dummyConverter = null; // the conversion does not depend on the Converter for OffsetDateTime

        // Act: invoke the static conversion method
        long actual = OffsetDateTimeConversions.toLong(odt, dummyConverter);

        // Assert: the result must equal the epoch‑millisecond representation of the OffsetDateTime
        long expected = odt.toInstant().toEpochMilli();
        assertEquals("OffsetDateTime should be converted to its epoch‑millisecond value", expected, actual);
    }
}
