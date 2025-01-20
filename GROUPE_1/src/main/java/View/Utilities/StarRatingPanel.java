package View.Utilities;

import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
// Class to create the rating panel 
public class StarRatingPanel extends JPanel {
    private int currentRating = 0;
    private final int starCount = 5;
    private final ImageIcon emptyStar;
    private final ImageIcon filledStar;
    private final JLabel[] stars;
    private final ImageIcon resizedEmptyStarIcon;
    private final ImageIcon resizedFilledStarIcon;

    public interface RatingCallback {
        void onRatingSelected(int rating);
    }

    public StarRatingPanel(RatingCallback callback) {
        setLayout(new FlowLayout(FlowLayout.CENTER));
        setOpaque(false);

        // Loading icons
        emptyStar = new ImageIcon("src/resources/empty_star.png");
        filledStar = new ImageIcon("src/resources/filled_star.png");

        // Resizing icons
        Image emptyImg = emptyStar.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
        Image filledImg = filledStar.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
        
        resizedEmptyStarIcon = new ImageIcon(emptyImg);
        resizedFilledStarIcon = new ImageIcon(filledImg);

        stars = new JLabel[starCount];
        
        for (int i = 0; i < starCount; i++) {
            final int starIndex = i + 1;
            stars[i] = new JLabel(resizedEmptyStarIcon);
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

	private void setHoverRating(int rating) {
        for (int i = 0; i < starCount; i++) {
            stars[i].setIcon(i < rating ? resizedFilledStarIcon : resizedEmptyStarIcon);
        }
    }

    private void setRating(int rating) {
        currentRating = rating;
        for (int i = 0; i < starCount; i++) {
            stars[i].setIcon(i < rating ? resizedFilledStarIcon : resizedEmptyStarIcon);
        }
    }

    public int getRating() {
        return currentRating;
    }
}