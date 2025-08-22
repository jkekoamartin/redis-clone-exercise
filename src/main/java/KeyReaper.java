import keystore.ExpirableKeyStore;

public interface KeyReaper {

    void evictExpiredKeys(ExpirableKeyStore<String, String> keyStore);
}
