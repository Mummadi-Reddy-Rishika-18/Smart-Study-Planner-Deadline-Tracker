package com.smartstudy;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PlannerFrame extends JFrame {
    private static final Color NAVY = new Color(25, 38, 68);
    private static final Color BLUE = new Color(67, 105, 225);
    private static final Color BG = new Color(244, 247, 252);
    private static final Color TEXT = new Color(39, 50,  50);
    private static final Color MUTED = new Color(112, 123, 143);
    private static final Color GREEN = new Color(38, 157, 112);
    private static final Color ORANGE = new Color(225, 145, 48);
    private static final Color RED = new Color(205, 78, 83);

    private final PlannerService service = new PlannerService();
    private final DefaultTableModel taskModel = new DefaultTableModel(
            new Object[]{"Title", "Subject", "Due Date", "Priority", "Status", "ID"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable taskTable = new JTable(taskModel);
    private final DefaultTableModel sessionModel = new DefaultTableModel(
            new Object[]{"Subject", "Date", "Duration (minutes)", "Notes"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable sessionTable = new JTable(sessionModel);

    private JLabel totalValue, completedValue, pendingValue, overdueValue, studyTimeValue;
    private JProgressBar completionBar;
    private JTextArea reportOutput;

    public PlannerFrame() {
        setTitle("Smart Study Planner | Student Workspace");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 680));
        setSize(1120, 760);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        applyGlobalStyle();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.setBackground(Color.WHITE);
        tabs.setForeground(NAVY);
        tabs.addTab("  Dashboard  ", dashboardPanel());
        tabs.addTab("  My Tasks  ", tasksPanel());
        tabs.addTab("  Study Sessions  ", sessionsPanel());
        tabs.addTab("  Progress Report  ", reportPanel());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(headerPanel(), BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.setBorder(new EmptyBorder(0, 0, 12, 0));
        setContentPane(root);
        refreshAll();
    }

    private void applyGlobalStyle() {
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", new Font("SansSerif", Font.BOLD, 13));
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("Table.selectionBackground", new Color(222, 232, 255));
        UIManager.put("Table.selectionForeground", NAVY);
    }

    private JPanel headerPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("SMART STUDY PLANNER");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel subtitle = new JLabel("Plan better. Stay focused. Achieve more.");
        subtitle.setForeground(new Color(195, 207, 232));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        brand.add(title);
        brand.add(Box.createVerticalStrut(5));
        brand.add(subtitle);

        JLabel tag = new JLabel("STUDENT WORKSPACE");
        tag.setForeground(new Color(222, 231, 255));
        tag.setFont(new Font("SansSerif", Font.BOLD, 11));
        tag.setBorder(new CompoundBorder(new LineBorder(new Color(92, 112, 160), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        header.add(brand, BorderLayout.WEST);
        header.add(tag, BorderLayout.EAST);
        return header;
    }

    private JPanel dashboardPanel() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(18, 18));

        JPanel intro = new JPanel();
        intro.setOpaque(false);
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        JLabel heading = sectionTitle("Your study overview");
        JLabel hint = new JLabel("A quick snapshot of your tasks and learning time.");
        hint.setForeground(MUTED);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 13));
        intro.add(heading);
        intro.add(Box.createVerticalStrut(5));
        intro.add(hint);

        JPanel metrics = new JPanel(new GridLayout(2, 2, 16, 16));
        metrics.setOpaque(false);
        totalValue = new JLabel("0");
        completedValue = new JLabel("0");
        pendingValue = new JLabel("0");
        overdueValue = new JLabel("0");
        metrics.add(metricCard("TOTAL TASKS", totalValue, BLUE));
        metrics.add(metricCard("COMPLETED", completedValue, GREEN));
        metrics.add(metricCard("PENDING", pendingValue, ORANGE));
        metrics.add(metricCard("OVERDUE", overdueValue, RED));

        JPanel bottom = new JPanel(new BorderLayout(12, 8));
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(cardBorder());
        JLabel progressTitle = new JLabel("Overall completion");
        progressTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        completionBar = new JProgressBar(0, 100);
        completionBar.setStringPainted(true);
        completionBar.setForeground(BLUE);
        completionBar.setBackground(new Color(232, 237, 247));
        completionBar.setPreferredSize(new Dimension(200, 22));
        studyTimeValue = new JLabel("0 minutes");
        studyTimeValue.setFont(new Font("SansSerif", Font.BOLD, 14));
        studyTimeValue.setForeground(NAVY);
        JPanel progressContent = new JPanel(new BorderLayout(8, 12));
        progressContent.setOpaque(false);
        progressContent.add(progressTitle, BorderLayout.NORTH);
        progressContent.add(completionBar, BorderLayout.CENTER);
        JPanel timeLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        timeLine.setOpaque(false);
        JLabel timeLabel = new JLabel("Total study time: ");
        timeLabel.setForeground(MUTED);
        timeLine.add(timeLabel);
        timeLine.add(studyTimeValue);
        progressContent.add(timeLine, BorderLayout.SOUTH);
        bottom.add(progressContent, BorderLayout.CENTER);

        JButton refresh = primaryButton("Refresh dashboard");
        refresh.addActionListener(e -> refreshAll());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(refresh);

        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setOpaque(false);
        center.add(metrics, BorderLayout.CENTER);
        center.add(bottom, BorderLayout.SOUTH);

        page.add(intro, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private JPanel metricCard(String label, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(cardBorder(), new EmptyBorder(14, 18, 14, 18)));
        JLabel name = new JLabel(label);
        name.setForeground(MUTED);
        name.setFont(new Font("SansSerif", Font.BOLD, 11));
        value.setForeground(accent);
        value.setFont(new Font("SansSerif", Font.BOLD,  30));
        card.add(name, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        JPanel marker = new JPanel();
        marker.setBackground(accent);
        marker.setPreferredSize(new Dimension(5, 34));
        card.add(marker, BorderLayout.WEST);
        return card;
    }

    private JPanel tasksPanel() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(14, 14));
        JPanel top = new JPanel(new BorderLayout(10, 12));
        top.setOpaque(false);
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        labels.add(sectionTitle("Manage your tasks"));
        JLabel note = new JLabel("Add deadlines, set priorities and track what you finish.");
        note.setForeground(MUTED);
        note.setFont(new Font("SansSerif", Font.PLAIN, 13));
        labels.add(Box.createVerticalStrut(4));
        labels.add(note);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tools.setOpaque(false);
        JTextField search = new JTextField(14);
        styleTextField(search);
        JButton find = secondaryButton("Search");
        JButton all = secondaryButton("Show all");
        JButton add = primaryButton("+ Add task");
        JButton edit = secondaryButton("Edit");
        JButton done = secondaryButton("Complete / Undo");
        JButton del = dangerButton("Delete");
        tools.add(search); tools.add(find); tools.add(all);
        tools.add(add); tools.add(edit); tools.add(done); tools.add(del);

        top.add(labels, BorderLayout.NORTH);
        top.add(tools, BorderLayout.SOUTH);
        styleTable(taskTable);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.removeColumn(taskTable.getColumnModel().getColumn(5));

        find.addActionListener(e -> fillTasks(service.search(search.getText())));
        all.addActionListener(e -> { search.setText(""); refreshTasks(); });
        add.addActionListener(e -> taskDialog(null));
        edit.addActionListener(e -> { Task t = selectedTask(); if (t != null) taskDialog(t); });
        done.addActionListener(e -> changeSelected(false));
        del.addActionListener(e -> changeSelected(true));

        page.add(top, BorderLayout.NORTH);
        page.add(tableCard(taskTable), BorderLayout.CENTER);
        return page;
    }

    private JPanel sessionsPanel() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(14, 14));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(sectionTitle("Study sessions"), BorderLayout.WEST);
        JButton add = primaryButton("+ Log study session");
        add.addActionListener(e -> sessionDialog());
        top.add(add, BorderLayout.EAST);
        styleTable(sessionTable);
        page.add(top, BorderLayout.NORTH);
        page.add(tableCard(sessionTable), BorderLayout.CENTER);
        return page;
    }

    private JPanel reportPanel() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(14, 14));
        page.add(sectionTitle("Your progress report"), BorderLayout.NORTH);
        reportOutput = new JTextArea();
        reportOutput.setEditable(false);
        reportOutput.setFont(new Font("Monospaced", Font.PLAIN, 14));
        reportOutput.setForeground(NAVY);
        reportOutput.setBackground(Color.WHITE);
        reportOutput.setBorder(new EmptyBorder(22, 22, 22, 22));
        JButton generate = primaryButton("Generate report");
        generate.addActionListener(e -> generateReport());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(generate);
        page.add(new JScrollPane(reportOutput), BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        generateReport();
        return page;
    }

    private JPanel pagePanel() {
        JPanel p = new JPanel();
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(24, 26, 18, 26));
        return p;
    }

    private JPanel tableCard(JTable table) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(cardBorder());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private Border cardBorder() {
        return new CompoundBorder(new LineBorder(new Color(226, 232, 242), 1, true),
                new EmptyBorder(14, 14, 14, 14));
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 21));
        label.setForeground(NAVY);
        return label;
    }

    private JButton primaryButton(String text) { return styleButton(text, BLUE, Color.WHITE); }
    private JButton secondaryButton(String text) { return styleButton(text, new Color(232, 238, 250), NAVY); }
    private JButton dangerButton(String text) { return styleButton(text, new Color(253, 235, 236), RED); }

    private JButton styleButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 13, 9, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(new CompoundBorder(new LineBorder(new Color(215, 223, 237), 1, true),
                new EmptyBorder(7, 9, 7, 9)));
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(235, 239, 246));
        table.setSelectionBackground(new Color(222, 232, 255));
        table.setSelectionForeground(NAVY);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(239, 243, 250));
        table.getTableHeader().setForeground(NAVY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.setIntercellSpacing(new Dimension(0, 1));
    }

    private void taskDialog(Task old) {
        JTextField title = new JTextField(old == null ? "" : old.getTitle(), 22);
        JTextField subject = new JTextField(old == null ? "" : old.getSubject(), 22);
        JTextField due = new JTextField(old == null ? LocalDate.now().plusDays(7).toString() : old.getDueDate().toString(), 22);
        JTextField desc = new JTextField(old == null ? "" : old.getDescription(), 22);
        JComboBox<String> priority = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        if (old != null) priority.setSelectedItem(old.getPriority());
        JPanel f = new JPanel(new GridLayout(0, 2, 10, 10));
        f.setBorder(new EmptyBorder(12, 12, 12, 12));
        f.add(new JLabel("Task title *")); f.add(title);
        f.add(new JLabel("Subject *")); f.add(subject);
        f.add(new JLabel("Due date (YYYY-MM-DD) *")); f.add(due);
        f.add(new JLabel("Priority")); f.add(priority);
        f.add(new JLabel("Description")); f.add(desc);
        if (JOptionPane.showConfirmDialog(this, f, old == null ? "Add task" : "Edit task",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            LocalDate d = LocalDate.parse(due.getText().trim());
            if (old == null) service.addTask(title.getText(), subject.getText(), desc.getText(), d, (String) priority.getSelectedItem());
            else service.editTask(old.getId(), title.getText(), subject.getText(), desc.getText(), d, (String) priority.getSelectedItem());
            refreshAll();
        } catch (DateTimeParseException ex) { error("Date must use YYYY-MM-DD, for example 2026-12-31."); }
        catch (IllegalArgumentException ex) { error(ex.getMessage()); }
        catch (RuntimeException ex) { error("Could not save task: " + ex.getMessage()); }
    }

    private void sessionDialog() {
        JTextField subject = new JTextField(20);
        JTextField date = new JTextField(LocalDate.now().toString(), 20);
        JTextField minutes = new JTextField("60", 20);
        JTextField notes = new JTextField(20);
        JPanel f = new JPanel(new GridLayout(0, 2, 10, 10));
        f.setBorder(new EmptyBorder(12, 12, 12, 12));
        f.add(new JLabel("Subject *")); f.add(subject);
        f.add(new JLabel("Date (YYYY-MM-DD)")); f.add(date);
        f.add(new JLabel("Duration (1-1440 minutes)")); f.add(minutes);
        f.add(new JLabel("Notes")); f.add(notes);
        if (JOptionPane.showConfirmDialog(this, f, "Log study session",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            service.addSession(subject.getText(), LocalDate.parse(date.getText().trim()),
                    Integer.parseInt(minutes.getText().trim()), notes.getText());
            refreshAll();
        } catch (DateTimeParseException ex) { error("Enter a valid date in YYYY-MM-DD format."); }
        catch (NumberFormatException ex) { error("Duration must be a whole number."); }
        catch (IllegalArgumentException ex) { error(ex.getMessage()); }
        catch (RuntimeException ex) { error("Could not save session: " + ex.getMessage()); }
    }

    private Task selectedTask() {
        int row = taskTable.getSelectedRow();
        if (row < 0) { error("Select a task first."); return null; }
        String id = (String) taskModel.getValueAt(taskTable.convertRowIndexToModel(row), 5);
        return service.getTasks().stream().filter(t -> t.getId().equals(id)).findFirst().orElse(null);
    }

    private void changeSelected(boolean delete) {
        Task t = selectedTask();
        if (t == null) return;
        try {
            if (delete) {
                if (JOptionPane.showConfirmDialog(this, "Delete '" + t.getTitle() + "'?",
                        "Confirm delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                    service.deleteTask(t.getId());
            } else service.toggleCompleted(t.getId());
            refreshAll();
        } catch (RuntimeException ex) { error(ex.getMessage()); }
    }

    private void refreshAll() {
        refreshTasks();
        fillSessions();
        long total = service.getTasks().size();
        long completed = service.completedCount();
        long pending = service.pendingCount();
        long overdue = service.overdueCount();
        int percent = total == 0 ? 0 : (int) Math.round(completed * 100.0 / total);
        if (totalValue != null) totalValue.setText(String.valueOf(total));
        if (completedValue != null) completedValue.setText(String.valueOf(completed));
        if (pendingValue != null) pendingValue.setText(String.valueOf(pending));
        if (overdueValue != null) overdueValue.setText(String.valueOf(overdue));
        if (completionBar != null) {
            completionBar.setValue(percent);
            completionBar.setString(percent + "%");
        }
        if (studyTimeValue != null) {
            long mins = service.totalStudyMinutes();
            studyTimeValue.setText(mins + " minutes (" + String.format("%.1f", mins / 60.0) + " hours)");
        }
        if (reportOutput != null) generateReport();
    }

    private void refreshTasks() { fillTasks(service.getTasks()); }

    private void fillTasks(List<Task> tasks) {
        taskModel.setRowCount(0);
        for (Task t : tasks) taskModel.addRow(new Object[]{
                t.getTitle(), t.getSubject(), t.getDueDate(), t.getPriority(),
                t.isCompleted() ? "Completed" : (t.isOverdue() ? "Overdue" : "Pending"), t.getId()
        });
    }

    private void fillSessions() {
        sessionModel.setRowCount(0);
        for (StudySession s : service.getSessions())
            sessionModel.addRow(new Object[]{s.getSubject(), s.getDate(), s.getDurationMinutes(), s.getNotes()});
    }

    private void generateReport() {
        if (reportOutput == null) return;
        long total = service.getTasks().size();
        long completed = service.completedCount();
        double pct = total == 0 ? 0 : completed * 100.0 / total;
        reportOutput.setText("  SMART STUDY PLANNER  |  PROGRESS REPORT\n"
                + "  ----------------------------------------\n\n"
                + "  Total tasks       : " + total + "\n"
                + "  Completed         : " + completed + "\n"
                + "  Pending           : " + service.pendingCount() + "\n"
                + "  Overdue           : " + service.overdueCount() + "\n"
                + String.format("  Completion rate   : %.1f%%\n", pct)
                + "\n  STUDY ACTIVITY\n"
                + "  ----------------------------------------\n"
                + "  Study sessions    : " + service.getSessions().size() + "\n"
                + "  Total study time  : " + service.totalStudyMinutes() + " minutes"
                + String.format(" (%.1f hours)\n", service.totalStudyMinutes() / 60.0));
        reportOutput.setCaretPosition(0);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Input / Operation Error", JOptionPane.WARNING_MESSAGE);
    }
}
