import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TodoListGUI extends JFrame {

    static class TaskItem {
        String title;
        boolean completed;

        TaskItem(String title) {
            this.title = title;
            this.completed = false;
        }

        @Override
        public String toString() {
            return (completed ? "[✓] " : "[ ] ") + title;
        }
    }

    private final List<TaskItem> allTasks = new ArrayList<>();
    private final DefaultListModel<TaskItem> listModel = new DefaultListModel<>();
    private final JList<TaskItem> taskList = new JList<>(listModel);
    private final JTextField taskInput = new JTextField();
    private final JLabel statusLabel = new JLabel("Toplam: 0 | Tamamlanan: 0");
    private String currentFilter = "ALL";

    public TodoListGUI() {
        super("Java Görev Yöneticisi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 480);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Üst giriş paneli
        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        JButton addButton = new JButton("Ekle");
        inputPanel.add(taskInput, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.EAST);

        // Filtre paneli
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton allBtn = new JButton("Tümü");
        JButton activeBtn = new JButton("Aktif");
        JButton doneBtn = new JButton("Tamamlanan");
        filterPanel.add(allBtn);
        filterPanel.add(activeBtn);
        filterPanel.add(doneBtn);

        JPanel topContainer = new JPanel(new BorderLayout(0, 8));
        topContainer.add(inputPanel, BorderLayout.NORTH);
        topContainer.add(filterPanel, BorderLayout.SOUTH);

        // Liste görünümü
        taskList.setFont(new Font("SansSerif", Font.PLAIN, 15));
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(taskList);

        // Alt işlem butonları
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton toggleBtn = new JButton("Tamamla / Geri Al");
        JButton deleteBtn = new JButton("Sil");
        actionPanel.add(toggleBtn);
        actionPanel.add(deleteBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        bottomPanel.add(actionPanel, BorderLayout.EAST);

        root.add(topContainer, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        root.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(root);

        // Olay dinleyicileri
        addButton.addActionListener(e -> addTask());
        taskInput.addActionListener(e -> addTask());

        toggleBtn.addActionListener(e -> {
            TaskItem selected = taskList.getSelectedValue();
            if (selected != null) {
                selected.completed = !selected.completed;
                refreshList();
            }
        });

        deleteBtn.addActionListener(e -> {
            TaskItem selected = taskList.getSelectedValue();
            if (selected != null) {
                allTasks.remove(selected);
                refreshList();
            }
        });

        allBtn.addActionListener(e -> { currentFilter = "ALL"; refreshList(); });
        activeBtn.addActionListener(e -> { currentFilter = "ACTIVE"; refreshList(); });
        doneBtn.addActionListener(e -> { currentFilter = "DONE"; refreshList(); });
    }

    private void addTask() {
        String text = taskInput.getText().trim();
        if (text.isEmpty()) return;
        allTasks.add(new TaskItem(text));
        taskInput.setText("");
        refreshList();
    }

    private void refreshList() {
        listModel.clear();
        int completedCount = 0;
        for (TaskItem item : allTasks) {
            if (item.completed) completedCount++;
            boolean include = "ALL".equals(currentFilter)
                    || ("ACTIVE".equals(currentFilter) && !item.completed)
                    || ("DONE".equals(currentFilter) && item.completed);
            if (include) {
                listModel.addElement(item);
            }
        }
        statusLabel.setText("Toplam: " + allTasks.size() + " | Tamamlanan: " + completedCount);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TodoListGUI().setVisible(true));
    }
}
