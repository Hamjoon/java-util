package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;

public class OffsetDateTimeConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Happy path – a valid OffsetDateTime should be converted to the correct Instant
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        Instant expected = odt.toInstant();

        Instant actual = OffsetDateTimeConversions.toInstant(odt, null);
        assertEquals("The Instant produced from a valid OffsetDateTime is incorrect", expected, actual);

        // Null input should result in a NullPointerException (the method casts then calls toInstant())
        try {
            OffsetDateTimeConversions.toInstant(null, null);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException ignored) {
            // Expected exception
        }

        // Passing an object of the wrong type should result in a ClassCastException
        try {
            OffsetDateTimeConversions.toInstant("not an OffsetDateTime", null);
            fail("Expected ClassCastException when passing an incompatible object type");
        } catch (ClassCastException ignored) {
            // Expected exception
        }
    }
}
