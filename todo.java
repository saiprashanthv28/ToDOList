import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class todo extends JFrame {
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JComboBox<String> priorityFilter;
    private JComboBox<String> statusFilter;
    private JLabel statsLabel;
    
    // Ocean blue color palette
    private final Color OCEAN_BLUE = new Color(0, 105, 148);
    private final Color LIGHT_BLUE = new Color(74, 144, 226);
    private final Color SKY_BLUE = new Color(135, 206, 235);
    private final Color DEEP_BLUE = new Color(0, 82, 122);
    private final Color WHITE = Color.WHITE;
    private final Color LIGHT_GRAY = new Color(240, 240, 240);
    
    // Task management
    private List<Task> tasks;
    private TableRowSorter<DefaultTableModel> sorter;
    
    public todo() {
        tasks = new ArrayList<>();
        initializeUI();
        loadSavedData();
        updateStats();
    }
    
    private void initializeUI() {
        setTitle("📋 Ocean Blue To-Do List ✨");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(SKY_BLUE);
        
        // Main panel with ocean blue gradient effect
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(SKY_BLUE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Control panel
        JPanel controlPanel = createControlPanel();
        mainPanel.add(controlPanel, BorderLayout.CENTER);
        
        // Table panel
        JPanel tablePanel = createTablePanel();
        mainPanel.add(tablePanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(OCEAN_BLUE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("📋 Ocean Blue To-Do List ✨");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        statsLabel = new JLabel("Tasks: 0 | Completed: 0 | Pending: 0");
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statsLabel.setForeground(WHITE);
        statsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(statsLabel, BorderLayout.SOUTH);
        
        return headerPanel;
    }
    
    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBackground(LIGHT_BLUE);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DEEP_BLUE, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Search field
        JLabel searchLabel = new JLabel("🔍 Search:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 12));
        controlPanel.add(searchLabel, gbc);
        
        searchField = new JTextField(15);
        styleTextField(searchField);
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterTable();
            }
        });
        gbc.gridx = 1;
        controlPanel.add(searchField, gbc);
        
        // Category filter
        gbc.gridx = 2;
        JLabel categoryLabel = new JLabel("📂 Category:");
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 12));
        controlPanel.add(categoryLabel, gbc);
        
        gbc.gridx = 3;
        categoryFilter = new JComboBox<>(new String[]{"All", "Work", "Personal", "Shopping", "Health", "Education", "Other"});
        styleComboBox(categoryFilter);
        categoryFilter.addActionListener(e -> filterTable());
        controlPanel.add(categoryFilter, gbc);
        
        // Priority filter
        gbc.gridx = 4;
        JLabel priorityLabel = new JLabel("🎯 Priority:");
        priorityLabel.setFont(new Font("Arial", Font.BOLD, 12));
        controlPanel.add(priorityLabel, gbc);
        
        gbc.gridx = 5;
        priorityFilter = new JComboBox<>(new String[]{"All", "High", "Medium", "Low"});
        styleComboBox(priorityFilter);
        priorityFilter.addActionListener(e -> filterTable());
        controlPanel.add(priorityFilter, gbc);
        
        // Status filter
        gbc.gridx = 6;
        JLabel statusLabel = new JLabel("✅ Status:");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        controlPanel.add(statusLabel, gbc);
        
        gbc.gridx = 7;
        statusFilter = new JComboBox<>(new String[]{"All", "Pending", "Completed"});
        styleComboBox(statusFilter);
        statusFilter.addActionListener(e -> filterTable());
        controlPanel.add(statusFilter, gbc);
        
        // Button panel
        JPanel buttonPanel = createButtonPanel();
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 8;
        gbc.anchor = GridBagConstraints.CENTER;
        controlPanel.add(buttonPanel, gbc);
        
        return controlPanel;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(LIGHT_BLUE);
        
        // Add Task Button
        JButton addButton = createStyledButton("➕ Add Task", OCEAN_BLUE, WHITE);
        addButton.addActionListener(e -> showAddTaskDialog());
        buttonPanel.add(addButton);
        
        // Edit Task Button
        JButton editButton = createStyledButton("✏️ Edit Task", LIGHT_BLUE, WHITE);
        editButton.addActionListener(e -> editSelectedTask());
        buttonPanel.add(editButton);
        
        // Mark Complete Button
        JButton completeButton = createStyledButton("✅ Mark Complete", new Color(34, 139, 34), WHITE);
        completeButton.addActionListener(e -> toggleTaskStatus());
        buttonPanel.add(completeButton);
        
        // Delete Task Button
        JButton deleteButton = createStyledButton("🗑️ Delete Task", new Color(220, 20, 60), WHITE);
        deleteButton.addActionListener(e -> deleteSelectedTask());
        buttonPanel.add(deleteButton);
        
        return buttonPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(SKY_BLUE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DEEP_BLUE, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Table with custom model
        String[] columns = {"ID", "Title", "Description", "Category", "Priority", "Status", "Created Date", "Completed Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        taskTable = new JTable(tableModel);
        styleTable();
        
        // Enable sorting
        sorter = new TableRowSorter<>(tableModel);
        taskTable.setRowSorter(sorter);
        
        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setPreferredSize(new Dimension(1100, 400));
        scrollPane.getViewport().setBackground(WHITE);
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DEEP_BLUE),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        field.setBackground(WHITE);
    }
    
    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        comboBox.setBackground(WHITE);
        comboBox.setBorder(BorderFactory.createLineBorder(DEEP_BLUE));
    }
    
    private JButton createStyledButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(140, 35));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void styleTable() {
        taskTable.setFont(new Font("Arial", Font.PLAIN, 12));
        taskTable.setRowHeight(30);
        taskTable.setGridColor(new Color(200, 200, 200));
        taskTable.setSelectionBackground(LIGHT_BLUE);
        taskTable.setSelectionForeground(WHITE);
        
        // Custom header
        JTableHeader header = taskTable.getTableHeader();
        header.setBackground(OCEAN_BLUE);
        header.setForeground(WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Priority renderer
        taskTable.getColumnModel().getColumn(4).setCellRenderer(new PriorityRenderer());
        
        // Status renderer
        taskTable.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
    }
    
    private class PriorityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                if ("High 🎯".equals(value)) {
                    setBackground(new Color(255, 182, 193)); // Light red
                    setForeground(new Color(139, 0, 0)); // Dark red
                } else if ("Medium 🟡".equals(value)) {
                    setBackground(new Color(255, 255, 224)); // Light yellow
                    setForeground(new Color(255, 140, 0)); // Dark orange
                } else if ("Low 🟢".equals(value)) {
                    setBackground(new Color(240, 255, 240)); // Light green
                    setForeground(new Color(0, 100, 0)); // Dark green
                } else {
                    setBackground(WHITE);
                    setForeground(OCEAN_BLUE);
                }
            }
            
            return comp;
        }
    }
    
    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                if ("Completed ✅".equals(value)) {
                    setBackground(new Color(240, 255, 240)); // Light green
                    setForeground(new Color(0, 100, 0)); // Dark green
                } else {
                    setBackground(new Color(255, 248, 220)); // Light orange
                    setForeground(new Color(139, 69, 19)); // Dark orange
                }
            }
            
            return comp;
        }
    }
    
    private void showAddTaskDialog() {
        TaskDialog dialog = new TaskDialog(this, "➕ Add New Task", null);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Task newTask = dialog.getTask();
            tasks.add(newTask);
            refreshTable();
            updateStats();
            saveTasks();
        }
    }
    
    private void editSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to edit!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = taskTable.convertRowIndexToModel(selectedRow);
        Task task = tasks.get(modelRow);
        
        TaskDialog dialog = new TaskDialog(this, "✏️ Edit Task", task);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Task updatedTask = dialog.getTask();
            tasks.set(modelRow, updatedTask);
            refreshTable();
            updateStats();
            saveTasks();
        }
    }
    
    private void toggleTaskStatus() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to toggle status!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = taskTable.convertRowIndexToModel(selectedRow);
        Task task = tasks.get(modelRow);
        
        task.setCompleted(!task.isCompleted());
        task.setCompletedDate(task.isCompleted() ? LocalDateTime.now() : null);
        
        refreshTable();
        updateStats();
        saveTasks();
    }
    
    private void deleteSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to delete!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this task?", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            int modelRow = taskTable.convertRowIndexToModel(selectedRow);
            tasks.remove(modelRow);
            refreshTable();
            updateStats();
            saveTasks();
        }
    }
    
    private void filterTable() {
        String searchText = searchField.getText().toLowerCase();
        String categoryFilterText = (String) categoryFilter.getSelectedItem();
        String priorityFilterText = (String) priorityFilter.getSelectedItem();
        String statusFilterText = (String) statusFilter.getSelectedItem();
        
        RowFilter<DefaultTableModel, Object> filter = new RowFilter<DefaultTableModel, Object>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                // Search filter
                if (!searchText.isEmpty()) {
                    String title = entry.getStringValue(1).toLowerCase();
                    String description = entry.getStringValue(2).toLowerCase();
                    if (!title.contains(searchText) && !description.contains(searchText)) {
                        return false;
                    }
                }
                
                // Category filter
                if (!"All".equals(categoryFilterText)) {
                    if (!categoryFilterText.equals(entry.getStringValue(3))) {
                        return false;
                    }
                }
                
                // Priority filter
                if (!"All".equals(priorityFilterText)) {
                    String priority = entry.getStringValue(4);
                    if (!priority.contains(priorityFilterText)) {
                        return false;
                    }
                }
                
                // Status filter
                if (!"All".equals(statusFilterText)) {
                    String status = entry.getStringValue(5);
                    boolean isCompleted = status.contains("Completed");
                    if ("Pending".equals(statusFilterText) && isCompleted) {
                        return false;
                    }
                    if ("Completed".equals(statusFilterText) && !isCompleted) {
                        return false;
                    }
                }
                
                return true;
            }
        };
        
        sorter.setRowFilter(filter);
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        
        for (Task task : tasks) {
            Object[] row = {
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getCategory(),
                task.getPriority() + " " + getPriorityEmoji(task.getPriority()),
                task.isCompleted() ? "Completed ✅" : "Pending ⏳",
                task.getCreatedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                task.getCompletedDate() != null ? task.getCompletedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "-"
            };
            tableModel.addRow(row);
        }
    }
    
    private String getPriorityEmoji(String priority) {
        switch (priority) {
            case "High": return "🎯";
            case "Medium": return "🟡";
            case "Low": return "🟢";
            default: return "";
        }
    }
    
    private void updateStats() {
        long total = tasks.size();
        long completed = tasks.stream().filter(Task::isCompleted).count();
        long pending = total - completed;
        
        statsLabel.setText(String.format("Tasks: %d | Completed: %d | Pending: %d", total, completed, pending));
    }
    
    private void loadSavedData() {
        File saveFile = new File("tasks.json");
        if (!saveFile.exists()) {
            loadSampleData();
            return;
        }
        
        try {
            String content = new String(Files.readAllBytes(saveFile.toPath()));
            List<Task> loadedTasks = parseTasksFromJson(content);
            
            if (loadedTasks != null && !loadedTasks.isEmpty()) {
                tasks.clear();
                tasks.addAll(loadedTasks);
                Task.setNextId(getMaxTaskId(tasks) + 1);
                refreshTable();
            } else {
                loadSampleData();
            }
        } catch (Exception e) {
            System.err.println("Error loading saved data: " + e.getMessage());
            loadSampleData();
        }
    }
    
    private void saveTasks() {
        try {
            String jsonContent = generateTasksJson();
            Files.write(Paths.get("tasks.json"), jsonContent.getBytes());
        } catch (Exception e) {
            System.err.println("Error saving tasks: " + e.getMessage());
            // Show a non-intrusive error message
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, 
                    "Warning: Unable to save tasks to file. Changes may not persist.", 
                    "Save Warning", 
                    JOptionPane.WARNING_MESSAGE);
            });
        }
    }
    
    private String generateTasksJson() {
        StringBuilder json = new StringBuilder("[\n");
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            json.append("  {\n");
            json.append("    \"id\": ").append(task.getId()).append(",\n");
            json.append("    \"title\": \"").append(escapeJson(task.getTitle())).append("\",\n");
            json.append("    \"description\": \"").append(escapeJson(task.getDescription())).append("\",\n");
            json.append("    \"category\": \"").append(escapeJson(task.getCategory())).append("\",\n");
            json.append("    \"priority\": \"").append(escapeJson(task.getPriority())).append("\",\n");
            json.append("    \"completed\": ").append(task.isCompleted()).append(",\n");
            json.append("    \"createdDate\": \"").append(task.getCreatedDate().toString()).append("\",\n");
            if (task.getCompletedDate() != null) {
                json.append("    \"completedDate\": \"").append(task.getCompletedDate().toString()).append("\"\n");
            } else {
                json.append("    \"completedDate\": null\n");
            }
            json.append("  }");
            if (i < tasks.size() - 1) json.append(",");
            json.append("\n");
        }
        json.append("]");
        return json.toString();
    }
    
    private List<Task> parseTasksFromJson(String jsonContent) {
        List<Task> parsedTasks = new ArrayList<>();
        
        try {
            // Simple JSON parsing for our specific format
            // Split on task objects (between { and })
            String[] taskBlocks = jsonContent.split("\\},\\s*\\{");
            
            for (String block : taskBlocks) {
                // Clean up the block - add braces if missing and remove extra characters
                block = block.trim();
                if (!block.startsWith("{")) {
                    block = "{" + block;
                }
                if (!block.endsWith("}")) {
                    block = block + "}";
                }
                
                if (block.trim().isEmpty() || block.equals("{}")) continue;
                
                Task task = parseTaskBlock(block);
                if (task != null) {
                    parsedTasks.add(task);
                }
            }
        } catch (Exception e) {
            System.err.println("Error parsing JSON: " + e.getMessage());
            return null;
        }
        
        return parsedTasks;
    }
    
    private Task parseTaskBlock(String block) {
        try {
            Task task = new Task("", "", "", "");
            
            // Extract fields using simple string parsing
            String idStr = extractValue(block, "id");
            task.setId(Integer.parseInt(idStr));
            
            String title = safeExtract(block, "title");
            task.setTitle(title);
            
            String description = safeExtract(block, "description");
            task.setDescription(description);
            
            String category = safeExtract(block, "category");
            task.setCategory(category);
            
            String priority = safeExtract(block, "priority");
            task.setPriority(priority);
            
            String completedStr = extractValue(block, "completed");
            task.setCompleted(Boolean.parseBoolean(completedStr));
            
            String createdDateStr = extractValue(block, "createdDate");
            if (createdDateStr != null && !createdDateStr.equals("null")) {
                task.setCreatedDate(LocalDateTime.parse(createdDateStr));
            }
            
            String completedDateStr = extractValue(block, "completedDate");
            if (completedDateStr != null && !completedDateStr.equals("null")) {
                task.setCompletedDate(LocalDateTime.parse(completedDateStr));
            }
            
            return task;
        } catch (Exception e) {
            System.err.println("Error parsing task block: " + e.getMessage());
            return null;
        }
    }
    
    private String safeExtract(String block, String fieldName) {
        String value = extractValue(block, fieldName);
        return value != null ? value : "";
    }
    
    private String extractValue(String block, String fieldName) {
        // Handle null values first
        String nullPattern = "\"" + fieldName + "\"\\s*:\\s*null";
        java.util.regex.Pattern nullP = java.util.regex.Pattern.compile(nullPattern);
        java.util.regex.Matcher nullM = nullP.matcher(block);
        if (nullM.find()) {
            return "null";
        }
        
        // Handle string values (including empty strings)
        String stringPattern = "\"" + fieldName + "\"\\s*:\\s*\"([^\"]*)\"";
        java.util.regex.Pattern stringP = java.util.regex.Pattern.compile(stringPattern);
        java.util.regex.Matcher stringM = stringP.matcher(block);
        if (stringM.find()) {
            return stringM.group(1).trim();
        }
        
        // Handle boolean values (true/false)
        String booleanPattern = "\"" + fieldName + "\"\\s*:\\s*(true|false)";
        java.util.regex.Pattern booleanP = java.util.regex.Pattern.compile(booleanPattern);
        java.util.regex.Matcher booleanM = booleanP.matcher(block);
        if (booleanM.find()) {
            return booleanM.group(1).trim();
        }
        
        // Handle numeric values (integers)
        String numericPattern = "\"" + fieldName + "\"\\s*:\\s*(\\d+)";
        java.util.regex.Pattern numericP = java.util.regex.Pattern.compile(numericPattern);
        java.util.regex.Matcher numericM = numericP.matcher(block);
        if (numericM.find()) {
            return numericM.group(1).trim();
        }
        
        return null;
    }
    
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    private int getMaxTaskId(List<Task> tasks) {
        return tasks.stream().mapToInt(Task::getId).max().orElse(0);
    }
    
    private void loadSampleData() {
        // Add some sample tasks
        tasks.add(new Task("Complete project documentation", "Write comprehensive documentation for the new feature", "Work", "High"));
        tasks.add(new Task("Buy groceries", "Get milk, bread, eggs, and vegetables", "Shopping", "Medium"));
        tasks.add(new Task("Morning workout", "30 minutes of cardio and strength training", "Health", "Low"));
        tasks.add(new Task("Review code changes", "Review pull requests from team members", "Work", "Medium"));
        tasks.add(new Task("Call dentist", "Schedule annual dental checkup", "Health", "High"));
        tasks.add(new Task("Learn Java Swing", "Study advanced Swing components and layouts", "Education", "Low"));
        
        refreshTable();
        updateStats();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            new todo().setVisible(true);
        });
    }
    
    // Task class
    static class Task {
        private static int nextId = 1;
        private int id;
        private String title;
        private String description;
        private String category;
        private String priority;
        private boolean completed;
        private LocalDateTime createdDate;
        private LocalDateTime completedDate;
        
        public Task(String title, String description, String category, String priority) {
            this.id = nextId++;
            this.title = title;
            this.description = description;
            this.category = category;
            this.priority = priority;
            this.completed = false;
            this.createdDate = LocalDateTime.now();
        }
        
        // Getters and setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean completed) { this.completed = completed; }
        public LocalDateTime getCreatedDate() { return createdDate; }
        public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
        public LocalDateTime getCompletedDate() { return completedDate; }
        public void setCompletedDate(LocalDateTime completedDate) { this.completedDate = completedDate; }
        
        public static void setNextId(int nextId) {
            Task.nextId = nextId;
        }
    }
    
    // Task Dialog for adding/editing tasks
    static class TaskDialog extends JDialog {
        private JTextField titleField;
        private JTextArea descriptionArea;
        private JComboBox<String> categoryCombo;
        private JComboBox<String> priorityCombo;
        private boolean confirmed = false;
        private Task task;
        
        public TaskDialog(JFrame parent, String title, Task task) {
            super(parent, title, true);
            this.task = task;
            initializeUI();
            
            if (task != null) {
                loadTaskData();
            }
        }
        
        private void initializeUI() {
            setSize(500, 400);
            setLocationRelativeTo(getParent());
            getContentPane().setBackground(new Color(135, 206, 235));
            
            JPanel mainPanel = new JPanel(new GridBagLayout());
            mainPanel.setBackground(new Color(135, 206, 235));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.anchor = GridBagConstraints.WEST;
            
            // Title
            gbc.gridx = 0; gbc.gridy = 0;
            JLabel titleLabel = new JLabel("📝 Title:");
            titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
            mainPanel.add(titleLabel, gbc);
            
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
            titleField = new JTextField(20);
            styleTextField(titleField);
            mainPanel.add(titleField, gbc);
            
            // Description
            gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
            JLabel descLabel = new JLabel("📋 Description:");
            descLabel.setFont(new Font("Arial", Font.BOLD, 12));
            mainPanel.add(descLabel, gbc);
            
            gbc.gridx = 1; gbc.gridy = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
            descriptionArea = new JTextArea(5, 20);
            descriptionArea.setFont(new Font("Arial", Font.PLAIN, 12));
            descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 82, 122)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
            ));
            descriptionArea.setBackground(Color.WHITE);
            JScrollPane scrollPane = new JScrollPane(descriptionArea);
            mainPanel.add(scrollPane, gbc);
            
            // Category
            gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0; gbc.weighty = 0;
            JLabel categoryLabel = new JLabel("📂 Category:");
            categoryLabel.setFont(new Font("Arial", Font.BOLD, 12));
            mainPanel.add(categoryLabel, gbc);
            
            gbc.gridx = 1; gbc.gridy = 2;
            categoryCombo = new JComboBox<>(new String[]{"Work", "Personal", "Shopping", "Health", "Education", "Other"});
            styleComboBox(categoryCombo);
            mainPanel.add(categoryCombo, gbc);
            
            // Priority
            gbc.gridx = 0; gbc.gridy = 3;
            JLabel priorityLabel = new JLabel("🎯 Priority:");
            priorityLabel.setFont(new Font("Arial", Font.BOLD, 12));
            mainPanel.add(priorityLabel, gbc);
            
            gbc.gridx = 1; gbc.gridy = 3;
            priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
            styleComboBox(priorityCombo);
            mainPanel.add(priorityCombo, gbc);
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            buttonPanel.setBackground(new Color(135, 206, 235));
            
            JButton saveButton = createStyledButton("💾 Save", new Color(0, 105, 148), Color.WHITE);
            saveButton.addActionListener(e -> saveTask());
            buttonPanel.add(saveButton);
            
            JButton cancelButton = createStyledButton("❌ Cancel", new Color(220, 20, 60), Color.WHITE);
            cancelButton.addActionListener(e -> dispose());
            buttonPanel.add(cancelButton);
            
            mainPanel.add(buttonPanel, gbc);
            
            add(mainPanel);
        }
        
        private void styleTextField(JTextField field) {
            field.setFont(new Font("Arial", Font.PLAIN, 12));
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 82, 122)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
            ));
            field.setBackground(Color.WHITE);
        }
        
        private void styleComboBox(JComboBox<String> comboBox) {
            comboBox.setFont(new Font("Arial", Font.PLAIN, 12));
            comboBox.setBackground(Color.WHITE);
            comboBox.setBorder(BorderFactory.createLineBorder(new Color(0, 82, 122)));
        }
        
        private JButton createStyledButton(String text, Color bgColor, Color textColor) {
            JButton button = new JButton(text);
            button.setBackground(bgColor);
            button.setForeground(textColor);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setBorder(BorderFactory.createRaisedBevelBorder());
            button.setFocusPainted(false);
            button.setPreferredSize(new Dimension(100, 35));
            
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setBackground(bgColor.darker());
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    button.setBackground(bgColor);
                }
            });
            
            return button;
        }
        
        private void loadTaskData() {
            titleField.setText(task.getTitle());
            descriptionArea.setText(task.getDescription());
            categoryCombo.setSelectedItem(task.getCategory());
            priorityCombo.setSelectedItem(task.getPriority());
        }
        
        private void saveTask() {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String category = (String) categoryCombo.getSelectedItem();
            String priority = (String) priorityCombo.getSelectedItem();
            
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a title!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (task == null) {
                task = new Task(title, description, category, priority);
            } else {
                task.setTitle(title);
                task.setDescription(description);
                task.setCategory(category);
                task.setPriority(priority);
            }
            
            confirmed = true;
            dispose();
        }
        
        public boolean isConfirmed() {
            return confirmed;
        }
        
        public Task getTask() {
            return task;
        }
    }
}
