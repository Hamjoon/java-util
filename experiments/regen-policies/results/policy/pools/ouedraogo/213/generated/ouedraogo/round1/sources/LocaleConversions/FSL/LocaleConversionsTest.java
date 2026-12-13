package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;

public class LocaleConversionsTest {

    // Helper to create a dummy Converter – the Converter is not used by LocaleConversions,
    // but a non‑null instance satisfies the method signature.
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToStringSimpleLanguage() {
        Locale locale = Locale.ENGLISH; // "en"
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("en", tag);
    }

    @Test
    public void testToStringLanguageAndCountry() {
        Locale locale = new Locale("en", "US");
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("en-US", tag);
    }

    @Test
    public void testToStringLanguageCountryVariant() {
        Locale locale = new Locale("en", "US", "POSIX");
        String tag = LocaleConversions.toString(locale, dummyConverter());
        // Locale.toLanguageTag lower‑cases the variant part
        assertEquals("en-US-posix", tag);
    }

    @Test
    public void testToStringUpperCaseLanguage() {
        Locale locale = new Locale("FR"); // French, should be lower‑cased in the tag
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("fr", tag);
    }

    @Test
    public void testToMapContainsLocaleKeyAndCorrectValue() {
        Locale locale = new Locale("de", "DE");
        Map<?, ?> result = LocaleConversions.toMap(locale, dummyConverter());

        // The map should contain exactly one entry
        assertEquals(1, result.size());

        // Verify the key is MapConversions.LOCALE
        assertTrue(result.containsKey(MapConversions.LOCALE));

        // Verify the value matches the language tag produced by toString
        String expectedTag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals(expectedTag, result.get(MapConversions.LOCALE));
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullLocaleThrowsNPE() {
        LocaleConversions.toString(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullLocaleThrowsNPE() {
        LocaleConversions.toMap(null, dummyConverter());
    }

    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<LocaleConversions> ctor = LocaleConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));

        // Attempt to make it accessible and instantiate – should throw an exception
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating LocaleConversions should have thrown an exception");
        } catch (Exception e) {
            // The expected path: an IllegalAccessException or InvocationTargetException wrapping an
            // IllegalAccessError because the class is designed as a utility class.
            // We simply assert that an exception was thrown.
            assertNotNull(e);
        }
    }
}
