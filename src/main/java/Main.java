import org.jline.reader.*;
import org.jline.reader.impl.completer.StringsCompleter;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {

    enum Command {
        EXIT, ECHO, TYPE, PWD, CD, UNKNOWN;

        static Command from(String command) {
            try {
                return Command.valueOf(command.toUpperCase());
            } catch (IllegalArgumentException e) {
                return UNKNOWN;
            }
        }
    }

    private static Path currentDir = Paths.get("").toAbsolutePath();


    public static void main(String[] args) throws Exception {
        Terminal terminal = TerminalBuilder.builder().system(true).build();
        Completer completer = new Completer() {
            @Override
            public void complete(LineReader reader, ParsedLine line, List<Candidate> candidates) {
                String word = line.word();
                List<String> builtins = List.of("echo", "exit", "cd", "pwd");
                for (String builtin : builtins) {
                    if (builtin.startsWith(word)) {
                        candidates.add(new Candidate(builtin));
                    }
                }
                String path = System.getenv("PATH");
                String[] directories = path.split(File.pathSeparator);
                for (String dir : directories) {
                    List<String> matches = new ArrayList<>();
                    File[] files = new File(dir).listFiles();
                    if (files == null) continue;
                    for (File file : files) {
                        if (file.isFile() && file.canExecute() && file.getName().startsWith(word)
                        && !builtins.contains(file.getName())) {
//                            candidates.add(new Candidate(file.getName()));
                            matches.add(file.getName());
                        }
                    }
                    // sort alphabetically
                    Collections.sort(matches);

                    // add to candidates
                    for (String match : matches) {
                        candidates.add(new Candidate(match));
                    }
                }
                if (candidates.size() > 1) {
                    reader.getTerminal().writer().print("\007");
                    reader.getTerminal().writer().flush();
                }

            }
        };
//        Completer completer = new StringsCompleter("echo", "exit", "type", "cd", "pwd");
        LineReader lineReader = LineReaderBuilder.builder()
                .terminal(terminal)
                .completer(completer)
                .option(LineReader.Option.AUTO_LIST, false)
                .option(LineReader.Option.AUTO_MENU, false)
                .option(LineReader.Option.LIST_AMBIGUOUS, true)
                .build();

        while (true) {
            String line;
            try {
                line = lineReader.readLine("$ ");
            } catch (Exception e) {
                break;
            }
            String[] parts = line.split("\\s+");

            Command cmd = Command.from(parts[0]);
            handleCommand(cmd, parts, line);
        }
    }

    private static void handleCommand(Command cmd, String[] parts, String line) throws IOException, InterruptedException {
        switch (cmd) {
            case EXIT -> System.exit(0);
            case ECHO -> printEcho(parts);
            case TYPE -> typeBuiltInCommand(parts[1]);
            case PWD -> printWorkingDirectory();
            case CD -> changeDirectory(parts, line);
            case UNKNOWN -> handleUnknownCommand(parts, line);
        }
    }

    private static void changeDirectory(String[] parts, String line) {
        if(line.contains("~")) {
            String userHome = System.getenv("HOME");
            currentDir = Paths.get(userHome).toAbsolutePath();//currentDir.resolve(userHome).normalize();
            return;
        }
        parts = line.split("\\s+", 2);
        if (parts.length <= 1) {
            System.out.println("cd: No such file or directory");
        }
        String path = parts[1];
//        File file = new File(path);
        File file = currentDir.resolve(path).normalize().toFile();
        if (file.isDirectory()) {
            currentDir = currentDir.resolve(path).normalize();
            return;
        }

        System.out.println("cd: " + path + ": No such file or directory");
    }

    private static void printWorkingDirectory() {
        System.out.println(currentDir);
    }

    private static void handleUnknownCommand(String[] parts, String line) throws IOException, InterruptedException {
        File file = findInPath(parts[0]);
        if (file != null) {
            ProcessBuilder pb = new ProcessBuilder(parts);
            pb.inheritIO();
            pb.start().waitFor();
        } else {
            System.out.println(line + ": not found");
        }
    }

    private static void typeBuiltInCommand(String typeCommand) {
        Command cmd = Command.from(typeCommand);
        if (cmd == Command.UNKNOWN) {
            File file = findInPath(typeCommand);
            if (file != null) {
                System.out.println(typeCommand + " is " + file.getAbsolutePath());
            } else {
                System.out.println(typeCommand + ": not found");
            }
        } else {
            System.out.println(typeCommand + " is a shell builtin");
        }
    }

    private static void printEcho(String[] parts) {
        for (int i = 1; i < parts.length; i++) {
            System.out.print(parts[i]);
            if (i < parts.length - 1) System.out.print(" ");
        }
        System.out.println();
    }

    private static File findInPath(String command) {
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null) return null;
        for (String dir : pathEnv.split(File.pathSeparator)) {
            File file = new File(dir, command);
            if (file.isFile() && file.canExecute()) {
                return file;
            }
        }
        return null;
    }
}