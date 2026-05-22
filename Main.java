import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {

    private static final Map<Integer, Task> tasks = new LinkedHashMap<>();

    private static void add(Task task) {
        var id = task.getId();
        tasks.put(id, task);

        var msg = String.format("Task added successfully (ID: %d)", id);
        System.out.println(msg);
    }

    private static void update(int id, String description) {
        if (!tasks.containsKey(id)) {
            System.out.println("Invalid task Id to ");
            return;
        }

        var task = tasks.get(id);
        task.setDescription(description);
        task.setUpdatedAt(LocalDateTime.now());

        tasks.put(id, task);
        var msg = String.format("Task updated successfully (ID: %d)", id);
        System.out.println(msg);
    }

    private static void delete(int id) {
        if (!tasks.containsKey(id)) {
            System.out.println("Invalid task Id to delete!");
            return;
        }

        tasks.remove(id);
        var msg = String.format("Task removed successfully (ID: %d)", id);
        System.out.println(msg);
    }

    private static void mark(int id, Status status) {
        if (!tasks.containsKey(id)) {
            System.out.println("Invalid task Id to change status!");
            return;
        }

        var task = tasks.get(id);
        task.setStatus(status);
        task.setUpdatedAt(LocalDateTime.now());

        tasks.put(id, task);
        var msg = String.format("Task status changed to %s successfully (ID: %d)", status.name(), id);
        System.out.println(msg);
    }

    private static void listAll() {
        System.out.println(tasks.values());
    }

    private static void list(Status status) {
        var filteredTasks = tasks.values().stream()
                .filter(task -> task.getStatus() == status)
                .toList();

        System.out.println(filteredTasks);
    }

    private static void loadFile(File file) throws IOException {
        String data = Files.readString(file.toPath());
        if (data.isEmpty()) return;

        data = data.substring(1, data.length() - 1).trim();

        var tasksData = data.split("},");

        for (var taskData : tasksData) {
            taskData = taskData.substring(1);

            if (taskData.charAt(taskData.length() - 1) == '}') {
                taskData = taskData.substring(0, taskData.length() - 1);
            }

            var fields = taskData.split(",");
            var values = new ArrayList<String>();

            for (String field: fields) {
                var keyVal = field.split(":", 2);
                var val = keyVal[1].trim();
                if (val.startsWith("\"") && val.endsWith("\"")) {
                    val = val.substring(1, val.length() - 1);
                }
                values.add(val.trim());
            }

            var id = Integer.parseInt(values.get(0));
            var description = values.get(1);
            var status = Status.valueOf(values.get(2));
            var createdTime = Task.parseTime(values.get(3));
            var updatedTime = Task.parseTime(values.get(4));

            Task task = new Task(id, description, status, createdTime, updatedTime);
            tasks.put(id, task);
        }
    }

    private static void updateFile(File file) throws IOException {
        var path = file.toPath();
        Files.writeString(path, "");
        Files.writeString(path, "[");

        var taskValues =  tasks.values().stream().toList();

        for (var i = 0; i < taskValues.size(); i++) {
            var task = taskValues.get(i).toString().trim();
            Files.writeString(path, Files.readString(path) + "\n" + task);
            if (i != tasks.size() - 1) {
                Files.writeString(path, Files.readString(path) + ",");
            }
        }

        Files.writeString(path, Files.readString(path) + "\n]");
    }

    public static void main(String[] args) throws IOException {

        if (args.length == 0) {
            System.out.println("No arguments found!");
            return;
        }

        if (!args[0].equals("task-cli")) {
            System.out.println("Invalid command!, It must starts with task-cli");
            return;
        }

        if (args.length < 2) {
            System.out.println("Invalid command!, No operations found. Expected add/update/delete/list/mark-done/mark-in_progress");
            return;
        }

        var file = new File("tasks.json");

        if (file.exists()) {
            loadFile(file);
        }
        else {
            if (file.createNewFile()) {
                System.out.printf("%s created%n", file.getName());
            }
        }

        var operation = args[1];

        if (operation.equals("list")) {
            if (args.length == 2) {
                listAll();
            }
            else {
                list(Status.valueOf(args[2]));
            }

            return;
        }

        if (operation.equals("add")) {
            if (args.length != 3) {
                System.out.println("Invalid command!, No task description found");
                return;
            }

            add(new Task(tasks.size() + 1, args[2], Status.todo, LocalDateTime.now(), LocalDateTime.now()));
        }

        if (operation.equals("update")) {
            if (args.length !=  4) {
                System.out.println("Invalid command!, Expect old task ID and updated description");
                return;
            }

            update(Integer.parseInt(args[2]), args[3]);
        }

        if (operation.equals("delete")) {
            if (args.length != 3) {
                System.out.println("Invalid command!, Expect old task ID for deletion");
                return;
            }

            delete(Integer.parseInt(args[2]));
        }

        if (operation.startsWith("mark")) {
            var markStatus = operation.split("-", 2);

            if (markStatus.length != 2) {
                System.out.println("Invalid command!, Expect mark-in-progress, marks-done");
                return;
            }

            if (args.length != 3) {
                System.out.println("Invalid command!, Expect old task id");
                return;
            }

            mark(Integer.parseInt(args[2]), Status.valueOf(markStatus[1]));
        }

        updateFile(file);
    }

    public enum Status {
        todo, in_progress, done
    }

    public static class Task {

        private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        private int id;
        private String description;
        private Status status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Task(int id, String description, Status status, LocalDateTime createdAt, LocalDateTime updatedAt) {
            this.id = id;
            this.description = description;
            this.status = status;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        public int getId() { return id; }

        public void setId(int id) { this.id = id; }

        public String getDescription() { return description; }

        public void setDescription(String description) { this.description = description; }

        public Status getStatus() { return status; }

        public void setStatus(Status status) { this.status = status; }

        public LocalDateTime getCreatedAt() { return createdAt; }

        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

        public LocalDateTime getUpdatedAt() { return updatedAt; }

        public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

        public static LocalDateTime parseTime(String dateTime) {
            return LocalDateTime.parse(dateTime, formatter);
        }

        @Override
        public String toString() {
            return """
                   {"id": %d, "description": "%s", "status": "%s", "createdAt": "%s", "updatedAt": "%s"}
                   """.formatted(id, description, status.name(), createdAt.format(formatter), updatedAt.format(formatter));
        }
    }
}
