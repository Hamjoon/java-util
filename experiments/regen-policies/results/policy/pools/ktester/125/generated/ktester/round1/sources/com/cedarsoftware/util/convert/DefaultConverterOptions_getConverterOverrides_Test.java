package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter.ConversionPair;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class DefaultConverterOptions_getConverterOverrides_Test {

    private DefaultConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        options = new DefaultConverterOptions();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        options = null;
    }

    @Test
    void getConverterOverrides_ShouldReturnInitiallyEmptyMap() {
        // given
        Map<ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        // then
        assertNotNull(overrides, "The returned map should never be null.");
        assertTrue(overrides.isEmpty(), "The map should be empty immediately after construction.");
    }

    @Test
    void getConverterOverrides_ShouldReturnSameInstanceAndReflectMutations(@Mock Convert<String> mockConvert) {
        // given
        Map<ConversionPair, Convert<?>> firstCall = options.getConverterOverrides();
        // when
        ConversionPair pair = new ConversionPair(String.class, Integer.class);
        firstCall.put(pair, mockConvert);
        // then
        Map<ConversionPair, Convert<?>> secondCall = options.getConverterOverrides();
        assertSame(firstCall, secondCall, "Subsequent calls should return the same map instance.");
        assertEquals(1, secondCall.size(), "The map should contain the entry that was added.");
        assertTrue(secondCall.containsKey(pair), "The map should contain the expected ConversionPair key.");
        assertEquals(mockConvert, secondCall.get(pair), "The value associated with the key should be the mock Convert instance.");
    }

    @Test
    void getConverterOverrides_ShouldReturnNullWhenInternalFieldSetToNullViaReflection() throws Exception {
        // ----------------------------------------------------------------------
        // Arrange – force the private final field `converterOverrides` to null.
        // ----------------------------------------------------------------------
        Field field = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        field.setAccessible(true);
        // Even though the field is final, setAccessible(true) allows us to overwrite it
        // for the purpose of this negative test.
        field.set(options, null);
        // ----------------------------------------------------------------------
        // Act – invoke the method under test.
        // ----------------------------------------------------------------------
        Map<ConversionPair, Convert<?>> result = options.getConverterOverrides();
        // ----------------------------------------------------------------------
        // Assert – the method returns null when the internal state is corrupted.
        // ----------------------------------------------------------------------
        assertNull(result, "When the internal map is forcibly set to null, getConverterOverrides() should return null.");
    }
}
