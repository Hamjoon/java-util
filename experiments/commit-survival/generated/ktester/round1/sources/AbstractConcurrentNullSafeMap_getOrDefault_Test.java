package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.concurrent.ConcurrentMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_getOrDefault_Test{

    /** Concrete implementation used only for testing the abstract class. */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /** Mocked internal map that the abstract class delegates to. */
    @Mock
    private ConcurrentMap<Object, Object> internalMapMock;

    /** Instance of the concrete test class under test. */
    private TestMap testMap;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us (annotated with @Mock).
        // Initialise the concrete subclass with the mocked internal map.
        testMap = new TestMap(internalMapMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        reset(internalMapMock);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    void getOrDefault_returnsValueFromInternalMap_whenKeyPresent() {
        // GIVEN
        String key = "existingKey";
        String storedValue = "storedValue";
        when(internalMapMock.get(any())).thenReturn(storedValue);

        // WHEN
        String result = testMap.getOrDefault(key, "defaultValue");

        // THEN
        assertEquals(storedValue, result, "Should return the value retrieved from internalMap");
        // Verify that internalMap.get was called exactly once with the masked key.
        verify(internalMapMock, times(1)).get(any());
    }

    @Test
    void getOrDefault_returnsDefault_whenInternalMapReturnsNull() {
        // GIVEN
        String key = "missingKey";
        String defaultValue = "defaultValue";
        when(internalMapMock.get(any())).thenReturn(null);

        // WHEN
        String result = testMap.getOrDefault(key, defaultValue);

        // THEN
        assertEquals(defaultValue, result, "Should return the supplied default when internalMap returns null");
        verify(internalMapMock, times(1)).get(any());
    }

    @Test
    void getOrDefault_handlesNullKeyProperly() {
        // GIVEN
        String defaultValue = "defaultValue";
        String storedValue = "valueForNullKey";
        when(internalMapMock.get(any())).thenReturn(storedValue);

        // WHEN
        String result = testMap.getOrDefault(null, defaultValue);

        // THEN
        assertEquals(storedValue, result,
                "When a null key is supplied, the method should still retrieve the mapped value");
        // We cannot know the exact sentinel used for masking, but we can ensure get() was invoked.
        verify(internalMapMock, times(1)).get(any());
    }
}