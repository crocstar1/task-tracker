import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class FileBackedTasksManager extends InMemoryTaskManager {

    private final File file;

    public FileBackedTasksManager(File file, HistoryManager history) {
        super(history);
        this.file = file;
    }

    @Override
    public void createTask(Task task) {
        super.createTask(task);
        save();
    }

    @Override
    public void createEpic(Epic epic) {
        super.createEpic(epic);
        save();
    }

    @Override
    public void createSubtask(Subtask subtask) {
        super.createSubtask(subtask);
        save();
    }

    @Override
    public void updateTask(Task task) {
        super.updateTask(task);
        save();
    }

    @Override
    public void updateEpic(Epic epic) {
        super.updateEpic(epic);
        save();
    }

    @Override
    public void updateSubtask(Subtask subtask) {
        super.updateSubtask(subtask);
        save();
    }

    @Override
    public void deleteSubtaskById(int id) {
        super.deleteSubtaskById(id);
        save();
    }

    @Override
    public void deleteEpicById(int id) {
        super.deleteEpicById(id);
        save();
    }

    @Override
    public void deleteTaskById(int id) {
        super.deleteTaskById(id);
        save();
    }

    @Override
    public void clearSubtasks() {
        super.clearSubtasks();
        save();
    }

    @Override
    public void clearEpics() {
        super.clearEpics();
        save();
    }

    @Override
    public void clearTasks() {
        super.clearTasks();
        save();
    }

    @Override
    public Task getTask(int id) {
        Task result = super.getTask(id);
        save();
        return result;
    }

    @Override
    public Epic getEpic(int id) {
        Epic result = super.getEpic(id);
        save();
        return result;
    }

    @Override
    public Subtask getSubtask(int id) {
        Subtask result = super.getSubtask(id);
        save();
        return result;
    }

    public void save() {

        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {

                writer.write("id,type,name,status,description,epic");
                writer.newLine();

            for (Task task : tasks.values()) {
                writer.write(toCsvString(task));
                writer.newLine();
            }

            for (Epic epic : epics.values()) {
                writer.write(toCsvString(epic));
                writer.newLine();
            }

            for (Subtask subtask : subtasks.values()) {
                writer.write(toCsvString(subtask));
                writer.newLine();
            }

            writer.newLine();

            StringJoiner sj = new StringJoiner(",");
            for (Task n : historyManager.getHistory()) {
                sj.add(String.valueOf(n.getId())); // sj.add("" + n.getId()) - это написал сам, но хуже (создает лишние строки)
            }
            writer.write(sj.toString());

        } catch (IOException e) {
            throw new ManagerSaveException("Ошибка при записи в файл: " + file.getName(), e);
        }
    }

    private String toCsvString(Task task) {
        String line = String.format("%d,%s,\"%s\",%s,\"%s\"", // лучшие использовать StringBuilder
                task.getId(),
                task.getType(),
                task.getName(),
                task.getStatus(),
                task.getDescription()
        );

        if (task instanceof Subtask) {
            line += "," + ((Subtask) task).getEpicId();
        }

        return line;
    }

    public static Task fromString(String value) {
        String[] split = value.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)"); // нашел в интернете, игнорирует запятые в кавычках

        if (split.length < 5) return null;

        int id = Integer.parseInt(split[0]);
        String name = split[2].replace("\"", "");
        String description = split[4].replace("\"", "");
        Status status = Status.valueOf(split[3]);
        TypeOfTask type = TypeOfTask.valueOf(split[1]);

        if (type == TypeOfTask.TASK) {
            return new Task(id, name, description, status, type);
        } else if (type == TypeOfTask.EPIC) {
            return new Epic(id, name, description, status);
        } else {
            return new Subtask(id, name, description,status, Integer.parseInt(split[5]));
        }
    }

    public static List<Integer> fromStringHistory(String value) {

        if (value == null || value.isBlank()) return Collections.emptyList();

        String[] split = value.split(",");


        List<Integer> idsOfWatchedTasks = new ArrayList<>();

        for (String n : split) {
            idsOfWatchedTasks.add(Integer.parseInt(n.trim())); // trim - хороший тон
        }
        return idsOfWatchedTasks;
    }

    public static FileBackedTasksManager loadFromFile(File file) throws IOException {

        HistoryManager history = Managers.getDefaultHistory();
        FileBackedTasksManager manager = new FileBackedTasksManager(file, history);

        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            if (!reader.ready()) return manager;

            String line;

            reader.readLine();
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) {
                    break;
                }

                Task task = fromString(line);
/**
 *                Так предложил сам IntellijIDEA
 *                switch (task) {
 *                     case null -> {
 *                         continue; // пропускаем эту и идем дальше
 *                     }
 *                     case Epic epic -> manager.epics.put(task.getId(), epic);
 *                     case Subtask subtask -> manager.subtasks.put(task.getId(), subtask);
 *                     default -> manager.tasks.put(task.getId(), task);
 *                 }
 */
                if (task == null) { // пропускаем эту и идем дальше
                    continue;
                }

                if (task instanceof Epic) {
                    manager.epics.put(task.getId(), (Epic) task);
                } else if (task instanceof Subtask) {
                    manager.subtasks.put(task.getId(), (Subtask) task);
                } else {
                    manager.tasks.put(task.getId(), task);
                }

                if (task.getId() > manager.taskId) { // обновляем поле taskId
                    manager.taskId = task.getId();
                }
            }

            for (Subtask n : manager.subtasks.values()) { // добавляем в subtasksId id подазадач
                int epicId = n.getEpicId();
                Epic epic = manager.epics.get(epicId);

                if (epic != null) {
                    epic.addSubtasksId(n.getId());
                }
            }

            String historyLine = reader.readLine();
            while (historyLine != null && historyLine.isBlank()) { // проверка на несколько пустых строк
                historyLine = reader.readLine();
            }

            if (historyLine != null) {
                for (Integer id : fromStringHistory(historyLine)) {
                    Task task = manager.tasks.get(id);
                    Epic epic = manager.epics.get(id);
                    Subtask subtask = manager.subtasks.get(id);

                    if (task != null) {
                        manager.historyManager.add(task);
                    } else if (epic != null) {
                        manager.historyManager.add(epic);
                    } else if (subtask != null) {
                        manager.historyManager.add(subtask);
                    }
                }
            }

        } catch (IOException e) {
            throw new ManagerSaveException("Ошибка чтения файла", e);
        }
        return manager;
    }
}
