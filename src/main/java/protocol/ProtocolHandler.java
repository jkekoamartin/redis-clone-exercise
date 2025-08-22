package protocol;

import java.util.List;

public interface ProtocolHandler {
    List<String> decode(String message);
    String encode(String message);
}
