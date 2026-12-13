package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.Locale;
import static org.junit.Assert.*;

public class StringConversions_toLocale_32_STest {

    @Test
    public void testToLocale() {
        // 1. Simple language tag string
        Locale result = StringConversions.toLocale("fr", null);
        assertEquals("Locale with only language should be created", new Locale("fr"), result);

        // 2. Language and country
        result = StringConversions.toLocale("en_US", null);
        assertEquals("Locale with language and country should be created", new Locale("en", "US"), result);

        // 3. Language, country and variant
        result = StringConversions.toLocale("de_DE_POSIX", null);
        assertEquals("Locale with language, country and variant should be created",
                new Locale("de", "DE", "POSIX"), result);

        // 4. Null input should yield null result
        assertNull("Null input should return null", StringConversions.toLocale(null, null));
    }
}
