package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code replace(K key, V oldValue, V newValue)} method of
 * {@link AbstractConcurrentNullSafeMap}. The test creates a concrete subclass of the
 * abstract map, injects a Mockito mock for the internal {@code ConcurrentMap},
 * and verifies that the call is delegated correctly and that the return value
 * is propagated.
 */
public class AbstractConcurrentNullSafeMap_replace_17_SBTest {

    /**
     * Simple concrete subclass used only for testing. The superclass requires a
     * {@code ConcurrentMap} to be supplied via its constructor, so we provide a
     * dummy {@link ConcurrentHashMap} instance. The actual map used during the
     * test is replaced with a Mockito mock via reflection.
     */
    private static final class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        TestMap() {
            super(new ConcurrentHashMap<>()); // dummy map – will be swapped out in the test
        }
    }

    @Test
    public void testReplace() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a mock for the internal ConcurrentMap that the abstract class
        // delegates to.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockInternal = (ConcurrentMap<Object, Object>) Mockito.mock(ConcurrentMap.class);

        // Define behaviour for two distinct replace calls.
        Mockito.when(mockInternal.replace("key1", "old1", "new1")).thenReturn(true);
        Mockito.when(mockInternal.replace("key2", "old2", "new2")).thenReturn(false);

        // Instantiate the concrete test map and inject the mock via reflection.
        TestMap map = new TestMap();
        Field internalField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalField.setAccessible(true);
        internalField.set(map, mockInternal);

        // ------------------------------------------------------------
        // Act & Assert

        // 1. Successful replace – should return true and delegate correctly.
        boolean resultSuccess = map.replace("key1", "old1", "new1");
        assertTrue("replace should return true when internal map reports success", resultSuccess);
        Mockito.verify(mockInternal, Mockito.times(1))
                .replace("key1", "old1", "new1");

        // 2. Unsuccessful replace – should return false and delegate correctly.
        boolean resultFailure = map.replace("key2", "old2", "new2");
        assertFalse("replace should return false when internal map reports failure", resultFailure);
        Mockito.verify(mockInternal, Mockito.times(1))
                .replace("key2", "old2", "new2");
    }
}
