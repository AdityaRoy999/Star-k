package com.example.constellation.client;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ConstellationClientApp extends JFrame {
    private final ApiClient apiClient = new ApiClient(System.getenv().getOrDefault("API_BASE_URL", "http://localhost:8080"));
    private final IdeaListModel listModel = new IdeaListModel();
    private final JList<Idea> ideaList = new JList<>(listModel);
    private final JTextField titleField = new JTextField();
    private final JTextField categoryField = new JTextField("General");
    private final JComboBox<String> moodBox = new JComboBox<>(new String[]{"Curious", "Inventive", "Calm", "Bold", "Playful", "Urgent"});
    private final JSlider prioritySlider = new JSlider(1, 5, 3);
    private final JTextArea noteArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("Backend: checking...");
    private final JTextArea detailsArea = new JTextArea();

    public ConstellationClientApp() {
        super("Idea Constellation");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 680));
        setLocationByPlatform(true);
        buildUi();
        refreshIdeas();
        new Timer(15000, event -> refreshIdeas()).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ConstellationClientApp().setVisible(true));
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));
        root.setBackground(new Color(246, 247, 249));
        setContentPane(root);

        JLabel heading = new JLabel("Idea Constellation");
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        JLabel subheading = new JLabel("Capture sparks, rank them, and move the promising ones into orbit.");
        subheading.setForeground(new Color(82, 91, 105));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleBlock = new JPanel(new BorderLayout(0, 2));
        titleBlock.setOpaque(false);
        titleBlock.add(heading, BorderLayout.NORTH);
        titleBlock.add(subheading, BorderLayout.SOUTH);
        header.add(titleBlock, BorderLayout.WEST);
        statusLabel.setForeground(new Color(62, 90, 126));
        header.add(statusLabel, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(12, 0));
        content.setOpaque(false);
        root.add(content, BorderLayout.CENTER);

        content.add(buildFormPanel(), BorderLayout.WEST);
        content.add(buildListPanel(), BorderLayout.CENTER);
        content.add(buildDetailsPanel(), BorderLayout.EAST);
    }

    private JPanel buildFormPanel() {
        JPanel panel = cardPanel(new Dimension(310, 560));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;

        addLabel(panel, gbc, "New star");
        titleField.setToolTipText("Idea title");
        addField(panel, gbc, "Title", titleField);
        addField(panel, gbc, "Category", categoryField);
        addField(panel, gbc, "Mood", moodBox);

        prioritySlider.setMajorTickSpacing(1);
        prioritySlider.setPaintLabels(true);
        prioritySlider.setPaintTicks(true);
        addField(panel, gbc, "Priority", prioritySlider);

        noteArea.setRows(9);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        addField(panel, gbc, "Note", new JScrollPane(noteArea));

        JButton createButton = new JButton("Add Star");
        createButton.addActionListener(this::createIdea);
        gbc.gridy++;
        gbc.insets = new Insets(12, 6, 6, 6);
        panel.add(createButton, gbc);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(event -> refreshIdeas());
        gbc.gridy++;
        gbc.insets = new Insets(4, 6, 6, 6);
        panel.add(refreshButton, gbc);

        gbc.gridy++;
        gbc.weighty = 1;
        panel.add(new JLabel(), gbc);
        return panel;
    }

    private JPanel buildListPanel() {
        JPanel panel = cardPanel(new Dimension(360, 560));
        panel.setLayout(new BorderLayout(0, 10));

        JLabel label = new JLabel("Star Map");
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        panel.add(label, BorderLayout.NORTH);

        ideaList.setCellRenderer(new IdeaRenderer());
        ideaList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ideaList.addListSelectionListener(event -> showSelectedIdea());
        panel.add(new JScrollPane(ideaList), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 3, 0, 3);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JButton seed = new JButton("Seed");
        seed.addActionListener(event -> updateSelectedStatus("SEED"));
        actions.add(seed, gbc);

        JButton orbit = new JButton("Orbit");
        orbit.addActionListener(event -> updateSelectedStatus("ORBIT"));
        actions.add(orbit, gbc);

        JButton launch = new JButton("Launch");
        launch.addActionListener(event -> updateSelectedStatus("LAUNCH"));
        actions.add(launch, gbc);

        JButton delete = new JButton("Delete");
        delete.addActionListener(event -> deleteSelectedIdea());
        actions.add(delete, gbc);

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildDetailsPanel() {
        JPanel panel = cardPanel(new Dimension(290, 560));
        panel.setLayout(new BorderLayout(0, 10));
        JLabel label = new JLabel("Signal");
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        panel.add(label, BorderLayout.NORTH);

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        detailsArea.setText("Select an idea to inspect it.");
        panel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel cardPanel(Dimension preferredSize) {
        JPanel panel = new JPanel();
        panel.setPreferredSize(preferredSize);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(223, 228, 235)),
                new EmptyBorder(12, 12, 12, 12)
        ));
        return panel;
    }

    private void addLabel(JPanel panel, GridBagConstraints gbc, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        panel.add(label, gbc);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, String labelText, Component component) {
        gbc.gridy++;
        JLabel label = new JLabel(labelText);
        label.setForeground(new Color(78, 86, 98));
        panel.add(label, gbc);
        gbc.gridy++;
        panel.add(component, gbc);
    }

    private void createIdea(ActionEvent event) {
        String title = titleField.getText().trim();
        String note = noteArea.getText().trim();
        if (title.isEmpty() || note.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title and note are required.", "Missing details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        IdeaDraft draft = new IdeaDraft(
                title,
                note,
                categoryField.getText().trim().isEmpty() ? "General" : categoryField.getText().trim(),
                String.valueOf(moodBox.getSelectedItem()),
                prioritySlider.getValue()
        );

        runTask("Adding idea...", () -> {
            apiClient.create(draft);
            return apiClient.findAll();
        }, ideas -> {
            titleField.setText("");
            noteArea.setText("");
            listModel.setIdeas(ideas);
            statusLabel.setText("Backend: ready");
        });
    }

    private void refreshIdeas() {
        runTask("Refreshing...", apiClient::findAll, ideas -> {
            listModel.setIdeas(ideas);
            statusLabel.setText("Backend: ready");
            if (!ideas.isEmpty() && ideaList.getSelectedIndex() < 0) {
                ideaList.setSelectedIndex(0);
            }
        });
    }

    private void updateSelectedStatus(String status) {
        Idea selected = ideaList.getSelectedValue();
        if (selected == null) {
            return;
        }
        runTask("Updating status...", () -> {
            apiClient.updateStatus(selected.id(), status);
            return apiClient.findAll();
        }, listModel::setIdeas);
    }

    private void deleteSelectedIdea() {
        Idea selected = ideaList.getSelectedValue();
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete \"" + selected.title() + "\"?", "Delete idea", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        runTask("Deleting...", () -> {
            apiClient.delete(selected.id());
            return apiClient.findAll();
        }, ideas -> {
            listModel.setIdeas(ideas);
            detailsArea.setText("Select an idea to inspect it.");
        });
    }

    private void showSelectedIdea() {
        Idea selected = ideaList.getSelectedValue();
        if (selected == null) {
            return;
        }
        detailsArea.setText("""
                Title: %s
                Category: %s
                Mood: %s
                Priority: %d / 5
                Status: %s
                Created: %s

                %s
                """.formatted(
                selected.title(),
                selected.category(),
                selected.mood(),
                selected.priority(),
                selected.status(),
                selected.createdAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")),
                selected.note()
        ));
    }

    private <T> void runTask(String message, ThrowingSupplier<T> supplier, TaskSuccess<T> success) {
        statusLabel.setText(message);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return supplier.get();
            }

            @Override
            protected void done() {
                try {
                    success.accept(get());
                } catch (Exception ex) {
                    statusLabel.setText("Backend: unavailable");
                    JOptionPane.showMessageDialog(ConstellationClientApp.this, ex.getMessage(), "Request failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    @FunctionalInterface
    private interface ThrowingSupplier<T> {
        T get() throws Exception;
    }

    @FunctionalInterface
    private interface TaskSuccess<T> {
        void accept(T value);
    }

    private record Idea(long id, String title, String note, String category, String mood, int priority, String status, OffsetDateTime createdAt) {
    }

    private record IdeaDraft(String title, String note, String category, String mood, int priority) {
    }

    private static final class IdeaListModel extends javax.swing.AbstractListModel<Idea> {
        private final List<Idea> ideas = new ArrayList<>();

        @Override
        public int getSize() {
            return ideas.size();
        }

        @Override
        public Idea getElementAt(int index) {
            return ideas.get(index);
        }

        void setIdeas(List<Idea> nextIdeas) {
            ideas.clear();
            ideas.addAll(nextIdeas);
            fireContentsChanged(this, 0, Math.max(0, ideas.size() - 1));
        }
    }

    private static final class IdeaRenderer extends javax.swing.DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            Idea idea = (Idea) value;
            label.setText("%s  [%s]  P%d".formatted(idea.title(), idea.status(), idea.priority()));
            label.setBorder(new EmptyBorder(9, 8, 9, 8));
            return label;
        }
    }

    private static final class ApiClient {
        private final String baseUrl;
        private final HttpClient httpClient = HttpClient.newHttpClient();

        ApiClient(String baseUrl) {
            this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        }

        List<Idea> findAll() throws IOException, InterruptedException {
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/ideas")).GET().build();
            HttpResponse<String> response = send(request);
            return JsonIdeas.parseArray(response.body());
        }

        void create(IdeaDraft draft) throws IOException, InterruptedException {
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/ideas"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(toJson(draft), StandardCharsets.UTF_8))
                    .build();
            send(request);
        }

        void updateStatus(long id, String status) throws IOException, InterruptedException {
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/ideas/" + id + "/status"))
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString("{\"status\":\"" + escape(status) + "\"}", StandardCharsets.UTF_8))
                    .build();
            send(request);
        }

        void delete(long id) throws IOException, InterruptedException {
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/ideas/" + id)).DELETE().build();
            send(request);
        }

        private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IOException("Backend returned HTTP " + response.statusCode() + ": " + response.body());
            }
            return response;
        }

        private String toJson(IdeaDraft draft) {
            return """
                    {"title":"%s","note":"%s","category":"%s","mood":"%s","priority":%d}
                    """.formatted(
                    escape(draft.title()),
                    escape(draft.note()),
                    escape(draft.category()),
                    escape(draft.mood()),
                    draft.priority()
            );
        }

        private String escape(String value) {
            return value
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
        }
    }

    private static final class JsonIdeas {
        static List<Idea> parseArray(String json) {
            List<Idea> ideas = new ArrayList<>();
            String trimmed = json == null ? "" : json.trim();
            if (trimmed.length() < 2 || trimmed.equals("[]")) {
                return ideas;
            }
            for (String object : splitObjects(trimmed.substring(1, trimmed.length() - 1))) {
                ideas.add(parseObject(object));
            }
            return ideas;
        }

        private static List<String> splitObjects(String json) {
            List<String> objects = new ArrayList<>();
            int depth = 0;
            int start = 0;
            boolean inString = false;
            boolean escaped = false;
            for (int i = 0; i < json.length(); i++) {
                char ch = json.charAt(i);
                if (escaped) {
                    escaped = false;
                    continue;
                }
                if (ch == '\\') {
                    escaped = true;
                    continue;
                }
                if (ch == '"') {
                    inString = !inString;
                    continue;
                }
                if (!inString) {
                    if (ch == '{') {
                        depth++;
                    } else if (ch == '}') {
                        depth--;
                    } else if (ch == ',' && depth == 0) {
                        objects.add(json.substring(start, i));
                        start = i + 1;
                    }
                }
            }
            objects.add(json.substring(start));
            return objects;
        }

        private static Idea parseObject(String object) {
            return new Idea(
                    Long.parseLong(value(object, "id")),
                    unescape(value(object, "title")),
                    unescape(value(object, "note")),
                    unescape(value(object, "category")),
                    unescape(value(object, "mood")),
                    Integer.parseInt(value(object, "priority")),
                    unescape(value(object, "status")),
                    OffsetDateTime.parse(unescape(value(object, "createdAt")))
            );
        }

        private static String value(String object, String key) {
            String needle = "\"" + key + "\":";
            int keyStart = object.indexOf(needle);
            if (keyStart < 0) {
                throw new IllegalArgumentException("Missing JSON field: " + key);
            }
            int valueStart = keyStart + needle.length();
            while (valueStart < object.length() && Character.isWhitespace(object.charAt(valueStart))) {
                valueStart++;
            }
            if (object.charAt(valueStart) == '"') {
                return readString(object, valueStart + 1);
            }
            int valueEnd = valueStart;
            while (valueEnd < object.length() && ",}".indexOf(object.charAt(valueEnd)) < 0) {
                valueEnd++;
            }
            return object.substring(valueStart, valueEnd).trim();
        }

        private static String readString(String object, int start) {
            StringBuilder builder = new StringBuilder();
            boolean escaped = false;
            for (int i = start; i < object.length(); i++) {
                char ch = object.charAt(i);
                if (escaped) {
                    builder.append('\\').append(ch);
                    escaped = false;
                } else if (ch == '\\') {
                    escaped = true;
                } else if (ch == '"') {
                    return builder.toString();
                } else {
                    builder.append(ch);
                }
            }
            throw new IllegalArgumentException("Unclosed JSON string.");
        }

        private static String unescape(String value) {
            StringBuilder builder = new StringBuilder();
            boolean escaped = false;
            for (int i = 0; i < value.length(); i++) {
                char ch = value.charAt(i);
                if (!escaped) {
                    if (ch == '\\') {
                        escaped = true;
                    } else {
                        builder.append(ch);
                    }
                    continue;
                }
                switch (ch) {
                    case 'n' -> builder.append('\n');
                    case 'r' -> builder.append('\r');
                    case 't' -> builder.append('\t');
                    case '"' -> builder.append('"');
                    case '\\' -> builder.append('\\');
                    default -> builder.append(ch);
                }
                escaped = false;
            }
            return builder.toString();
        }
    }
}
