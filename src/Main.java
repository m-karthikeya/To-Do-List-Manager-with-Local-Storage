import model.Task;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Main extends JFrame {
    private List<Task> tasks = new ArrayList<>();
    
    // UI Components
    private DefaultListModel<Task> doFirstModel = new DefaultListModel<>();
    private DefaultListModel<Task> scheduleModel = new DefaultListModel<>();
    private DefaultListModel<Task> delegateModel = new DefaultListModel<>();
    private DefaultListModel<Task> eliminateModel = new DefaultListModel<>();
    
    private JLabel statusLabel;
    private final String FILE_PATH = "data/tasks.csv";

    public Main() {
        setTitle("To-Do List Manager with Local Storage");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- TOP PANEL (Input Form) ---
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add New Task"));
        
        JTextField titleField = new JTextField(15);
        JTextField dateField = new JTextField(10);
        dateField.setText(LocalDate.now().toString());
        JCheckBox urgentCheck = new JCheckBox("Urgent");
        JCheckBox importantCheck = new JCheckBox("Important");
        JButton addButton = new JButton("Add Task");

        inputPanel.add(new JLabel("Task Title:"));
        inputPanel.add(titleField);
        inputPanel.add(new JLabel("Due Date (YYYY-MM-DD):"));
        inputPanel.add(dateField);
        inputPanel.add(urgentCheck);
        inputPanel.add(importantCheck);
        inputPanel.add(addButton);
        add(inputPanel, BorderLayout.NORTH);

        // --- CENTER PANEL (Eisenhower Matrix) ---
        JPanel matrixPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        matrixPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        matrixPanel.add(createListPanel("Do First (Urgent & Important)", doFirstModel, new Color(255, 204, 204)));
        matrixPanel.add(createListPanel("Schedule (Not Urgent & Important)", scheduleModel, new Color(204, 229, 255)));
        matrixPanel.add(createListPanel("Delegate (Urgent & Not Important)", delegateModel, new Color(255, 229, 204)));
        matrixPanel.add(createListPanel("Eliminate (Not Urgent & Not Important)", eliminateModel, new Color(224, 224, 224)));
        add(matrixPanel, BorderLayout.CENTER);

        // --- BOTTOM PANEL (Local Storage Controls) ---
        JPanel storagePanel = new JPanel(new BorderLayout());
        storagePanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton importButton = new JButton("Import Tasks from CSV");
        JButton exportButton = new JButton("Save to Local Storage");
        buttonPanel.add(importButton);
        buttonPanel.add(exportButton);

        statusLabel = new JLabel("Status: Ready.");
        statusLabel.setForeground(Color.BLUE);

        storagePanel.add(buttonPanel, BorderLayout.WEST);
        storagePanel.add(statusLabel, BorderLayout.EAST);
        add(storagePanel, BorderLayout.SOUTH);

        // --- EVENT LISTENERS ---
        addButton.addActionListener(e -> {
            try {
                String title = titleField.getText();
                if(title.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Title cannot be empty.");
                    return;
                }
                LocalDate date = LocalDate.parse(dateField.getText());
                Task t = new Task(title, urgentCheck.isSelected(), importantCheck.isSelected(), date);
                tasks.add(t);
                refreshMatrix();
                titleField.setText("");
                statusLabel.setText("Status: Task added. (Unsaved)");
                statusLabel.setForeground(Color.RED);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD");
            }
        });

        exportButton.addActionListener(e -> saveToLocalStorage());
        importButton.addActionListener(e -> importExternalCSV());

        // Initial Load
        loadFromLocalStorage();
    }

    private JPanel createListPanel(String title, DefaultListModel<Task> model, Color bgColor) {
        JPanel panel = new JPanel(new BorderLayout());
        TitledBorder border = BorderFactory.createTitledBorder(title);
        border.setTitleFont(new Font("Arial", Font.BOLD, 12));
        panel.setBorder(border);
        
        JList<Task> list = new JList<>(model);
        list.setBackground(bgColor);
        addPopupMenu(list); 
        
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        return panel;
    }

    private void addPopupMenu(JList<Task> list) {
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem completeItem = new JMenuItem("Mark as Completed");
        JMenuItem deleteItem = new JMenuItem("Delete Task");

        completeItem.addActionListener(e -> {
            Task selected = list.getSelectedValue();
            if (selected != null) {
                selected.setCompleted(true);
                refreshMatrix();
                statusLabel.setText("Status: Task completed. (Unsaved)");
                statusLabel.setForeground(Color.RED);
            }
        });

        deleteItem.addActionListener(e -> {
            Task selected = list.getSelectedValue();
            if (selected != null) {
                tasks.remove(selected);
                refreshMatrix();
                statusLabel.setText("Status: Task deleted. (Unsaved)");
                statusLabel.setForeground(Color.RED);
            }
        });

        popupMenu.add(completeItem);
        popupMenu.add(deleteItem);

        list.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { showMenu(e); }
            public void mouseReleased(MouseEvent e) { showMenu(e); }
            
            private void showMenu(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    list.setSelectedIndex(list.locationToIndex(e.getPoint())); 
                    if (list.getSelectedIndex() != -1) {
                        popupMenu.show(list, e.getX(), e.getY());
                    }
                }
            }
        });
    }

    private void refreshMatrix() {
        doFirstModel.clear();
        scheduleModel.clear();
        delegateModel.clear();
        eliminateModel.clear();

        tasks.sort(Comparator.comparing(Task::getDueDate));

        for (Task t : tasks) {
            if (t.isUrgent() && t.isImportant()) doFirstModel.addElement(t);
            else if (!t.isUrgent() && t.isImportant()) scheduleModel.addElement(t);
            else if (t.isUrgent() && !t.isImportant()) delegateModel.addElement(t);
            else eliminateModel.addElement(t);
        }
    }

    private void saveToLocalStorage() {
        File directory = new File("data");
        if (!directory.exists()) directory.mkdir();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Task t : tasks) {
                writer.write(t.toCSV());
                writer.newLine();
            }
            statusLabel.setText("Status: Successfully saved " + tasks.size() + " tasks to data/tasks.csv");
            statusLabel.setForeground(new Color(0, 153, 0));
        } catch (IOException ex) {
            statusLabel.setText("Status: Error saving file!");
            statusLabel.setForeground(Color.RED);
        }
    }

    private void loadFromLocalStorage() {
        tasks.clear();
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            statusLabel.setText("Status: No existing local storage found.");
            refreshMatrix();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    boolean isCompleted = parts.length >= 6 && Boolean.parseBoolean(parts[4]);
                    LocalDate date = LocalDate.parse(parts[parts.length - 1]);
                    
                    tasks.add(new Task(parts[0], parts[1], Boolean.parseBoolean(parts[2]), Boolean.parseBoolean(parts[3]), isCompleted, date));
                }
            }
            refreshMatrix();
            statusLabel.setText("Status: Successfully loaded prior session state from Local Storage.");
            statusLabel.setForeground(Color.BLUE);
        } catch (Exception ex) {
            statusLabel.setText("Status: Error loading from local storage.");
            statusLabel.setForeground(Color.RED);
        }
    }

    private void importExternalCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select External To-Do List (CSV)");
        int result = fileChooser.showOpenDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
                String line;
                int count = 0;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    
                    if (parts.length >= 4) {
                        String title = parts[0].trim();
                        LocalDate date = LocalDate.parse(parts[1].trim());
                        boolean isUrgent = Boolean.parseBoolean(parts[2].trim());
                        boolean isImportant = Boolean.parseBoolean(parts[3].trim());
                        tasks.add(new Task(title, isUrgent, isImportant, date));
                        count++;
                    } 
                    else if (parts.length >= 2) {
                        String title = parts[0].trim();
                        LocalDate date = LocalDate.parse(parts[1].trim());
                        tasks.add(new Task(title, false, false, date));
                        count++;
                    }
                }
                refreshMatrix();
                statusLabel.setText("Status: Imported " + count + " new tasks. (Unsaved)");
                statusLabel.setForeground(Color.BLUE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error importing file. Ensure format is: Title, YYYY-MM-DD, Urgent(true/false), Important(true/false)");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}