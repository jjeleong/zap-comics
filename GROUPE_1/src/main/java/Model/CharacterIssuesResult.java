package Model;

import java.util.List;

/*Class encapsulating the issue and character types*/

public class CharacterIssuesResult {
    private ComicCharacter character;
    private List<Issue> issues;

    public CharacterIssuesResult(ComicCharacter character, List<Issue> issues) {
        this.character = character;
        this.issues = issues;
    }

    public ComicCharacter getCharacter() {
        return character;
    }

    public void setCharacter(ComicCharacter character) {
        this.character = character;
    }

    public List<Issue> getIssues() {
        return issues;
    }

    public void setIssues(List<Issue> issues) {
        this.issues = issues;
    }
}
