package keystore;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KeyStoreV1Test {

    @Test
    void testPutAndGet() {
        KeyStore<String, String> keyStore = new KeyStoreV1<>();
        
        // Test putting and getting a value
        keyStore.put("key1", "value1");
        assertEquals("value1", keyStore.get("key1"));
        
        // Test getting a non-existent key
        assertNull(keyStore.get("non-existent-key"));
        
        // Test overwriting a value
        keyStore.put("key1", "new-value1");
        assertEquals("new-value1", keyStore.get("key1"));
    }
    
    @Test
    void testMultipleKeysAndValues() {
        KeyStore<String, String> keyStore = new KeyStoreV1<>();
        
        // Test putting and getting multiple values
        keyStore.put("key1", "value1");
        keyStore.put("key2", "value2");
        keyStore.put("key3", "value3");
        
        assertEquals("value1", keyStore.get("key1"));
        assertEquals("value2", keyStore.get("key2"));
        assertEquals("value3", keyStore.get("key3"));
    }
    
    @Test
    void testDifferentTypes() {
        KeyStore<Integer, String> keyStore = new KeyStoreV1<>();
        
        // Test putting and getting values with Integer keys
        keyStore.put(1, "value1");
        keyStore.put(2, "value2");
        keyStore.put(3, "value3");
        
        assertEquals("value1", keyStore.get(1));
        assertEquals("value2", keyStore.get(2));
        assertEquals("value3", keyStore.get(3));
    }
}