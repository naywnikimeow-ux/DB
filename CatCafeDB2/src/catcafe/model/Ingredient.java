package catcafe.model;

public class Ingredient {
    private String name;//название
    private String unit; // "кг", "л", "шт", "г"
    private double pricePerUnit;//цена 
    private String icon; // эмоджи для отображения
    
    //конструктор
    public Ingredient(String name, String unit, double pricePerUnit, String icon) {
        this.name = name;
        this.unit = unit;
        this.pricePerUnit = pricePerUnit;
        this.icon = icon;
    }
    
    // Геттеры
    public String getName() { return name; }
    public String getUnit() { return unit; }
    public double getPricePerUnit() { return pricePerUnit; }
    public String getIcon() { return icon; }
    
    // Сеттеры
    public void setPricePerUnit(double price) { this.pricePerUnit = price; }
    
    @Override
    public String toString() {
        return icon + " " + name + " (" + pricePerUnit + " монет/" + unit + ")";
    }
    
    // Форматированная строка для пользовательского интерфейса
    public String toDisplayString() {
        return String.format("%s %s - %.1f монет/%s", icon, name, pricePerUnit, unit);
    }
}