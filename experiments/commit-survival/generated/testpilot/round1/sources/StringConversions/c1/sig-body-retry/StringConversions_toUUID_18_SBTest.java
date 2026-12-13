package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.UUID;

/**
 * Tests for {@link StringConversions#toUUID(Object, Converter)}.
 */
public class StringConversions_toUUID_18_SBTest {

    @Test
    public void testToUUID() {
        // ---- Happy path: valid UUID string ----
        String valid = "123e4567-e89b-12d3-a456-426655440000";
        UUID expected = UUID.fromString(valid);
        UUID actual = StringConversions.toUUID(valid, null);
        assertEquals("The UUID returned should match the expected value", expected, actual);

        // ---- Sad path: invalid UUID string ----
        String invalid = "not-a-uuid";
        try {
            StringConversions.toUUID(invalid, null);
            fail("Expected IllegalArgumentException for an invalid UUID string");
        } catch (IllegalArgumentException e) {
            // Verify the exception message contains the original string
            assertTrue("Exception message should contain the offending string",
                    e.getMessage().contains(invalid));
            // Verify the cause is the original parsing exception
            assertNotNull("Cause of IllegalArgumentException should not be null", e.getCause());
        }

        // ---- Edge case: null input ----
        try {
            StringConversions.toUUID(null, null);
            fail("Expected IllegalArgumentException when input is null");
        } catch (IllegalArgumentException e) {
            // Verify the exception message mentions 'null'
            assertTrue("Exception message should mention null input",
                    e.getMessage().toLowerCase().contains("null"));
        }
    }
}
