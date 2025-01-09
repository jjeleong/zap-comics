package View.Utilities;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import Controller.BDD.Rating;

public class RatingPanel extends JPanel {
    private int currentRating = 0;
    private int maxStars = 5;
    private JLabel[] stars;
    private int userId;
    private int comicId;

    public RatingPanel(int userId, int comicId) {
        this.userId = userId;
        this.comicId = comicId;
        
        // Utilisation d'un espacement plus petit entre les étoiles
        setLayout(new FlowLayout(FlowLayout.LEFT, 2, 0)); // espacement horizontal réduit
        setBackground(new Color(45, 45, 45));

        stars = new JLabel[maxStars];
        for (int i = 0; i < maxStars; i++) {
            stars[i] = new JLabel("☆");
            stars[i].setForeground(Color.YELLOW);
            
            // Réduction de la taille de la police
            stars[i].setFont(new Font("Dialog", Font.PLAIN, 16)); // Taille de police réduite
            final int starIndex = i;
            
            stars[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    setRating(starIndex + 1);
                    saveRating();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    updateStars(starIndex + 1);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    updateStars(currentRating);
                }
            });
            add(stars[i]);
        }
    }

    private void updateStars(int rating) {
        for (int i = 0; i < maxStars; i++) {
            stars[i].setText(i < rating ? "★" : "☆");
        }
    }

    private void setRating(int rating) {
        currentRating = rating;
        updateStars(rating);
    }

    private void saveRating() {
        Rating ratingController = new Rating();
        ratingController.addRating(userId, comicId, currentRating);
    }
}
