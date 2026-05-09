import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class Main {

    enum Command {
        EXIT, ECHO, TYPE, UNKNOWN;

        static Command from(String command) {
            try {
                return Command.valueOf(command.toUpperCase());
            } catch (IllegalArgumentException e) {
                return UNKNOWN;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.print("$ ");
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            String parts[] = line.split("\\s+", 2);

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
            case UNKNOWN -> handleUnknownCommand(line);
        }
    }

    private static void handleUnknownCommand(String typeCommand) throws IOException, InterruptedException {
        String path = System.getenv("PATH");
        String[] dirs = path.split(":");
        String parts[] = typeCommand.split("\\s+", 2);
        if(parts.length < 2) {
            System.out.println(typeCommand + ": not found");
            return;
        }
        for (String dir : dirs) {
            File file = new File(dir, parts[0]);
            if (file.canExecute()) {

//                Process process = Runtime.getRuntime().exec(typeCommand.split(" "));
//                process.getInputStream().transferTo(System.out);

                ProcessBuilder pb = new ProcessBuilder(parts);
                pb.inheritIO();
                Process process = pb.start();
                process.waitFor();

                return;
            }
        }

        System.out.println(typeCommand + ": not found");
    }

    private static void typeBuiltInCommand(String typeCommand) throws IOException, InterruptedException {
        Command cmd = Command.from(typeCommand);
        if (cmd == Command.UNKNOWN) {
            String path = System.getenv("PATH");
            String[] dirs = path.split(":");

            for (String dir : dirs) {
                File file = new File(dir, typeCommand);
                if (file.canExecute()) {
                    System.out.println(typeCommand + " is " + file.getAbsolutePath());
                    return;
                }
            }
//            handleUnknownCommand(typeCommand);
            System.out.println(typeCommand + ": not found");
        } else {
            System.out.println(cmd.toString().toLowerCase() + " is a shell builtin");
        }
    }

    private static void printEcho(String[] parts) {
        for (int i=1; i<parts.length; i++) {
            System.out.print(parts[i] + " ");
        }
        System.out.println();
//
//        if (parts.length < 2) {
//            System.out.println();
//            return;
//        }
//        System.out.println(parts[1].trim());
    }
}
