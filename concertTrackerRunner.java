import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.io.File;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.*;

public class concertTrackerRunner {

    public static void main(String[] args) {

        // Create the main frame
        JFrame appFrame = new JFrame("California Concert Tracker");
        appFrame.setSize(500, 500);
        appFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    // In-memory storage for bands and their concerts
    Map<String, List<String>> bandConcerts = new LinkedHashMap<>();

        // Create a panel to hold components (left side)
    JPanel controlPanel = new JPanel();
    controlPanel.setLayout(new GridLayout(7, 1, 10, 10)); // rows increased to fit new controls

        // Add a label
        JLabel titleLabel = new JLabel("Welcome to the California Concert Tracker!", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
    controlPanel.add(titleLabel);

    // Add a text field for band name input and button to add a band
    JTextField bandInput = new JTextField();
    bandInput.setToolTipText("Enter your band name");
    controlPanel.add(bandInput);

    JButton addBandButton = new JButton("Add Band");
    controlPanel.add(addBandButton);

    // Add a selector for bands (will be populated as bands are added)
    JComboBox<String> bandSelector = new JComboBox<>();
    bandSelector.setPrototypeDisplayValue("Select a band...");
    bandSelector.setEnabled(false);

    // Image label to show the band's image next to the selector
    JLabel bandImageLabel = new JLabel();
    // initialize with the default image
    updateBandImage(bandImageLabel, null);

    // Put selector and image on the same row
    JPanel bandRow = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
    bandRow.add(new JLabel("Band:"));
    bandRow.add(bandSelector);
    bandRow.add(bandImageLabel);
    controlPanel.add(bandRow);

    // Add a text field for concert input and a button to add the concert to the selected band
    JTextField concertInput = new JTextField();
    concertInput.setToolTipText("Enter the name/date of a concert (e.g. House Of Blues San Diego - 07/04/2026)");
    controlPanel.add(concertInput);

    JButton addConcertButton = new JButton("Add Concert to Band");
    controlPanel.add(addConcertButton);

        // Add a text area to display the list of concerts
        JTextArea concertList = new JTextArea();
        concertList.setEditable(false);
        concertList.setBorder(BorderFactory.createLineBorder(Color.BLACK));
    controlPanel.add(new JScrollPane(concertList)); // Add scroll functionality

        // Add action listener to Add Band button
        addBandButton.addActionListener(e -> {
            String bandName = bandInput.getText().trim();
            if (bandName.isEmpty()) {
                JOptionPane.showMessageDialog(appFrame, "Please enter a band name.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (bandConcerts.containsKey(bandName)) {
                JOptionPane.showMessageDialog(appFrame, "That band already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            bandConcerts.put(bandName, new ArrayList<>());
            bandSelector.addItem(bandName);
            bandSelector.setEnabled(true);
            bandSelector.setSelectedItem(bandName);
            bandInput.setText("");
            // update the image for the newly added band
            updateBandImage(bandImageLabel, bandName);
            refreshDisplay(concertList, bandConcerts);
        });

        // Update image whenever a different band is selected
        bandSelector.addActionListener(e -> {
            Object sel = bandSelector.getSelectedItem();
            String name = sel == null ? null : sel.toString();
            updateBandImage(bandImageLabel, name);
        });

        // Add action listener to Add Concert button
        addConcertButton.addActionListener(e -> {
            String concertName = concertInput.getText().trim();
            if (concertName.isEmpty()) {
                JOptionPane.showMessageDialog(appFrame, "Please enter a concert name and date!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Object selected = bandSelector.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(appFrame, "Please add and select a band first.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String bandName = selected.toString();
            List<String> concerts = bandConcerts.get(bandName);
            if (concerts == null) {
                concerts = new ArrayList<>();
                bandConcerts.put(bandName, concerts);
            }
            concerts.add(concertName);
            concertInput.setText("");
            refreshDisplay(concertList, bandConcerts);
        });

        // Create a container with BorderLayout and add the control panel
        JPanel container = new JPanel(new java.awt.BorderLayout(10,10));
        container.add(controlPanel, java.awt.BorderLayout.CENTER);

        // Add the container to the frame
        appFrame.add(container);

        // Make the frame visible
        appFrame.setVisible(true);

        // Add an icon to the frame
        ImageIcon logo = new ImageIcon("ryowlicon.png"); // Replace with the actual path to your image
        appFrame.setIconImage(logo.getImage());

    }

    // Helper to refresh the display area with current bands and concerts
    private static void refreshDisplay(JTextArea area, Map<String, List<String>> bandConcerts) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<String>> e : bandConcerts.entrySet()) {
            sb.append(e.getKey()).append(":\n");
            List<String> concerts = e.getValue();
            if (concerts == null || concerts.isEmpty()) {
                sb.append("  (no concerts yet)\n");
            } else {
                for (String c : concerts) {
                    sb.append("  - ").append(c).append("\n");
                }
            }
            sb.append("\n");
        }
        area.setText(sb.toString());
    }

    // Helper to update the band's image label. If bandName is null or no specific image
    // exists, load the default band-no-name.jpg fallback.
    private static void updateBandImage(JLabel label, String bandName) {
        String filename = "band-no-name.jpg";
        if (bandName != null && !bandName.trim().isEmpty()) {
            // try a file named like the band (spaces replaced)
            String simple = bandName.trim().replaceAll("\\s+", "-").toLowerCase();
            String candidate = simple + ".jpg";
            File f = new File(candidate);
            if (f.exists()) {
                filename = candidate;
            }
        }

        ImageIcon icon = new ImageIcon(filename);
        if (icon.getIconWidth() > 0) {
            Image scaled = icon.getImage().getScaledInstance(64, 64, java.awt.Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(scaled));
            label.setText("");
        } else {
            // clear icon and show placeholder text
            label.setIcon(null);
            label.setText("[no image]");
        }
    }
}
