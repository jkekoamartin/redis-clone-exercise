package keystore;

public interface KeyStore<K, V> {
    V get(K key);

    void set(K key, V value);
}
