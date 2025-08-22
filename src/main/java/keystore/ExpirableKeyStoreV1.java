package keystore;

import java.util.concurrent.ConcurrentHashMap;

public class ExpirableKeyStoreV1<K, V> implements ExpirableKeyStore<K, V> {

    private final ConcurrentHashMap<K, V> store = new ConcurrentHashMap<>();

    // stores the ttl of the key
    private final ConcurrentHashMap<K, Long> ttlStore = new ConcurrentHashMap<>();


    @Override
    public V get(K key) {
        return null;
    }

    @Override
    public void put(K key, V value) {

    }

    @Override
    public long getExpiry(String key) {
        return 0;
    }

    @Override
    public void setExpiry(String key, long ttl) {

    }
}
