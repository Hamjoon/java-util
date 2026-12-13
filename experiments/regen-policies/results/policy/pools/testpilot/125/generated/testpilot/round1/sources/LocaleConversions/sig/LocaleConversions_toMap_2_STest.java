package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Locale;
import java.util.Map;

/**
 * Tests for {@link LocaleConversions#toMap(Object, Converter)}.
 */
public class LocaleConversions_toMap_2_STest {

    @Test
    public void testToMap() {
        // Arrange – a Locale with language, country and variant
        Locale locale = new Locale("en", "US", "POSIX");

        // A Converter that simply returns the supplied value unchanged.
        // The real Converter interface has a method <T> T convert(Object from, Class<T> to).
        // We mock it so that any call returns the first argument (the value to be converted).
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any(Class.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – convert the Locale to a Map
        Map<?, ?> result = LocaleConversions.toMap(locale, mockConverter);

        // Assert – the map contains the expected keys/values
        assertNotNull("Resulting map must not be null", result);
        // The implementation uses CompactMap, but we only care about the contract.
        assertThat(result, Matchers.instanceOf(Map.class));
        assertEquals("Map should contain exactly three entries", 3, result.size());

        assertThat(result, Matchers.hasEntry("language", "en"));
        assertThat(result, Matchers.hasEntry("country", "US"));
        assertThat(result, Matchers.hasEntry("variant", "POSIX"));

        // Verify that the mock converter was invoked (at least once) – this shows the method
        // actually used the supplied Converter.
        Mockito.verify(mockConverter, Mockito.atLeastOnce())
               .convert(Mockito.any(), Mockito.any(Class.class));
    }
}
