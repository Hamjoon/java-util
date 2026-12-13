package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.UUID;

/**
 * Tests for {@link StringConversions#toUUID(Object, Converter)}.
 */
public class StringConversions_toUUID_18_STest {

    @Test
    public void testToUUID() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        UUID expectedUuid = UUID.randomUUID();

        // 1. Passing a UUID instance should return the same instance and not invoke the converter.
        UUID fromUuid = StringConversions.toUUID(expectedUuid, mockConverter);
        assertSame("When a UUID is supplied it should be returned unchanged", expectedUuid, fromUuid);
        // Verify that no interactions occurred with the mock converter.
        Mockito.verifyNoInteractions(mockConverter);

        // 2. Passing a valid UUID string should be parsed into an equivalent UUID.
        String uuidString = expectedUuid.toString();
        UUID fromString = StringConversions.toUUID(uuidString, mockConverter);
        assertEquals("String representation should be converted to the same UUID", expectedUuid, fromString);

        // 3. Passing null should return null (no conversion attempted).
        assertNull("Null input should yield null output", StringConversions.toUUID(null, mockConverter));
    }
}
