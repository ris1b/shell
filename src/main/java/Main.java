import java.io.File;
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
            case TYPE -> typeBuiltInCommand(parts[1]);
            case UNKNOWN -> handleUnknownCommand(line);
        }
    }

    private static void handleUnknownCommand(String line) {
        System.out.println(line + ": not found");
    }

    private static void typeBuiltInCommand(String typeCommand) {
        Command cmd = Command.from(typeCommand);
        if(cmd == Command.UNKNOWN) {
            String path = System.getenv("PATH");
            String[] dirs = path.split(":");

            for(String dir : dirs) {
                File file = new File(dir, typeCommand);
                if(file.canExecute()) {
                    System.out.println(typeCommand + " is " + dir + "/" + typeCommand);
                    return;
                }
            }
//            if(path.contains(typeCommand.toString().toLowerCase()) || path.contains(typeCommand.toString())) {
//                System.out.println(typeCommand + " is " + path);
//                return;
//            }
            handleUnknownCommand(typeCommand);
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
