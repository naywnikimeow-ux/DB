package catcafe.model;

import java.util.HashMap;

public class Recipe {
    private String name; //Название
    private String type; // "COFFEE" или "FOOD"
    private HashMap<String, Integer> ingredients; // Ингредиент -> количество
    private int price;//цена
    private int preparationTime; // время готовки
    private int reputationReward; //награда репутации
    
    //конструктор
    public Recipe(String name, String type, int price, 
                  int preparationTime, int reputationReward) {
        this.name = name;
        this.type = type;
        this.price = price;
        this.preparationTime = preparationTime;
        this.reputationReward = reputationReward;
        this.ingredients = new HashMap<>();}//инициализация пустого списка ингридиентов
    
    
    // Добавить ингредиент
    public boolean addIngredient(String ingredient, int amount) {
        if (amount <= 0) {
            System.out.println("❌ Количество ингредиента должно быть больше 0!");
            return false;
        }
        if (amount > 100) {
            System.out.println("❌ Количество ингредиента не может превышать 100 единиц!");
            return false;
        }
        ingredients.put(ingredient, amount);//добавление ингридиент, количество
        return true;}
    
    
    // Проверить, хватает ли ингредиентов
    public boolean canPrepare(HashMap<String, Integer> stock) {
        for (String ingredient : ingredients.keySet()) {//хэш-табл-- ключ(стринг)-значение(число)
            //.keySet() возвращаеет все ключи(уникальны)
            //for( - : - ) - цикл for-each. перебор коллекций
            //перебираем все ингридиенты и перебираем по названиям, присваивая каждый раз
            int required = ingredients.get(ingredient);//сколько требуется
            int available = stock.getOrDefault(ingredient, 0);//сколько имеется
            if (available < required) return false; //если не хватает
        }
        return true; }//если хватает
   
    
    // Использовать ингредиенты
    public void useIngredients(HashMap<String, Integer> stock) {
        for (String ingredient : ingredients.keySet()) {
            int required = ingredients.get(ingredient);//сколько нужно
            int current = stock.getOrDefault(ingredient, 0);//узнаем текущее значение
            stock.put(ingredient, current - required);//помещаем в память текущее-нужно
        }}
    
    
    // Изменение ингридиентов в уже существующем рецепте
    public boolean updateIngredient(String ingredient, int newAmount) {
        if (newAmount <= 0 || newAmount > 100) return false;
        ingredients.put(ingredient, newAmount);
        return true;}
    
    //удаление ингридиента из рецепта
    public boolean removeIngredient(String ingredient) {
        return ingredients.remove(ingredient) != null;
    }
    // Геттеры
    public String getName() { return name; }
    public String getType() { return type; }
    public int getPrice() { return price; }
    public int getPreparationTime() { return preparationTime; }
    public int getReputationReward() { return reputationReward; }
    public HashMap<String, Integer> getIngredients() { return ingredients; }
    
    // Сеттеры для редактирования
    public void setPrice(int price) { this.price = price; }
    public void setPreparationTime(int time) { this.preparationTime = time; }
    public void setReputationReward(int reward) { this.reputationReward = reward; }
    
    //превращает объект в строку. он есть по умолчанию, но выдает неудобный набор данных, переопределяем
    @Override
    public String toString() {
        return String.format("%s (%s) - %d монет", //форматирование строка(строка) - (целое)
                name, type.equals("COFFEE") ? "Кофе" : "Еда", price);
                //тернарный оператор условие ? значение_если_true : значение_если_false
    }
}