package Model;
// Classe modélisant un personnage de comic 
public class ComicCharacter {
    private String id;
    private String name;
    private String alias;
    private String firstAppearance;
    private String description;
    private String imageUrl;

    public ComicCharacter(String id, String name, String alias, String firstAppearance, String description, String imageUrl) {
        this.id = id;
        this.name = name;
        this.alias = alias;
        this.firstAppearance = firstAppearance;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAlias() { return alias; }
    public String getFirstAppearance() { return firstAppearance; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAlias(String alias) { this.alias = alias; }
    public void setFirstAppearance(String firstAppearance) { this.firstAppearance = firstAppearance; }
    public void setDescription(String description) { this.description = description; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    @Override
    public String toString() {
        return "Character [ID: " + id + ", Name: " + name + ", Alias: " + alias + ", First Appearance: " + firstAppearance +
               ", Description: " + description + ", Image URL: " + imageUrl + "]";
    }



  
}
