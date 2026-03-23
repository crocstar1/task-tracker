//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() {

    TaskManager manager = Managers.getDefault();
    Task task = new Task("test", "opis):", Status.NEW);
    manager.createTask(task);
    System.out.println(manager.getTasks());
}
