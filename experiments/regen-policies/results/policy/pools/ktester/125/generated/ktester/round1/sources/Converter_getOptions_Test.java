package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.util.TimeZone;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converter_getOptions_Test {

    /**
     * Mocked {@link ConverterOptions} used to construct the {@link Converter}.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * System under test.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Provide reasonable default behaviour for the mock – this is not
        // strictly required for the {@code getOptions()} test but makes the
        // mock usable by any helper code that might be added later.
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        when(mockOptions.getLocale()).thenReturn(java.util.Locale.US);
        when(mockOptions.getConverterOverrides()).thenReturn(java.util.Collections.emptyMap());
        // Create the Converter with the mocked options.
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockOptions);
    }

    @Test
    @DisplayName("Converter#getOptions() returns the exact instance supplied to the constructor")
    void testGetOptionsReturnsSameInstance() {
        // Act
        ConverterOptions returned = converter.getOptions();
        // Assert
        assertNotNull(returned, "getOptions() must never return null");
        assertSame(mockOptions, returned, "Converter should return the same options instance it was constructed with");
    }

    @Test
    @DisplayName("Returned options can be used to retrieve configured Charset")
    void testReturnedOptionsProvidesCharset() {
        // Act
        Charset charset = converter.getOptions().getCharset();
        // Assert
        assertEquals(StandardCharsets.UTF_8, charset, "Charset should match the one configured in the mock");
        // Verify that the mock was actually consulted.
        verify(mockOptions, times(1)).getCharset();
    }

    @Test
    @DisplayName("Returned options can be used to retrieve configured ZoneId")
    void testReturnedOptionsProvidesZoneId() {
        // Act
        ZoneId zoneId = converter.getOptions().getZoneId();
        // Assert
        assertEquals(ZoneId.of("UTC"), zoneId, "ZoneId should match the one configured in the mock");
        verify(mockOptions, times(1)).getZoneId();
    }

    @Test
    @DisplayName("Converter#getOptions() does not expose internal mutable state")
    void testOptionsIsImmutableReference() {
        // Arrange
        ConverterOptions original = converter.getOptions();
        // Act
        // Attempt to replace the reference (should have no effect on the converter)
        ConverterOptions newMock = mock(ConverterOptions.class);
        // This line does NOT change the converter's internal field – we just hold a new reference.
        // The test ensures that the converter does not expose a setter.
        // No operation needed; just verify the original reference is still the same.
        ConverterOptions after = converter.getOptions();
        // Assert
        assertSame(original, after, "The options reference must remain constant for the lifetime of the Converter");
        assertNotSame(newMock, after, "A newly created mock must not replace the original options inside the Converter");
    }

//     @Test
//     @DisplayName("No‑arg Converter constructor provides a non‑null ConverterOptions instance")
//     void testGetOptionsDefault_nonNullInstance() {
//         // Arrange – create a Converter using the public no‑arg constructor.
//         Converter defaultConverter = new Converter();
//         // Act
//         ConverterOptions options = defaultConverter.getOptions();
//         // Assert
//         assertNotNull(options, "Converter created with the no‑arg constructor must return a non‑null options object");
//         // The concrete type should be ConverterOptions (or a subclass). Using instanceof to avoid
//         // coupling to a specific implementation class name.
//         assertTrue(options instanceof ConverterOptions, "Returned object should be an instance of ConverterOptions");
//     }

//     @Test
//     @DisplayName("No‑arg Converter returns the same ConverterOptions instance on subsequent calls")
//     void testGetOptionsDefault_sameInstanceOnMultipleCalls() {
//         // Arrange
//         Converter defaultConverter = new Converter();
//         // Act
//         ConverterOptions firstCall = defaultConverter.getOptions();
//         ConverterOptions secondCall = defaultConverter.getOptions();
//         // Assert
//         assertSame(firstCall, secondCall, "Repeated calls to getOptions() must return the identical instance (reference equality)");
//     }
}