package View.Utilities;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StarRatingPanel extends JPanel {
    private int rating = 0;
    private int hoverRating = 0;
    private final int starCount = 5;
    private final ImageIcon emptyStar;
    private final ImageIcon filledStar;
    private final JLabel[] stars;
    private RatingCallback callback;

    public interface RatingCallback {
        void onRatingSelected(int rating);
    }

    public StarRatingPanel(RatingCallback callback) {
        this.callback = callback;
        setLayout(new FlowLayout(FlowLayout.CENTER));
        setOpaque(false);

        // Chargement des icônes
        emptyStar = new ImageIcon("src/resources/empty_star.png");
        filledStar = new ImageIcon("src/resources/filled_star.png");

        // Redimensionnement des icônes
        Image emptyImg = emptyStar.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
        Image filledImg = filledStar.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
        
        ImageIcon resizedEmptyStar = new ImageIcon(emptyImg);
        ImageIcon resizedFilledStar = new ImageIcon(filledImg);

        stars = new JLabel[starCount];
        
        for (int i = 0; i < starCount; i++) {
            final int starIndex = i + 1;
            stars[i] = new JLabel(resizedEmptyStar);
            stars[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    setRating(starIndex);
                    if (callback != null) {
                        callback.onRatingSelected(starIndex);
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    setHoverRating(starIndex);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setHoverRating(0);
                }
            });
            add(stars[i]);
        }
    }

    public void StarRatingPanel1(RatingCallback callback2) {
		// TODO Auto-generated constructor stub
	}

	private void setRating(int rating) {
        this.rating = rating;
        updateStars();
    }

    private void setHoverRating(int rating) {
        this.hoverRating = rating;
        updateStars();
    }

    private void updateStars() {
        int activeRating = hoverRating > 0 ? hoverRating : rating;
        for (int i = 0; i < starCount; i++) {
            if (i < activeRating) {
                stars[i].setIcon(filledStar);
            } else {
                stars[i].setIcon(emptyStar);
            }
        }
    }

    public int getRating() {
        return rating;
    }
}