package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.UUID;

/**
 * Tests for {@link StringConversions#toUUID(Object, Converter)}.
 */
public class StringConversions_toUUID_18_SBTest {

    @Test
    public void testToUUID() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Successful conversion -------------------------------------------------
        String validUuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID expectedUuid = UUID.fromString(validUuidString);

        UUID actualUuid = StringConversions.toUUID(validUuidString, mockConverter);
        assertEquals("The UUID returned should match the expected value", expectedUuid, actualUuid);

        // ---- Failure conversion (invalid format) ----------------------------------
        String invalidUuidString = "not-a-uuid";

        try {
            StringConversions.toUUID(invalidUuidString, mockConverter);
            fail("Expected IllegalArgumentException for an invalid UUID string");
        } catch (IllegalArgumentException e) {
            // Verify the exception message contains the original string
            assertThat(e.getMessage(), Matchers.containsString("Unable to convert '" + invalidUuidString + "' to UUID"));
            // The cause should be the exception thrown by UUID.fromString (also IllegalArgumentException)
            assertThat(e.getCause(), Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
