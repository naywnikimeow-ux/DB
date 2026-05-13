package catcafe.model;

import java.io.File;
import javafx.scene.image.Image;

public class Customer {
    private String name;//имя
    private Recipe desiredRecipe;//желаемый рецепт
    private boolean isServed;//обслужен ли
    private String emoji;//картинка
    private int chairPosition;//место где сидит
    private String imagePath;//изображение
    
    //конструктор базови
    public Customer(String name, Recipe desiredRecipe) {
        this.name = name;
        this.desiredRecipe = desiredRecipe;
        this.isServed = false;
        this.emoji = "🐱";
        this.chairPosition = 0;
        this.imagePath = "";
    }
    
    // Упрощенный метод: кот просто ушел или нет
    public boolean hasLeft() {
        return false; // Теперь коты не уходят сами, только если их обслужили или отказали
    }
    
    // Обслужить
    public void serve() {
        isServed = true;
    }
    
    public Image getImage() {
        try {
            if (imagePath != null && !imagePath.isEmpty()) {
                return new Image(new File(imagePath).toURI().toString());
            }
        } catch (Exception e) {
            System.out.println("Не удалось загрузить картинку посетителя: " + imagePath);
        }
        return null;
    }
    
    //геттеры и сеттеры
    public String getName() { return name; }
    public Recipe getDesiredRecipe() { return desiredRecipe; }
    public boolean isServed() { return isServed; }
    public String getEmoji() { return emoji; }
    public int getChairPosition() { return chairPosition; }
    public String getImagePath() { return imagePath; }
    
    public void setEmoji(String emoji) { this.emoji = emoji; }
    public void setChairPosition(int position) {this.chairPosition = Math.max(0, Math.min(4, position));}
    public void setImagePath(String path) { this.imagePath = path; }
    
    @Override
    public String toString() {
        String status = isServed ? "Обслужен" : "Ждет";
        return String.format("%s хочет %s - %s", 
                name, desiredRecipe.getName(), status);
    }
}