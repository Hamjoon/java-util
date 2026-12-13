package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import com.cedarsoftware.util.convert.Converter.ConversionPair;

@ExtendWith(MockitoExtension.class)
class DefaultConverterOptions_getConverterOverrides_Test {

    private DefaultConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        options = new DefaultConverterOptions();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC
        options = null;
    }

    @Test
    void getConverterOverrides_returnsNonNullEmptyMapInitially() {
        Map<ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        assertNotNull(overrides, "The overrides map should never be null");
        assertTrue(overrides.isEmpty(), "The overrides map should be empty right after construction");
    }

    @Test
    void getConverterOverrides_reflectsAddedOverrides() {
        // Arrange – create mocks for the key and value
        ConversionPair mockPair = mock(ConversionPair.class);
        @SuppressWarnings("unchecked")
        Convert<Integer> mockConvert = mock(Convert.class);
        // Act – put an entry directly into the map returned by the method
        Map<ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        overrides.put(mockPair, mockConvert);
        // Assert – the same map instance should contain the entry
        Map<ConversionPair, Convert<?>> retrievedAgain = options.getConverterOverrides();
        assertEquals(1, retrievedAgain.size(), "Map should contain exactly one entry after put");
        assertSame(mockConvert, retrievedAgain.get(mockPair), "The stored Convert instance should be the same as the mock");
    }

    @Test
    void getConverterOverrides_returnsSameMapInstanceWhenModified() {
        // The map returned by the getter must be the exact internal map (no defensive copy).
        Map<ConversionPair, Convert<?>> firstCall = options.getConverterOverrides();
        assertSame(firstCall, options.getConverterOverrides(), "Subsequent calls must return the same map instance");
        // Adding a new entry via the first reference must be visible via a second call.
        ConversionPair pair = mock(ConversionPair.class);
        @SuppressWarnings("unchecked")
        Convert<String> convert = mock(Convert.class);
        firstCall.put(pair, convert);
        Map<ConversionPair, Convert<?>> secondCall = options.getConverterOverrides();
        assertEquals(1, secondCall.size(), "Changes made through one reference must be reflected in another");
        assertSame(convert, secondCall.get(pair), "Stored value must be identical to the one inserted");
    }

    @Test
    void getConverterOverrides_containsPrepopulatedEntry() throws Exception {
        // Arrange – create a map with a single entry and inject it via reflection.
        ConversionPair pair = mock(ConversionPair.class);
        @SuppressWarnings("unchecked")
        Convert<Long> convert = mock(Convert.class);
        Map<ConversionPair, Convert<?>> prepopulated = new ConcurrentHashMap<>();
        prepopulated.put(pair, convert);
        // Use reflection to replace the private final field 'converterOverrides'.
        Field field = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        field.setAccessible(true);
        field.set(options, prepopulated);
        // Act – retrieve the map via the public getter.
        Map<ConversionPair, Convert<?>> result = options.getConverterOverrides();
        // Assert – the map should contain exactly the entry we injected.
        assertSame(prepopulated, result, "Getter should return the exact map instance that was injected");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertSame(convert, result.get(pair), "The stored Convert instance should match the injected mock");
    }

    @Test
    void getConverterOverrides_isInstanceOfConcurrentHashMap() {
        // The implementation should use ConcurrentHashMap for thread‑safety.
        Map<ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        assertTrue(overrides instanceof ConcurrentHashMap, "The overrides map should be an instance of ConcurrentHashMap");
    }
}