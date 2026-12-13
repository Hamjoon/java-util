package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class ZoneIdConversions_toZoneOffset_3_STest {

    @Test
    public void testToZoneOffset() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from a String representation of a ZoneOffset
        String offsetString = "+02:00";
        ZoneOffset expectedFromString = ZoneOffset.of(offsetString);
        ZoneOffset actualFromString = ZoneIdConversions.toZoneOffset(offsetString, mockConverter);
        assertEquals("String should be parsed to the correct ZoneOffset", expectedFromString, actualFromString);

        // 2. Convert from an existing ZoneOffset instance (should be returned unchanged)
        ZoneOffset originalOffset = ZoneOffset.of("-07:00");
        ZoneOffset actualFromOffset = ZoneIdConversions.toZoneOffset(originalOffset, mockConverter);
        assertSame("Passing a ZoneOffset should return the same instance", originalOffset, actualFromOffset);
    }
}
