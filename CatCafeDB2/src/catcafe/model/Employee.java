package catcafe.model;

import java.io.File;
import javafx.scene.image.Image;

public class Employee {
    private String name;//имя
    private String type; // "BARISTA" или "CHEF"
    private int speed;       // 0-100
    private int accuracy;    // 0-100
    private int learnability; // 0-100
    private int salary; //зп
    private String imagePath;
    
    public Employee(String name, String type, int speed, int accuracy, 
                   int learnability, int salary, String imagePath) {
        this.name = name;
        this.type = type;
        this.speed = Math.max(0, Math.min(100, speed));
        this.accuracy = Math.max(0, Math.min(100, accuracy));
        this.learnability = Math.max(0, Math.min(100, learnability));
        this.salary = salary;
        this.imagePath = imagePath;}    
    
    
     // Перегрузка 1: Без imagePath (с дефолтным путем)
    public Employee(String name, String type, int speed, int accuracy, 
                   int learnability, int salary) {
        this(name, type, speed, accuracy, learnability, salary, 
             "images/default_employee.png");
    }
    
    // Перегрузка 2: С дефолтными значениями характеристик
    public Employee(String name, String type) {
        this(name, type, 50, 50, 50, 30000, "images/default_employee.png");
    }
    
    
    // Метод для расчета эффективности
    public double getEfficiency() {
        return (speed * 0.4 + accuracy * 0.4 + learnability * 0.2) / 100.0;}
    
    // Перегрузка: расчет эффективности с указанием весов
    public double getEfficiency(double speedWeight, double accuracyWeight, double learnabilityWeight) {
        double totalWeight = speedWeight + accuracyWeight + learnabilityWeight;
        // Нормализуем веса, если они не суммируются в 1.0
        double normalizedSpeedWeight = speedWeight / totalWeight;
        double normalizedAccuracyWeight = accuracyWeight / totalWeight;
        double normalizedLearnabilityWeight = learnabilityWeight / totalWeight;
        
        return (speed * normalizedSpeedWeight + 
                accuracy * normalizedAccuracyWeight + 
                learnability * normalizedLearnabilityWeight) / 100.0;}
    
    
    
    
    // Цвет для отображения характеристики
    public String getSpeedColor() {
        if (speed >= 80) return "#98FB98"; // зеленый
        if (speed >= 50) return "#FFD700"; // желтый
        return "#FFB6C1";}// розовый
    
    public String getAccuracyColor() {
        if (accuracy >= 80) return "#98FB98";
        if (accuracy >= 50) return "#FFD700";
        return "#FFB6C1";}
    
    
    public String getLearnabilityColor() {
        if (learnability >= 80) return "#98FB98";
        if (learnability >= 50) return "#FFD700";
        return "#FFB6C1";}
    
    
    public Image getImage() {
        try {
            if (imagePath != null && !imagePath.isEmpty()) {
                return new Image(new File(imagePath).toURI().toString());
            }
        } catch (Exception e) {
            System.out.println("Не удалось загрузить картинку: " + imagePath);
        }
        return null; // или возвращаем дефолтную картинку
    }
    
    
    
    // Геттеры
    public String getName() { return name; }
    public String getType() { return type; }
    public int getSpeed() { return speed; }
    public int getAccuracy() { return accuracy; }
    public int getLearnability() { return learnability; }
    public int getSalary() { return salary; }
    public String getImagePath() { return imagePath; }
    
    public void setImagePath(String path) { this.imagePath = path; }
   
    
    
    @Override
    public String toString() {
        return String.format("%s (%s) - Эффективность: %.1f%%", 
                name, type.equals("BARISTA") ? "Бариста" : "Повар", 
                getEfficiency() * 100);
    }
}