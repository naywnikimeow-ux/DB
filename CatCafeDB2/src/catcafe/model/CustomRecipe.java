package catcafe.model;

import java.util.HashMap;

public class CustomRecipe extends Recipe {
    private String imagePath; // путь к картинке блюда
    
    //конструктор
    public CustomRecipe(String name, String type, int price, 
                       int preparationTime, int reputationReward, String imagePath) {
        super(name, type, price, preparationTime, reputationReward);//заимствуем у род. класса
        this.imagePath = imagePath;
    }
    
    // Конструктор для быстрого создания
    public CustomRecipe(String name, String type, int price) {
        super(name, type, price, 3, 5);
        this.imagePath = "";
    }
    
    //геттер сеттер
    public String getImagePath() { return imagePath; }
    public void setImagePath(String path) { this.imagePath = path; }
    
    @Override
    public String toString() {
        return String.format("✨ %s (%s) - %d монет [Пользовательский рецепт]", 
                getName(), getType().equals("COFFEE") ? "Кофе" : "Еда", getPrice());
    }
}