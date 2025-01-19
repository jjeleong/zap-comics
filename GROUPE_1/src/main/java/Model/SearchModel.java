package Model;

import java.util.List;

/*Class to represent the search model
*/
public class SearchModel {
    private String searchText;
	private List<Issue> issues;

    public String getSearchText() {
        return searchText;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }   
   
    public void setIssues(List<Issue> issues) {
        this.issues = issues;
    }

    public List<Issue> getIssues() {
        return issues;
    }
}
