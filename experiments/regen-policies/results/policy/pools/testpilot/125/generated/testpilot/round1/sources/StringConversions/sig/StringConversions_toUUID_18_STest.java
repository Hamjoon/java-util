package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toUUID_18_STest {

    @Test
    public void testToUUID() {
        // -------------------------------------------------
        // 1. Convert a valid UUID string – should succeed
        // -------------------------------------------------
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID expected = UUID.fromString(uuidString);
        Converter mockConverter = Mockito.mock(Converter.class);

        UUID actual = StringConversions.toUUID(uuidString, mockConverter);
        assertEquals("String representation should be converted to the correct UUID", expected, actual);

        // The converter must not be consulted for a plain String input
        Mockito.verifyNoInteractions(mockConverter);

        // -------------------------------------------------
        // 2. Null input – should return null
        // -------------------------------------------------
        assertNull("Null input must yield null", StringConversions.toUUID(null, mockConverter));

        // -------------------------------------------------
        // 3. Input already a UUID – should be returned unchanged
        // -------------------------------------------------
        UUID alreadyUuid = UUID.randomUUID();
        UUID returned = StringConversions.toUUID(alreadyUuid, mockConverter);
        assertSame("When the input is already a UUID the same instance should be returned", alreadyUuid, returned);

        // -------------------------------------------------
        // 4. Invalid UUID string – must throw IllegalArgumentException
        // -------------------------------------------------
        try {
            StringConversions.toUUID("not-a-valid-uuid", mockConverter);
            fail("Expected IllegalArgumentException for an invalid UUID string");
        } catch (IllegalArgumentException expectedException) {
            // expected path – nothing to do
        }
    }
}
