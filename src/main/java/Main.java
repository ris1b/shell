import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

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
        Scanner scanner = new Scanner(System.in);
        System.out.print("$ ");

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            String[] parts = line.split("\\s+");

            Command cmd = Command.from(parts[0]);
            handleCommand(cmd, parts, line);

            System.out.print("$ ");
        }
        scanner.close();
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
//        if(parts.length <= 1 || !parts[1].startsWith("/")) {
//            System.out.println("missing operand");
//        }
        // find the path exists?
        StringBuilder path = new StringBuilder();
        for(int i=1; i<parts.length; i++) {
            path.append(parts[i]);
        }
        File file = new File(path.toString());
        if (file.isDirectory()) {
            currentDir = currentDir.resolve(path.toString()).normalize();
            return;
        }

        System.out.println("cd: " + path + ": No such file or directory");

//        if (file != null) {
//            Path newPath = currentDir.resolve(path.toString()).normalize();
//            currentDir = newPath;
//        } else {
//            System.out.println(line + ": No such file or directory");
//        }
    }

    private static void printWorkingDirectory() {
        System.out.println(currentDir);
//        currentDir = currentDir.resolve(newPath).normalize();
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