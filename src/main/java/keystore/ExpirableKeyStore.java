package keystore;

public interface ExpirableKeyStore<K, V> extends KeyStore<K, V>, Expirable {
}
