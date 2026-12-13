package rushhour.util;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/** Sends all log messages of the "rushhour" packages to a text file (not to the console). */
public final class LogSetup {

    private static boolean done = false;

    private LogSetup() {
    }

    /**
     * Sets up file logging once (calling it again does nothing).
     *
     * @param fileName the log file, e.g. "rushhour.log" (new lines are appended)
     */
    public static synchronized void init(String fileName) {
        if (done) {
            return;
        }
        System.setProperty("java.util.logging.SimpleFormatter.format",
                "%1$tF %1$tT %4$-7s %3$s - %5$s%n");
        try {
            FileHandler handler = new FileHandler(fileName, true);
            handler.setFormatter(new SimpleFormatter());
            Logger root = Logger.getLogger("rushhour");
            root.setUseParentHandlers(false);
            root.setLevel(Level.INFO);
            root.addHandler(handler);
            done = true;
        } catch (IOException e) {
            System.err.println("Warning: cannot write log file: " + e.getMessage());
        }
    }
}
