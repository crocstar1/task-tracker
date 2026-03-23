import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class InMemoryTaskManager implements TaskManager {
    protected int taskId; //  сквозная нумерация id
    protected final HistoryManager historyManager;

    protected final HashMap<Integer, Task> tasks = new HashMap<>();
    protected final HashMap<Integer, Epic> epics = new HashMap<>();
    protected final HashMap<Integer, Subtask> subtasks = new HashMap<>();

    public InMemoryTaskManager(HistoryManager historyManager) {
        this.historyManager = historyManager;
    }

    @Override
    public void createTask(Task task) {
        taskId++;
        task.setId(taskId);
        tasks.put(task.getId(), task);
    }

    @Override
    public void createEpic(Epic epic) {
        taskId++;
        epic.setId(taskId);
        epics.put(epic.getId(), epic);
    }

    @Override
    public void createSubtask(Subtask subtask) {
        Epic epic = epics.get(subtask.getEpicId());

        if (epic == null) { // если эпика не существует, то выходим из метода
            System.out.println("Ошибка! Эпика с ID " + subtask.getEpicId() + " не существует!");
            return;
        }

        taskId++;
        subtask.setId(taskId);
        epic.addSubtasksId(subtask.getId());
        subtasks.put(subtask.getId(), subtask);
        calculateEpicStatus(epic);
    }

    @Override
    public void updateTask(Task task) {
        if (task != null && tasks.containsKey(task.getId())) {
            tasks.put(task.getId(), task);
        } else {
            System.out.println("Ошибка! Задача невалидна или ID не найден!");
        }
    }

    @Override
    public void updateEpic(Epic epic) {

        if (epic == null) {
            System.out.println("Ошибка! Передан пустой объект.");
            return;
        }

        Epic savedEpic = epics.get(epic.getId());

        if (savedEpic != null) {
            savedEpic.setName(epic.getName());
            savedEpic.setDescription(epic.getDescription());
        } else {
            System.out.println("Ошибка! Эпика с ID " + epic.getId() + " не существует!");
        }
    }

    @Override
    public void updateSubtask(Subtask subtask) {

        if (subtask == null) {
            System.out.println("Ошибка! Передан пустой объект подзадачи.");
            return;
        }

        Subtask savedSubtask = subtasks.get(subtask.getId()); // Ищем саму подзадачу в базе

        if (savedSubtask == null) {
            System.out.println("Ошибка! Подзадачи с ID " + subtask.getId() + " не существует!");
            return;
        }

        savedSubtask.setName(subtask.getName());
        savedSubtask.setDescription(subtask.getDescription());
        savedSubtask.setStatus(subtask.getStatus());

        Epic epic = epics.get(savedSubtask.getEpicId()); // пересчитываем статус эпика, используя его родной ID из сохраненной подзадачи, а не новой
        if (epic != null) {
            calculateEpicStatus(epic);
        } else {
            System.out.println("Ошибка! Эпика для данной подзадачи не существует!");
        }
    }

    @Override
    public Task getTask(int id) {
        Task task = tasks.get(id);

        if (task != null) {
            historyManager.add(task);
        }
        return task;
    }

    @Override
    public Epic getEpic(int id) {
        Epic epic = epics.get(id);

        if (epic != null) {
            historyManager.add(epic);
        }
        return epic;
    }

    @Override
    public Subtask getSubtask(int id) {
        Subtask subtask = subtasks.get(id);

        if (subtask != null) {
            historyManager.add(subtask);
        }
        return subtask;
    }

    @Override
    public List<Task> getTasks() { // получение списка всех задач
        return new ArrayList<>(tasks.values()); // отдаем копии, защищая внутренние мапы
    }

    @Override
    public List<Epic> getEpics() {
        return new ArrayList<>(epics.values());
    }

    @Override
    public List<Subtask> getSubtasks() {
        return new ArrayList<>(subtasks.values());
    }

    @Override
    public List<Subtask> getSubtasksByEpic(int epicId) {
        Epic epic = epics.get(epicId);
        ArrayList<Subtask> subtasksByEpic = new ArrayList<>();

        if (epic == null) {
            System.out.println("Ошибка! Эпика с ID " + epicId + " не существует!");
        } else {
            for (Integer subtaskId : epic.getSubtasksIds()) {
                Subtask subtask = subtasks.get(subtaskId); // проверка на несостыковку, если Id есть списке эпика, а самой подзадачи в базе нет
                if (subtask != null) {
                    subtasksByEpic.add(subtask);
                }
            }
        }
        return subtasksByEpic;
    }

    @Override
    public void clearTasks() {
        for (Integer n : tasks.keySet()) {
            historyManager.remove(n);
        }
        tasks.clear();
    }

    @Override
    public void clearEpics() {
        for (Integer n : epics.keySet()) {
            historyManager.remove(n);
        }
        for (Integer n : subtasks.keySet()) {
            historyManager.remove(n);
        }
        epics.clear();
        subtasks.clear();
    }

    @Override
    public void clearSubtasks() {
        for (Integer n : subtasks.keySet()) {
            historyManager.remove(n);
        }

        subtasks.clear();
        for (Epic epic : epics.values()) {
            epic.clearSubtasksIds();
            calculateEpicStatus(epic);
        }
    }

    @Override
    public void deleteTaskById(int id) {

        if (tasks.get(id) == null) {
            System.out.println("Ошибка! Задачи с ID " + id + " не существует!");
        } else {
            tasks.remove(id);
            historyManager.remove(id);
        }
    }

    @Override
    public void deleteEpicById(int id) {
        Epic epic = epics.get(id);

        if (epic == null) {
            System.out.println("Ошибка! Эпика с ID " + id + " не существует!");
        } else {
            for (Integer subtask : epic.getSubtasksIds()) {
                subtasks.remove(subtask);
                historyManager.remove(subtask);
            }
            epics.remove(id);
            historyManager.remove(id);
        }
    }

    @Override
    public void deleteSubtaskById(int id) {
        Subtask subtask = subtasks.get(id);

        if (subtask == null) {
            System.out.println("Ошибка! Подзадача №" + id + " не найдена.");
            return;
        }

        int epicId = subtask.getEpicId();
        Epic epic = epics.get(epicId);

        if (epic != null) {
            epic.getSubtasksIds().remove(Integer.valueOf(id));
            calculateEpicStatus(epic);
        }

        subtasks.remove(id);
        historyManager.remove(id);
    }

    @Override
    public List<Task> history() {
        return historyManager.getHistory();
    }

    private void calculateEpicStatus(Epic epic) {
        // приватный, то есть не будет доступен пользователю в main, чтобы соблюсти ТЗ
        // проверяем на пустоту перед циклом
        if (epic.getSubtasksIds().isEmpty()) {
            epic.setStatus(Status.NEW);
            return;
        }

        int countNew = 0;
        int countDone = 0;

        for (Integer id : epic.getSubtasksIds()) {
            Subtask subtask = subtasks.get(id);
            if (subtask == null) continue; // на случай, если она есть в списке у ЭПИКА как то осталасть после удаления
            Status subtaskStatus = subtask.getStatus();

            if (subtaskStatus == Status.IN_PROGRESS) {
                epic.setStatus(Status.IN_PROGRESS);
                return; // сразу выйти из МЕТОДА
            } else if (subtaskStatus == Status.NEW) {
                countNew++;
            } else if (subtaskStatus == Status.DONE) {
                countDone++;
            }
        }

        if (countNew == epic.getSubtasksIds().size()) { // финальная проверка после цикла
            epic.setStatus(Status.NEW);
        } else if (countDone == epic.getSubtasksIds().size()) {
            epic.setStatus(Status.DONE);
        } else {
            epic.setStatus(Status.IN_PROGRESS); // это критично, если 1 new и 1 done,
            // то epic должен стать In progress.
            // В моем старом варианте он не зашел бы ни в один if и оставил старый статус

        }
    }
/*
Метод где выводим в консоль все задачи
    public void getAllTasks() {
        System.out.println(tasks.values());

        for (Epic epic : epics.values()) {
            System.out.println(epic);

            for (Integer subtask : epic.getSubtasksIds()) {
                System.out.println("--->" + subtasks.get(subtask));
            }
        }
        System.out.println();
    }
*/
}