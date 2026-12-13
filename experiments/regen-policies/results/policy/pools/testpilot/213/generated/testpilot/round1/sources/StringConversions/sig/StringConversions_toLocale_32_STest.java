package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.util.Locale;
import static org.junit.Assert.*;

public class StringConversions_toLocale_32_STest {

    @Test
    public void testToLocale() {
        // 1. Passing a Locale instance should return the same instance (no conversion needed)
        Locale original = Locale.CANADA_FRENCH;
        Locale result = StringConversions.toLocale(original, null);
        assertSame("Locale instance should be returned unchanged", original, result);

        // 2. Simple language tag string
        result = StringConversions.toLocale("fr", null);
        assertEquals("Locale with only language should be created", new Locale("fr"), result);

        // 3. Language and country
        result = StringConversions.toLocale("en_US", null);
        assertEquals("Locale with language and country should be created", new Locale("en", "US"), result);

        // 4. Language, country and variant
        result = StringConversions.toLocale("de_DE_POSIX", null);
        assertEquals("Locale with language, country and variant should be created",
                new Locale("de", "DE", "POSIX"), result);

        // 5. Null input should yield null result
        assertNull("Null input should return null", StringConversions.toLocale(null, null));

        // 6. Unsupported type should throw an IllegalArgumentException
        try {
            StringConversions.toLocale(12345, null);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
