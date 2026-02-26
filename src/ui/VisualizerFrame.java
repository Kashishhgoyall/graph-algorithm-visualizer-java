package ui;

import algorithms.*;
import controller.AlgorithmController;
import model.TraversalStep;
import model.Graph;
import javax.swing.*;
import java.awt.*;

public class VisualizerFrame extends JFrame {

    private GraphPanel graphPanel;
    private AlgorithmController controller;

    private JComboBox<String> algoCombo;
    private JButton runBtn, stopBtn, clearBtn;
    private JSlider speedSlider;
    private JTextArea traversalArea;
    private JLabel statusLabel;

    public VisualizerFrame() {
        setTitle("Graph Algorithm Visualizer");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        controller = new AlgorithmController();
        graphPanel = new GraphPanel();
        graphPanel.setController(controller);

        add(graphPanel, BorderLayout.CENTER);

        // -------- TOP CONTROL PANEL --------
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));

        algoCombo = new JComboBox<>(new String[]{"BFS", "DFS", "Dijkstra", "Kruskal"});
        runBtn = new JButton("Run");
        stopBtn = new JButton("Stop");
        clearBtn = new JButton("Clear");
        speedSlider = new JSlider(0, 1000, 300);

        top.add(new JLabel("Algorithm:"));
        top.add(algoCombo);
        top.add(runBtn);
        top.add(stopBtn);
        top.add(clearBtn);
        top.add(new JLabel("Speed:"));
        top.add(speedSlider);

        add(top, BorderLayout.NORTH);

        // -------- RIGHT TRAVERSAL PANEL --------
        traversalArea = new JTextArea();
        traversalArea.setEditable(false);
        traversalArea.setFont(new Font("Consolas", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(traversalArea);
        scroll.setPreferredSize(new Dimension(300, 0));

        add(scroll, BorderLayout.EAST);

        // -------- STATUS BAR --------
        statusLabel = new JLabel(" Ready");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(statusLabel, BorderLayout.SOUTH);

        // -------- BUTTON ACTIONS --------
        runBtn.addActionListener(e -> runAlgorithm());
        stopBtn.addActionListener(e -> controller.stop());
        clearBtn.addActionListener(e -> {
            graphPanel.clearGraph();
            traversalArea.setText("");
            statusLabel.setText(" Graph cleared");
        });
    }

    private void runAlgorithm() {
        traversalArea.setText("");

        String algo = (String) algoCombo.getSelectedItem();
        statusLabel.setText(" Running " + algo);

        GraphAlgorithm algorithm = switch (algo) {
            case "DFS" -> new DFSAlgorithm();
            case "Dijkstra" -> new DijkstraAlgorithm();
            case "Kruskal" -> new KruskalAlgorithm();
            default -> new BFSAlgorithm();
        };

        controller.runAlgorithm(
                graphPanel.getGraph(),
                algorithm,
                speedSlider.getValue(),
                () -> {
                    graphPanel.repaint();
                    updateTraversal();
                }
        );
    }

    private void updateTraversal() {
        StringBuilder sb = new StringBuilder();
        for (TraversalStep step : controller.getTraversal()) {
            sb.append(step).append("\n");
        }
        traversalArea.setText(sb.toString());
    }

}