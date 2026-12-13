package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ZoneOffsetConversions#toZoneId(Object, Converter)}.
 */
public class ZoneOffsetConversions_toZoneId_2_STest {

    @Test
    public void testToZoneId() {
        // Arrange – a mock Converter (not used for the simple cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert a ZoneOffset directly to a ZoneId
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30);               // +05:30
        // The conversion returns the ZoneOffset itself (which implements ZoneId)
        ZoneId expectedFromOffset = offset;
        ZoneId actualFromOffset = ZoneOffsetConversions.toZoneId(offset, mockConverter);
        assertEquals("ZoneOffset should be returned as a ZoneId (its own representation)", expectedFromOffset, actualFromOffset);

        // 2️⃣ Convert a String representation of an offset to a ZoneId
        String offsetString = "+02:00";
        ZoneId expectedFromString = ZoneId.of(offsetString);               // parses to a ZoneOffset which is a ZoneId
        ZoneId actualFromString = ZoneOffsetConversions.toZoneId(offsetString, mockConverter);
        assertEquals("String offset should be parsed to the same ZoneId", expectedFromString, actualFromString);
    }
}
