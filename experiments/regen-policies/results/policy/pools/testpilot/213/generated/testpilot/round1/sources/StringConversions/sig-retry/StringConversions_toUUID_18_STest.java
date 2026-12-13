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
        // 1. null input should throw IllegalArgumentException (as per current implementation)
        try {
            StringConversions.toUUID(null, null);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // 2. Input already a UUID should be returned unchanged
        UUID original = UUID.randomUUID();
        assertSame("UUID instance should be returned as‑is", original,
                StringConversions.toUUID(original, null));

        // 3. Valid UUID string should be parsed correctly
        String uuidString = original.toString();
        assertEquals("String representation should be parsed to the same UUID",
                original, StringConversions.toUUID(uuidString, null));

        // 4. Conversion via a supplied Converter (e.g., Integer → String → UUID)
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer nonStringInput = 42;
        Mockito.when(mockConverter.convert(nonStringInput, String.class)).thenReturn(uuidString);
        assertEquals("Converter‑produced string should be parsed to the UUID",
                original, StringConversions.toUUID(nonStringInput, mockConverter));
        Mockito.verify(mockConverter).convert(nonStringInput, String.class);

        // 5. Invalid UUID string should result in IllegalArgumentException
        String badString = "not-a-valid-uuid";
        try {
            StringConversions.toUUID(badString, null);
            fail("Expected IllegalArgumentException for malformed UUID string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
