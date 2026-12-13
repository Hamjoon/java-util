package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a known instant (2020‑01‑01T00:00:00Z)
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();

        // Use a real Converter instance (the default implementation can handle the conversion
        // required by OffsetDateTimeConversions). No mocking is needed because the method
        // under test does not rely on external interactions that we need to verify.
        Converter converter = new Converter();

        // Act – invoke the method under test.
        Date result = OffsetDateTimeConversions.toDate(odt, converter);

        // Assert – the Date should represent the same instant as the original OffsetDateTime.
        assertNotNull("Resulting Date must not be null", result);
        assertEquals("Date epoch milliseconds should match the OffsetDateTime instant",
                     expectedMillis, result.getTime());
    }
}
