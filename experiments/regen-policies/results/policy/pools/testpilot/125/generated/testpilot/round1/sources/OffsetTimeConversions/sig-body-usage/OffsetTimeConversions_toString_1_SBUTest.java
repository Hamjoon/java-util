package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;

public class OffsetTimeConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHoursMinutes(2, 30));

        // Act
        String formatted = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert – correct formatting
        assertEquals("13:45:30+02:30", formatted);

        // Assert – null input should throw NullPointerException
        try {
            OffsetTimeConversions.toString(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Assert – wrong type should throw ClassCastException
        try {
            OffsetTimeConversions.toString("not an OffsetTime", mockConverter);
            fail("Expected ClassCastException for invalid type");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
