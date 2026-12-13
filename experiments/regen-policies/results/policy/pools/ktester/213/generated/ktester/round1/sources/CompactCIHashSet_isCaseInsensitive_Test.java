package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class CompactCIHashSet_isCaseInsensitive_Test {

    private CompactCIHashSet<String> ciHashSet;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        ciHashSet = new CompactCIHashSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and ensure isolation.
        ciHashSet = null;
    }

    @Test
    void testIsCaseInsensitiveReturnsTrue() {
        // Given: a newly created CompactCIHashSet instance (setup in @BeforeEach)
        // When: invoking the protected isCaseInsensitive method.
        // The test class resides in the same package, so it can access the protected method directly.
        boolean result = ciHashSet.isCaseInsensitive();
        // Then: the method should return true.
        assertTrue(result, "CompactCIHashSet.isCaseInsensitive() should return true");
    }

    /**
     * The same contract should hold when the method is accessed via reflection.
     * This guards against accidental changes to the method's visibility or
     * return value.
     */
    @Test
    void testIsCaseInsensitiveViaReflection() throws Exception {
        // Given: obtain the protected method via reflection
        Method method = CompactCIHashSet.class.getDeclaredMethod("isCaseInsensitive");
        // bypass protected visibility
        method.setAccessible(true);
        // When: invoke the method on the test instance
        Object result = method.invoke(ciHashSet);
        // Then: the result must be a Boolean true
        assertInstanceOf(Boolean.class, result, "Result should be a Boolean");
        assertTrue((Boolean) result, "Reflective call to isCaseInsensitive() should return true");
    }
}
