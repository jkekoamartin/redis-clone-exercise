package keystore;

import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ExpirableKeyStoreV1Test {

    @Test
    void testSetAndGet() {
        ExpirableKeyStoreV1<String, String> keyStore = new ExpirableKeyStoreV1<>();

        // Test putting and getting a value
        keyStore.set("key1", "value1");
        assertEquals("value1", keyStore.get("key1"));

        // Test getting a non-existent key
        assertNull(keyStore.get("non-existent-key"));

        // Test overwriting a value
        keyStore.set("key1", "new-value1");
        assertEquals("new-value1", keyStore.get("key1"));
    }

    @Test
    void testMultipleKeysAndValues() {
        ExpirableKeyStoreV1<String, String> keyStore = new ExpirableKeyStoreV1<>();

        // Test putting and getting multiple values
        keyStore.set("key1", "value1");
        keyStore.set("key2", "value2");
        keyStore.set("key3", "value3");

        assertEquals("value1", keyStore.get("key1"));
        assertEquals("value2", keyStore.get("key2"));
        assertEquals("value3", keyStore.get("key3"));
    }

    @Test
    void testDifferentTypes() {
        ExpirableKeyStoreV1<Integer, String> keyStore = new ExpirableKeyStoreV1<>();

        // Test putting and getting values with Integer keys
        keyStore.set(1, "value1");
        keyStore.set(2, "value2");
        keyStore.set(3, "value3");

        assertEquals("value1", keyStore.get(1));
        assertEquals("value2", keyStore.get(2));
        assertEquals("value3", keyStore.get(3));
    }

    @Test
    void testSetWithTTL() {
        ExpirableKeyStoreV1<String, String> keyStore = new ExpirableKeyStoreV1<>();

        // Test setting a key with TTL
        keyStore.set("key1", "value1", 1000);
        assertEquals("value1", keyStore.get("key1"));

        // TTL should be set
        assertTrue(keyStore.getExpiry("key1") > 0);
    }

    @Test
    void testGetExpiry() {
        ExpirableKeyStoreV1<String, String> keyStore = new ExpirableKeyStoreV1<>();

        // Set a key with TTL
        long currentTime = System.currentTimeMillis();
        keyStore.set("key1", "value1", 1000);

        // Get expiry time and verify it's approximately current time + TTL
        long expiry = keyStore.getExpiry("key1");
        assertTrue(expiry > currentTime);
        assertTrue(expiry <= currentTime + 1100); // Allow some buffer for execution time

        // Non-existent key should return 0
        assertEquals(0, keyStore.getExpiry("non-existent-key"));

        // Key without TTL should return 0
        keyStore.set("key2", "value2");
        assertEquals(0, keyStore.getExpiry("key2"));
    }

    @Test
    void testSetExpiry() {
        ExpirableKeyStoreV1<String, String> keyStore = new ExpirableKeyStoreV1<>();

        // Set a key without TTL
        keyStore.set("key1", "value1");
        assertEquals(0, keyStore.getExpiry("key1"));

        // Set TTL for the key
        long currentTime = System.currentTimeMillis();
        keyStore.setExpiry("key1", 1000);

        // Verify TTL is set
        long expiry = keyStore.getExpiry("key1");
        assertTrue(expiry > currentTime);
        assertTrue(expiry <= currentTime + 1100); // Allow some buffer for execution time

        // Setting TTL for non-existent key should have no effect
        keyStore.setExpiry("non-existent-key", 1000);
        assertEquals(0, keyStore.getExpiry("non-existent-key"));
    }

    @Test
    void testKeyExpiration() throws InterruptedException {
        ExpirableKeyStoreV1<String, String> keyStore = new ExpirableKeyStoreV1<>();

        // Set a key with a short TTL (100ms)
        keyStore.set("key1", "value1", 100);
        assertEquals("value1", keyStore.get("key1"));

        // Wait for the key to expire
        TimeUnit.MILLISECONDS.sleep(150);

        // Key should be expired and return null
        assertNull(keyStore.get("key1"));
        assertEquals(0, keyStore.getExpiry("key1"));
    }

    @Test
    void testUpdateExpiryForExistingKey() {
        ExpirableKeyStoreV1<String, String> keyStore = new ExpirableKeyStoreV1<>();

        // Set a key with TTL
        keyStore.set("key1", "value1", 1000);
        long originalExpiry = keyStore.getExpiry("key1");

        // Update the TTL
        keyStore.setExpiry("key1", 2000);
        long newExpiry = keyStore.getExpiry("key1");

        // New expiry should be greater than original
        assertTrue(newExpiry > originalExpiry);
    }

    @Test
    void testOverwriteKeyWithTTL() {
        ExpirableKeyStoreV1<String, String> keyStore = new ExpirableKeyStoreV1<>();

        // Set a key with TTL
        keyStore.set("key1", "value1", 1000);
        assertTrue(keyStore.getExpiry("key1") > 0);

        // Overwrite the key without TTL
        keyStore.set("key1", "value2");

        // Value should be updated
        assertEquals("value2", keyStore.get("key1"));

        // TTL should be removed
        assertEquals(0, keyStore.getExpiry("key1"));
    }
}
