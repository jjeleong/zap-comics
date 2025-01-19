package View.Utilities;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import Controller.BDD.CurrentUser;
import Controller.BDD.TagDAO;

public class TagManager {
    private List<String> currentTags;
    private List<String> existingTags;
    private Connection conn;

    public TagManager() {
        this.currentTags = new ArrayList<>();
        this.existingTags = new ArrayList<>();
        this.conn = CurrentUser.getInstance().getConnection();
        loadExistingTags();
    }

    private void loadExistingTags() {
        try {
            existingTags = TagDAO.getAllTags(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<String> getCurrentTags() {
        return currentTags;
    }

    public void setCurrentTags(List<String> tags) {
        this.currentTags = tags;
    }

    public List<String> getExistingTags() {
        return existingTags;
    }

    public void setExistingTags(List<String> tags) {
        this.existingTags = tags;
    }

    public void addTag(String tag) {
        if (!currentTags.contains(tag)) {
            currentTags.add(tag);
        }
    }

    public void removeTag(String tag) {
        currentTags.remove(tag);
    }

    public boolean isExistingTag(String tag) {
        return existingTags.contains(tag);
    }
}
