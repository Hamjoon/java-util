package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.text.SimpleDateFormat;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_hashCode_Test {

    private static final String FORMAT = "yyyy/MM/dd HH:mm:ss";

    private SafeSimpleDateFormat safeSimpleDateFormat;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test state
        safeSimpleDateFormat = new SafeSimpleDateFormat(FORMAT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no accidental reuse occurs
        safeSimpleDateFormat = null;
    }

    @Test
    @DisplayName("hashCode() should delegate to the underlying SimpleDateFormat")
    void hashCodeDelegatesToUnderlyingSimpleDateFormat() {
        // GIVEN – the expected hash code from the underlying SimpleDateFormat
        SimpleDateFormat expectedSdf = SafeSimpleDateFormat.getDateFormat(FORMAT);
        int expectedHash = expectedSdf.hashCode();
        // WHEN
        int actualHash = safeSimpleDateFormat.hashCode();
        // THEN
        assertEquals(expectedHash, actualHash, "SafeSimpleDateFormat.hashCode() must return the hash code of the internal SimpleDateFormat");
    }

    @Test
    @DisplayName("hashCode() should be consistent across multiple invocations")
    void hashCodeIsConsistent() {
        // GIVEN
        int first = safeSimpleDateFormat.hashCode();
        // WHEN
        int second = safeSimpleDateFormat.hashCode();
        int third = safeSimpleDateFormat.hashCode();
        // THEN
        assertAll(() -> assertEquals(first, second, "Second call should return the same hash code as the first"), () -> assertEquals(first, third, "Third call should return the same hash code as the first"));
    }

    @Test
    @DisplayName("Different format strings should (most likely) produce different hash codes")
    void hashCodeDiffersForDifferentFormats() {
        // GIVEN
        SafeSimpleDateFormat other = new SafeSimpleDateFormat("dd-MM-yyyy");
        // WHEN
        int hash1 = safeSimpleDateFormat.hashCode();
        int hash2 = other.hashCode();
        // THEN
        // It is theoretically possible for two different strings to have the same hash code,
        // but the probability is negligible for typical format strings.
        assertNotEquals(hash1, hash2, "Hash codes for different format patterns should differ");
    }

    /**
     * Group: Consistent hashCode for identical format strings.
     *
     * <p>Creates two {@code SafeSimpleDateFormat} instances with the same pattern
     * and asserts that both hash codes match the hash code of a plain
     * {@code SimpleDateFormat} built with the identical pattern.</p>
     */
    @ParameterizedTest(name = "Pattern \"{0}\" yields identical hashCode across instances")
    @ValueSource(strings = { "yyyy-MM-dd", "dd/MM/yyyy HH:mm:ss" })
    @DisplayName("hashCode is identical for different SafeSimpleDateFormat objects with the same pattern")
    void hashCodeConsistentAcrossInstances(String pattern) {
        // GIVEN two instances with the same pattern
        SafeSimpleDateFormat first = new SafeSimpleDateFormat(pattern);
        SafeSimpleDateFormat second = new SafeSimpleDateFormat(pattern);
        int expected = SafeSimpleDateFormat.getDateFormat(pattern).hashCode();
        // WHEN we query their hash codes
        int hashFirst = first.hashCode();
        int hashSecond = second.hashCode();
        // THEN they must both equal the expected SimpleDateFormat hash and each other
        assertAll(() -> assertEquals(expected, hashFirst, "First instance hash should match SimpleDateFormat hash"), () -> assertEquals(expected, hashSecond, "Second instance hash should match SimpleDateFormat hash"), () -> assertEquals(hashFirst, hashSecond, "Both SafeSimpleDateFormat instances should have identical hash codes"));
    }

    /**
     * Group: Distinct hashCode for different format strings.
     *
     * <p>Verifies that two different format patterns produce different hash codes.</p>
     */
    @Test
    @DisplayName("hashCode differs for distinct format strings")
    void hashCodeDistinctForDifferentPatterns() {
        // GIVEN two distinct patterns
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("dd/MM/yyyy");
        // WHEN
        int hash1 = sdf1.hashCode();
        int hash2 = sdf2.hashCode();
        // THEN
        assertNotEquals(hash1, hash2, "Hash codes for different format patterns should not be equal");
    }

    /**
     * Group: hashCode throws NullPointerException for null format.
     *
     * <p>Manipulates the private {@code _format} field to {@code null} and expects
     * {@code hashCode()} to propagate a {@link NullPointerException} from the
     * underlying {@code SimpleDateFormat} creation.</p>
     */
    @Test
    @DisplayName("hashCode throws NullPointerException when internal format is null")
    void hashCodeThrowsNPEForNullFormat() throws Exception {
        // GIVEN an instance with a valid pattern
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // AND we forcibly set the private _format field to null via reflection
        Field formatField = SafeSimpleDateFormat.class.getDeclaredField("_format");
        formatField.setAccessible(true);
        formatField.set(sdf, null);
        // THEN calling hashCode() should throw NullPointerException
        assertThrows(NullPointerException.class, sdf::hashCode, "hashCode() must throw NullPointerException when the internal format string is null");
    }
}
