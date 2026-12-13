package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class ReflectionUtils_setClassFieldsCache_2_SDTest {

    @Test
    public void testSetClassFieldsCache() {
        // Arrange: create a spy around a normal HashMap to observe interactions
        @SuppressWarnings("unchecked")
        Map<Object, Collection<Field>> spyCache = spy(new HashMap<Object, Collection<Field>>());

        // Act: install the spy as the cache used by ReflectionUtils
        ReflectionUtils.setClassFieldsCache(spyCache);

        // Trigger a cache‑populating operation. The public API that uses the cache is
        // getClassFields(Class<?>, boolean). Any class will do – we use this test class itself.
        Collection<Field> fields = ReflectionUtils.getClassFields(ReflectionUtils_setClassFieldsCache_2_SDTest.class, true);

        // Assert: the returned collection is not null and contains at least one field
        assertNotNull("ReflectionUtils should return a non‑null field collection", fields);
        assertFalse("Field collection should contain at least one field", fields.isEmpty());

        // Verify that the custom cache was consulted – a put should have been performed
        verify(spyCache, atLeastOnce()).put(eq(ReflectionUtils_setClassFieldsCache_2_SDTest.class), anyCollection());

        // Also verify that a subsequent call hits the cache (i.e., get is invoked)
        reset(spyCache); // clear previous interactions
        Collection<Field> secondCall = ReflectionUtils.getClassFields(ReflectionUtils_setClassFieldsCache_2_SDTest.class, true);
        assertSame("Subsequent call should return the same cached collection instance", fields, secondCall);
        verify(spyCache, atLeastOnce()).get(eq(ReflectionUtils_setClassFieldsCache_2_SDTest.class));
    }
}
