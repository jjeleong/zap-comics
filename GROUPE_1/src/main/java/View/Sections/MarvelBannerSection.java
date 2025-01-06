package View.Sections;

import javax.swing.*;

import View.Buttons.CTAButton;

import java.awt.*;

public class MarvelBannerSection {

    private CTAButton readNowButton;  

    public JPanel createMarvelBannerSection() {
        JPanel bannerSection = new JPanel(new BorderLayout());
        bannerSection.setBackground(new Color(18, 18, 18));
        bannerSection.setPreferredSize(new Dimension(1200, 500));
        bannerSection.setMaximumSize(new Dimension(1200, 500));

        // Load the background image
        ImageIcon bannerIcon = new ImageIcon("src/resources/marvel-banner.jpg");
        Image img = bannerIcon.getImage();

        // Get original dimensions
        int originalWidth = img.getWidth(null);
        int originalHeight = img.getHeight(null);

        double percentage = 0.8;
        int newWidth = (int) (originalWidth * percentage);
        int newHeight = (int) (originalHeight * percentage);

        // Resize the image
        Image resizedImage = img.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);

        // Set the resized image as the background
        JLabel backgroundLabel = new JLabel(new ImageIcon(resizedImage));
        backgroundLabel.setSize(newWidth, newHeight);
        backgroundLabel.setLayout(new BorderLayout());

        // Badge "IMMORTAL THOR"
        JLabel badge = new JLabel("IMMORTAL THOR");
        badge.setFont(new Font("Arial", Font.BOLD, 12));
        badge.setForeground(Color.WHITE);
        badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        badge.setOpaque(true);
        badge.setBackground(new Color(50, 50, 50, 180));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Title
        JLabel title = new JLabel("THE ROXXON AGE OF MARVEL COMICS BEGINS");
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Initialize the button
        readNowButton = new CTAButton("READ NOW");

        // Panel 
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(300, 50, 50, 50));

        contentPanel.add(badge);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(title);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(readNowButton);

        backgroundLabel.add(contentPanel, BorderLayout.CENTER);
        bannerSection.add(backgroundLabel, BorderLayout.CENTER);

        return bannerSection;
    }


    public CTAButton getReadNowButton() {
        return readNowButton;
    }
}
