package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Locale;
import java.util.Map;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LocaleConversions_toMap_2_STest {

    @Test
    public void testToMap() {
        // Arrange: a Locale with language, country and variant
        Locale locale = new Locale("en", "US", "POSIX");
        // A mock Converter – LocaleConversions should not need to invoke it for simple fields
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Locale to a Map
        Map<?, ?> result = LocaleConversions.toMap(locale, mockConverter);

        // Assert: the map is not null and contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertThat("Map should contain language, country and variant entries",
                result,
                Matchers.allOf(
                        Matchers.hasEntry("language", "en"),
                        Matchers.hasEntry("country", "US"),
                        Matchers.hasEntry("variant", "POSIX")
                ));

        // Verify that the provided Converter was not used (LocaleConversions handles the conversion itself)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
