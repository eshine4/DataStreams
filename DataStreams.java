import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreams extends JFrame {
    private JTextArea originalText;
    private JTextArea filteredText;
    private JTextField searchField;
    private JButton loadButton;
    private JButton searchButton;
    private JButton quitButton;
    private Path currentFile;

    public DataStreams() {
        setTitle("Data Streams Lab");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        originalText = new JTextArea();
        filteredText = new JTextArea();
        originalText.setEditable(false);
        filteredText.setEditable(false);

        JPanel textPanel = new JPanel(new GridLayout(1, 2));
        textPanel.add(new JScrollPane(originalText));
        textPanel.add(new JScrollPane(filteredText));

        JPanel controlPanel = new JPanel();
        searchField = new JTextField(20);
        loadButton = new JButton("Load File");
        searchButton = new JButton("Search");
        quitButton = new JButton("Quit");

        controlPanel.add(new JLabel("Search:"));
        controlPanel.add(searchField);
        controlPanel.add(loadButton);
        controlPanel.add(searchButton);
        controlPanel.add(quitButton);

        add(controlPanel, BorderLayout.NORTH);
        add(textPanel, BorderLayout.CENTER);

        loadButton.addActionListener(this::loadFile);
        searchButton.addActionListener(this::searchFile);
        quitButton.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private void loadFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile().toPath();
            try (Stream<String> lines = Files.lines(currentFile)) {
                originalText.setText(String.join("\n", lines.collect(Collectors.toList())));
                filteredText.setText("");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading file");
            }
        }
    }

    private void searchFile(ActionEvent e) {
        if (currentFile == null) {
            JOptionPane.showMessageDialog(this, "Load a file first");
            return;
        }
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a search term");
            return;
        }
        try (Stream<String> lines = Files.lines(currentFile)) {
            List<String> results = lines
                    .filter(line -> line.toLowerCase().contains(keyword.toLowerCase()))
                    .collect(Collectors.toList());
            filteredText.setText(String.join("\n", results));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error searching file");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DataStreams::new);
    }
}
