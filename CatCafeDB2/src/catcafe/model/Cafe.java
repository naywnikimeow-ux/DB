package catcafe.model;

import java.util.ArrayList;
import java.util.HashMap;

public class Cafe {
    private String name;
    private double balance;
    private int reputation;
    private int day;
    private ArrayList<Employee> employees;
    private HashMap<String, Integer> stock; // Запасы ингредиентов
    private ArrayList<Recipe> menu;
    private boolean isDayStarted;
    
    private ArrayList<Ingredient> availableIngredients; // ингридиенты
    private ArrayList<CustomRecipe> customRecipes; // рецепты
    private static Cafe instance;
    // Конструктор
    public Cafe(String name, double startBalance) {
        instance = this;
        this.name = name;
        this.balance = startBalance;
        this.reputation = 50;
        this.day = 1;
        this.employees = new ArrayList<>();
        this.stock = new HashMap<>();
        this.menu = new ArrayList<>();
        this.isDayStarted = false;
        this.availableIngredients = new ArrayList<>();
        this.customRecipes = new ArrayList<>();
        
        // Инициализируем начальные ингридиенты
        
        
        
        initializeIngredients(); 
        // Инициализируем начальные запасы
        initializeStock();
        
        // В конце конструктора Cafe добавь:
        DatabaseService.loadEmployees(this);
        DatabaseService.loadIngredients(this);
        DatabaseService.loadMenu(this);
        // Создаем меню
        initializeMenu();
        initializeStockForAllIngredients();
        System.out.println("Создано кафе: " + name + " с балансом: " + balance);
    }
    public static int getDay() { return instance.day; }
    public static void setDay(int day) { instance.day = day; }
    public static double getBalance() { return instance.balance; }
    public static void setBalance(double balance) { instance.balance = balance; }
    public static int getReputation() { return instance.reputation; }
    public static void setReputation(int rep) { instance.reputation = rep; }
    public static HashMap<String, Integer> getStock() { return instance.stock; }
    public static void setStock(String name, int qty) { instance.stock.put(name, qty); }
    public static void addEmployee(Employee emp) { instance.employees.add(emp); }
    public static void addCustomIngredient(Ingredient ing) { instance.availableIngredients.add(ing); }
    public static void addCustomRecipe(CustomRecipe recipe) { instance.customRecipes.add(recipe); instance.menu.add(recipe); }
    
    
    private void initializeIngredients() {
        // Базовые ингредиенты
        availableIngredients.add(new Ingredient("Кофе", "г", 5.0, "🍵"));
        availableIngredients.add(new Ingredient("Молоко", "мл", 3.0, "🥛"));
        availableIngredients.add(new Ingredient("Сахар", "г", 2.0, "🍬"));
        availableIngredients.add(new Ingredient("Печенье", "шт", 40.0, "🍪"));
        availableIngredients.add(new Ingredient("Рыба", "кг", 60.0, "🐟"));
        availableIngredients.add(new Ingredient("Сливки", "л", 35.0, "🧁"));
        availableIngredients.add(new Ingredient("Шоколад", "кг", 80.0, "🍫"));
        availableIngredients.add(new Ingredient("Ваниль", "г", 120.0, "🌿"));
        availableIngredients.add(new Ingredient("Мята", "г", 90.0, "🌱"));
        availableIngredients.add(new Ingredient("Клубника", "кг", 70.0, "🍓"));
    }
    
    private void initializeStock() {
        stock.put("Кофе", 100);
        stock.put("Молоко", 1500);
        stock.put("Сахар", 200);
        stock.put("Печенье", 10);
        stock.put("Рыба", 10);
        stock.put("Сливки", 15);
    }
    
    //базовый набор рецептов
    private void initializeMenu() {
        // Кофе
        Recipe latte = new Recipe("Латте", "COFFEE", 320, 3, 5);
        latte.addIngredient("Кофе", 10);
        latte.addIngredient("Молоко", 100);
        latte.addIngredient("Сахар", 10);
        menu.add(latte);
        
        Recipe cappuccino = new Recipe("Капучино", "COFFEE", 300, 2, 3);
        cappuccino.addIngredient("Кофе", 15);
        cappuccino.addIngredient("Молоко", 75);
        cappuccino.addIngredient("Сахар", 10);
        menu.add(cappuccino);
        
        // Еда
        Recipe fishCookies = new Recipe("Рыбное печенье", "FOOD", 350, 4, 8);
        fishCookies.addIngredient("Рыба", 1);
        fishCookies.addIngredient("Печенье", 2);
        menu.add(fishCookies);
        
        Recipe creamDelight = new Recipe("Сливковый десерт", "FOOD", 380, 5, 10);
        creamDelight.addIngredient("Сливки", 1);
        creamDelight.addIngredient("Печенье", 1);
        creamDelight.addIngredient("Сахар", 20);
        menu.add(creamDelight);
    }
    
    // нанять котенка-сотрудника
    //нанимаем, если баланс >=его зп
    public boolean hireEmployee(Employee employee) {
        if (balance >= employee.getSalary()) {
            employees.add(employee);
            balance -= employee.getSalary();
            System.out.println("Нанят: " + employee.getName());
            return true;
        }
        return false;}
    
    
    // Добавить новый ингредиент
    public boolean addIngredient(Ingredient ingredient) {
        // Проверяем нет ли уже такого ингредиента
        for (Ingredient ing : availableIngredients) {
            if (ing.getName().equalsIgnoreCase(ingredient.getName())) {
                System.out.println("❌ Продукт с названием \"" + ingredient.getName() + "\" уже существует!");
                return false;}}
        
        // Проверка цены
        if (ingredient.getPricePerUnit() <= 0) {
            System.out.println("❌ Цена продукта должна быть больше 0!");
            return false;}
        
        // Проверка названия
        if (ingredient.getName() == null || ingredient.getName().trim().isEmpty()) {
            System.out.println("❌ Название продукта не может быть пустым!");
            return false;}
        
        //добавляем ингридиент
        availableIngredients.add(ingredient);
        System.out.println("✅ Добавлен продукт: " + ingredient.getName() + 
            " (" + ingredient.getPricePerUnit() + " монет/" + ingredient.getUnit() + ")");
        return true;
    }
    
    // Добавить кастомный рецепт
    /*public void addCustomRecipe(CustomRecipe recipe) {
        customRecipes.add(recipe);
        getMenu().add(recipe); // Добавляем и в основное меню
    }*/
    
    
    // Купить ингредиент 
    public boolean buyIngredient(String ingredientName, double amount) {
        // Проверка количества
        if (amount <= 0) {
            System.out.println("❌ Количество должно быть больше 0!");
            return false;}
        if (amount > 100) {
            System.out.println("❌ Нельзя купить больше 100 единиц за раз!");
            return false;}

        // Проверяем существует ли такой ингредиент в списке доступных
        Ingredient ingredientToBuy = null;
        for (Ingredient ing : availableIngredients) {
            if (ing.getName().equals(ingredientName)) {
                ingredientToBuy = ing;
                break;}}
            

        if (ingredientToBuy == null) {
            System.out.println("❌ Ингредиент '" + ingredientName + "' не найден в магазине!");
            return false;}

        double totalCost = amount * ingredientToBuy.getPricePerUnit();

        // Проверка баланса
        if (balance < totalCost) {
            System.out.println(String.format("❌ Недостаточно денег! Нужно: %.1f, есть: %.0f", 
                totalCost, balance));
            return false;}

        // Все проверки пройдены, покупаем
        balance -= totalCost;

        // Добавляем в запасы (stock)
        int currentAmount = stock.getOrDefault(ingredientName, 0);
        stock.put(ingredientName, currentAmount + (int)Math.round(amount));
        System.out.println(String.format("✅ Куплено %.1f %s %s за %.1f монет", 
            amount, ingredientToBuy.getUnit(), ingredientName, totalCost));
        return true;}
    
    //инициализацию с учетом новых ингридиентов
    public void initializeStockForAllIngredients() {
        for (Ingredient ing : availableIngredients) {
            // Если этого ингредиента еще нет в stock, добавляем с 0
            if (!stock.containsKey(ing.getName())) {
                stock.put(ing.getName(), 0);
                System.out.println("Добавлен в систему запасов: " + ing.getName());
            }}}
        
    
    // Начать день
    public void startDay() {
        if (!isDayStarted) {
            isDayStarted = true;
            // Выплатить зарплату сотрудникам
            for (Employee emp : employees) {
                balance -= emp.getSalary();
            }}}
        
    
    
    // Закончить день
    public void endDay() {
        if (isDayStarted) {
            isDayStarted = false;
            day++;
        }}
    
    
    // Приготовить блюдо
    public boolean prepareDish(Recipe recipe, Employee employee) {
        if (!isDayStarted) {
            System.out.println("День не начат!");
            return false;}
        

        if (!recipe.canPrepare(stock)) {
            System.out.println("Не хватает ингредиентов для " + recipe.getName());
            return false;}
        

        if (!employee.getType().equals(recipe.getType().equals("COFFEE") ? "BARISTA" : "CHEF")) {
            System.out.println(employee.getName() + " не умеет готовить " + recipe.getName());
            return false;}

        // Использовать ингредиенты
        recipe.useIngredients(stock);

        // Добавить деньги
        balance += recipe.getPrice();

        // Увеличить репутацию
        updateReputation(recipe.getReputationReward());

        System.out.println("Приготовлено: " + recipe.getName() + 
            " клиенту от " + employee.getName() + 
            " +" + recipe.getPrice() + " монет");

        return true;}
    
   
    // Обновить репутацию
    public void updateReputation(int change) {
        reputation += change;
        if (reputation > 100) reputation = 100;
        if (reputation < 0) reputation = 0;
        System.out.println("Репутация изменена на " + change + ", теперь: " + reputation);}
    


// Геттеры
    public String getName() { return name; }
    /*public double getBalance() { return balance; }
    public int getReputation() { return reputation; }
    public int getDay() { return day; }*/
    public ArrayList<Employee> getEmployees() { return employees; }
    //public HashMap<String, Integer> getStock() { return stock; }
    public ArrayList<Recipe> getMenu() { return menu; }
    public boolean isDayStarted() { return isDayStarted; }
    public ArrayList<Ingredient> getAvailableIngredients() { return availableIngredients; }
    public ArrayList<CustomRecipe> getCustomRecipes() { return customRecipes; }
    
    @Override
    public String toString() {
        return String.format("Кафе '%s': День %d, Баланс: %.0f монет, Репутация: %d/100",
                name, day, balance, reputation);
    }
}