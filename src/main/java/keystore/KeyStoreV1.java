package keystore;

import java.util.HashMap;
import java.util.Map;

public class KeyStoreV1<K, V> implements KeyStore<K, V> {
    private final Map<K, V> store = new HashMap<>();

    @Override
    public V get(K key) {
        return store.get(key);
    }

    @Override
    public void put(K key, V value) {
        store.put(key, value);
    }
}
