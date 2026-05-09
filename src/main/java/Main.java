import java.util.Scanner;

public class Main {

    enum Command {
        EXIT, ECHO, TYPE, UNKNOWN;

        static Command from (String command) {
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
    }

    private static void handleCommand(Command cmd, String[] parts, String line) {
        switch (cmd) {
            case EXIT -> System.exit(0);
            case ECHO -> printEcho(parts);
            case TYPE -> typeBuiltInCommand(parts);
            case UNKNOWN -> handleUnknownCommand(line, "command not found");
        }
    }

    private static void handleUnknownCommand(String line, String message) {
        System.out.println(line + ": " + "command not found");
    }

    private static void typeBuiltInCommand(String[] parts) {
        Command cmd = Command.from(parts[1]);
        if(cmd == Command.UNKNOWN) {
            handleUnknownCommand(parts[1], "not found");
        } else {
            System.out.println(cmd.toString().toLowerCase() + " is a shell builtin");
        }
    }

    private static void printEcho(String[] parts){
        if(parts.length < 2 ) {
            System.out.println();
            return;
        }
        System.out.println(parts[1].trim());
    }
}
