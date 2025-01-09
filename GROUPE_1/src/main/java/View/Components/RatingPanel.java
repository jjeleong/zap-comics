package View.Components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import View.Utilities.RoundedPanel;  // Utilisation du RoundedPanel existant

public class RatingPanel extends RoundedPanel {
    private int rating = 0;
    private final JLabel[] stars = new JLabel[5];
    private RatingChangeListener listener;

    public interface RatingChangeListener {
        void onRatingChanged(int newRating);
    }

    public RatingPanel() {
        super(15, new Color(45, 45, 45));
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel starsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
        starsPanel.setOpaque(false);

        for (int i = 0; i < 5; i++) {
            stars[i] = new JLabel("☆");
            stars[i].setForeground(new Color(229, 9, 20));  // Couleur rouge ZapComics
            stars[i].setFont(new Font("Dialog", Font.BOLD, 24));
            final int starIndex = i;

            stars[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    setRating(starIndex + 1);
                    if (listener != null) {
                        listener.onRatingChanged(starIndex + 1);
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    showStars(starIndex + 1);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    showStars(rating);
                }
            });

            starsPanel.add(stars[i]);
        }

        add(new JLabel("Noter:  "));
        add(starsPanel);
    }

    public void setRatingChangeListener(RatingChangeListener listener) {
        this.listener = listener;
    }

    public void setRating(int rating) {
        this.rating = rating;
        showStars(rating);
    }

    private void showStars(int count) {
        for (int i = 0; i < stars.length; i++) {
            stars[i].setText(i < count ? "★" : "☆");
        }
    }

    public int getRating() {
        return rating;
    }
}