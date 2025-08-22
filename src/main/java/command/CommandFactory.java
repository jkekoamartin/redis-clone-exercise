package command;

import keystore.ExpirableKeyStore;
import keystore.KeyStore;

import java.util.HashMap;
import java.util.Map;

/**
 * Factory for creating command instances.
 */
public class CommandFactory {
    private final Map<String, Command> commands = new HashMap<>();

    /**
     * Create a new CommandFactory with the given KeyStore.
     *
     * @param keyStore The KeyStore to use for commands that need it
     */
    public CommandFactory(ExpirableKeyStore<String, String> keyStore) {
        // Register all supported commands
        commands.put("PING", new PingCommand());
        commands.put("ECHO", new EchoCommand());
        commands.put("SET", new SetCommand(keyStore));
        commands.put("GET", new GetCommand(keyStore));
    }

    /**
     * Get a command by name.
     *
     * @param commandName The name of the command (case-insensitive)
     * @return The command instance, or an UnknownCommand if the command is not supported
     */
    public Command getCommand(String commandName) {
        Command command = commands.get(commandName.toUpperCase());
        return command != null ? command : new UnknownCommand(commandName);
    }
}
