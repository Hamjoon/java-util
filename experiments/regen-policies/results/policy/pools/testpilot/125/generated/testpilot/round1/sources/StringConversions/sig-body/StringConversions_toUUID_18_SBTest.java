package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.UUID;
import com.cedarsoftware.util.convert.Converter;

public class StringConversions_toUUID_18_SBTest {

    @Test
    public void testToUUID() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String validUuidStr = "123e4567-e89b-12d3-a456-426655440000";
        UUID expectedUuid = UUID.fromString(validUuidStr);

        // Act & Assert – successful conversion
        UUID actualUuid = StringConversions.toUUID(validUuidStr, mockConverter);
        assertEquals("The UUID should be correctly parsed from a valid string", expectedUuid, actualUuid);

        // Act & Assert – invalid string should cause IllegalArgumentException
        String invalidUuidStr = "not-a-uuid";
        try {
            StringConversions.toUUID(invalidUuidStr, mockConverter);
            fail("Expected IllegalArgumentException for an invalid UUID string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("Unable to convert"));
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString(invalidUuidStr));
        }

        // Act & Assert – null input should also result in IllegalArgumentException
        try {
            StringConversions.toUUID(null, mockConverter);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("Unable to convert"));
        }
    }
}
