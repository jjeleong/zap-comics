package View;

import javax.swing.*;
import java.awt.*;

public class RecommendedSection {

    public JPanel createRecommendedSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));

        // Title for the section
        JLabel titleLabel = new JLabel("Recommended for you");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        section.add(titleLabel);

        return section;
    }
}
