package command;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Interface for Redis commands.
 */
public interface Command {
    /**
     * Execute the command with the given arguments and write the response to the output stream.
     *
     * @param args Arguments for the command
     * @param outputStream Stream to write the response to
     * @throws IOException If an I/O error occurs
     */
    void execute(List<String> args, OutputStream outputStream) throws IOException;
}