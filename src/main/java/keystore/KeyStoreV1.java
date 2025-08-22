package keystore;

import java.util.concurrent.ConcurrentHashMap;

public class KeyStoreV1<K, V> implements KeyStore<K, V> {
    private final ConcurrentHashMap<K, V> store = new ConcurrentHashMap<>();

    @Override
    public V get(K key) {
        return store.get(key);
    }

    @Override
    public void put(K key, V value) {
        store.put(key, value);
    }
}
