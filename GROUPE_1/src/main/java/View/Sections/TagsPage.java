package View.Sections;

import javax.swing.*;
import java.awt.*;

public class TagsPage extends JPanel {
    public TagsPage() {
        setLayout(new BorderLayout());
        setBackground(new Color(18, 18, 18));
        
        JLabel titleLabel = new JLabel("Tags List");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        add(titleLabel, BorderLayout.NORTH);
    }
}
