package catcafe.model;

import java.sql.*;
import java.util.*;

public class DatabaseService {
    
    // ==================== ЗАГРУЗКА ====================
    
    public static void loadEmployees(Cafe cafe) {
        try (Connection conn = atabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM employees")) {
            cafe.getEmployees().clear();
            while (rs.next()) {
                Employee emp = new Employee(
                    rs.getString("name"),
                    rs.getString("emp_type"),
                    rs.getInt("speed"),
                    rs.getInt("accuracy"),
                    rs.getInt("learnability"),
                    (int)rs.getDouble("salary")
                );
                cafe.getEmployees().add(emp);
            }
            System.out.println("✅ Загружено сотрудников: " + cafe.getEmployees().size());
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка загрузки сотрудников: " + e.getMessage());
        }
    }
    
    public static void loadIngredients(Cafe cafe) {
        try (Connection conn = atabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM ingredients")) {
            cafe.getAvailableIngredients().clear();
            while (rs.next()) {
                Ingredient ing = new Ingredient(
                    rs.getString("name"),
                    rs.getString("unit"),
                    rs.getDouble("price_per_unit"),
                    rs.getString("icon")
                );
                cafe.getAvailableIngredients().add(ing);
            }
            System.out.println("✅ Загружено ингредиентов: " + cafe.getAvailableIngredients().size());
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка загрузки ингредиентов: " + e.getMessage());
        }
    }
    
    public static void loadMenu(Cafe cafe) {
        try (Connection conn = atabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM menu_items")) {
            cafe.getMenu().clear();
            while (rs.next()) {
                Recipe recipe = new Recipe(
                    rs.getString("name"),
                    rs.getString("item_type"),
                    rs.getInt("price"),
                    rs.getInt("prep_time"),
                    rs.getInt("reputation_reward")
                );
                cafe.getMenu().add(recipe);
            }
            System.out.println("✅ Загружено блюд: " + cafe.getMenu().size());
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка загрузки меню: " + e.getMessage());
        }
    }
    
    // ==================== СОХРАНЕНИЕ ====================
    
    // Сохранить новый ингредиент (добавляем в ingredients)
    public static void saveIngredient(Ingredient ingredient) {
        try (Connection conn = atabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO ingredients (name, unit, price_per_unit, icon) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, ingredient.getName());
            pstmt.setString(2, ingredient.getUnit());
            pstmt.setDouble(3, ingredient.getPricePerUnit());
            pstmt.setString(4, ingredient.getIcon());
            pstmt.executeUpdate();
            System.out.println("✅ Сохранён ингредиент: " + ingredient.getName());
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка сохранения ингредиента: " + e.getMessage());
        }
    }
    
    // Сохранить новое блюдо (добавляем в menu_items и menu_ingredients)
    public static void saveRecipe(Recipe recipe) {
    try {
        Connection conn = atabaseConnection.getConnection();
        
        // Проверяем, существует ли уже такое блюдо по названию
        PreparedStatement checkStmt = conn.prepareStatement("SELECT item_id FROM menu_items WHERE name = ?");
        checkStmt.setString(1, recipe.getName());
        ResultSet rs = checkStmt.executeQuery();
        
        if (rs.next()) {
            // Блюдо уже есть, обновляем его
            int itemId = rs.getInt("item_id");
            PreparedStatement updateStmt = conn.prepareStatement(
                "UPDATE menu_items SET price = ?, prep_time = ?, reputation_reward = ? WHERE item_id = ?"
            );
            updateStmt.setInt(1, recipe.getPrice());
            updateStmt.setInt(2, recipe.getPreparationTime());
            updateStmt.setInt(3, recipe.getReputationReward());
            updateStmt.setInt(4, itemId);
            updateStmt.executeUpdate();
            System.out.println("✅ Обновлён рецепт: " + recipe.getName());
        } else {
            // Новое блюдо — вставляем (без указания item_id, он сгенерируется автоматически)
            PreparedStatement insertStmt = conn.prepareStatement(
                "INSERT INTO menu_items (name, item_type, price, prep_time, reputation_reward, is_custom) VALUES (?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            insertStmt.setString(1, recipe.getName());
            insertStmt.setString(2, recipe.getType());
            insertStmt.setInt(3, recipe.getPrice());
            insertStmt.setInt(4, recipe.getPreparationTime());
            insertStmt.setInt(5, recipe.getReputationReward());
            insertStmt.setInt(6, recipe instanceof CustomRecipe ? 1 : 0);
            insertStmt.executeUpdate();
            
            ResultSet generatedKeys = insertStmt.getGeneratedKeys();
            int itemId = generatedKeys.next() ? generatedKeys.getInt(1) : -1;
            System.out.println("✅ Сохранён новый рецепт: " + recipe.getName() + " с ID=" + itemId);
            
            // Сохраняем ингредиенты
            if (itemId != -1 && !recipe.getIngredients().isEmpty()) {
                for (Map.Entry<String, Integer> entry : recipe.getIngredients().entrySet()) {
                    PreparedStatement ingStmt = conn.prepareStatement(
                        "INSERT INTO menu_ingredients (item_id, ingredient_id, amount) " +
                        "VALUES (?, (SELECT ingredient_id FROM ingredients WHERE name = ?), ?)"
                    );
                    ingStmt.setInt(1, itemId);
                    ingStmt.setString(2, entry.getKey());
                    ingStmt.setInt(3, entry.getValue());
                    ingStmt.executeUpdate();
                }
            }
        }
    } catch (SQLException e) {
        System.out.println("⚠️ Ошибка сохранения рецепта: " + e.getMessage());
    }
}
     // ==================== ЗАГРУЗКА ====================
    
    // Загрузить НАНЯТЫХ сотрудников из БД (которые уже работают)
    
    
    // Загрузить доступных для найма сотрудников (из специальной таблицы или генерируем)
    // В твоём коде availableEmployees заполняется в initializeAvailableEmployees()
    // Поэтому этот метод может просто логировать, что данные не из БД
    public static void loadAvailableEmployees() {
        System.out.println("📀 Доступные сотрудники генерируются в коде (initializeAvailableEmployees)");
    }
    
    // ==================== СОХРАНЕНИЕ ====================
    
    // Сохранить НАНЯТОГО сотрудника (добавляем в employees)
    public static void saveHiredEmployee(Employee emp, int day) {
        try (Connection conn = atabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO employees (name, emp_type, speed, accuracy, learnability, salary) VALUES (?, ?, ?, ?, ?, ?)")) {
            pstmt.setString(1, emp.getName());
            pstmt.setString(2, emp.getType());
            pstmt.setInt(3, emp.getSpeed());
            pstmt.setInt(4, emp.getAccuracy());
            pstmt.setInt(5, emp.getLearnability());
            pstmt.setDouble(6, emp.getSalary());
            pstmt.executeUpdate();
            System.out.println("✅ Сохранён нанятый сотрудник: " + emp.getName());
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка сохранения сотрудника: " + e.getMessage());
        }
    }
    
    // Очистить таблицу employees (при перезапуске игры)
    public static void clearEmployees() {
        try (Connection conn = atabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM employees");
            System.out.println("✅ Таблица employees очищена");
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка очистки employees: " + e.getMessage());
        }
    }
    
    // Сохранить стартовых сотрудников (при первом запуске)
    public static void saveInitialEmployees() {
        clearEmployees();
        
        String[][] employees = {
            {"Барсик", "BARISTA", "85", "70", "90", "150"},
            {"Кофеин", "BARISTA", "95", "60", "80", "180"},
            {"Латте", "BARISTA", "70", "95", "85", "170"},
            {"Шеф-повар Мурзик", "CHEF", "75", "90", "80", "200"},
            {"Рыбак Васька", "CHEF", "65", "85", "95", "190"}
        };
        
        try (Connection conn = atabaseConnection.getConnection()) {
            for (String[] emp : employees) {
                PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO employees (name, emp_type, speed, accuracy, learnability, salary) VALUES (?, ?, ?, ?, ?, ?)"
                );
                pstmt.setString(1, emp[0]);
                pstmt.setString(2, emp[1]);
                pstmt.setInt(3, Integer.parseInt(emp[2]));
                pstmt.setInt(4, Integer.parseInt(emp[3]));
                pstmt.setInt(5, Integer.parseInt(emp[4]));
                pstmt.setDouble(6, Double.parseDouble(emp[5]));
                pstmt.executeUpdate();
            }
            System.out.println("✅ Сохранены начальные сотрудники");
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка сохранения начальных сотрудников: " + e.getMessage());
        }
    }
    
    // ==================== ИНИЦИАЛИЗАЦИЯ ====================
    
    // Проверить, есть ли данные в таблице employees
    public static boolean hasEmployees() {
        try (Connection conn = atabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM employees")) {
            rs.next();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    // Инициализация БД при старте игры
    public static void initDatabase() {
        if (!hasEmployees()) {
            System.out.println("🆕 Первый запуск, сохраняем начальных сотрудников...");
            saveInitialEmployees();
        } else {
            System.out.println("📀 Загружаем существующих сотрудников...");
        }
    }
    // Сохранить поставку (покупку ингредиента)
    public static void saveSupply(String ingredientName, double quantity, double totalCost, int day) {
        try (Connection conn = atabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO supplies (ingredient_id, quantity, total_cost, day) " +
                 "VALUES ((SELECT ingredient_id FROM ingredients WHERE name = ?), ?, ?, ?)")) {
            pstmt.setString(1, ingredientName);
            pstmt.setDouble(2, quantity);
            pstmt.setDouble(3, totalCost);
            pstmt.setInt(4, day);
            pstmt.executeUpdate();
            System.out.println("✅ Сохранена поставка: " + ingredientName + " " + quantity);
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка сохранения поставки: " + e.getMessage());
        }
    }
    
    // Сохранить заказ
    public static void saveOrder(int employeeId, String customerName, int day, double totalAmount) {
        try (Connection conn = atabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO orders (employee_id, customer_name, day, total_amount) VALUES (?, ?, ?, ?)")) {
            pstmt.setInt(1, employeeId);
            pstmt.setString(2, customerName);
            pstmt.setInt(3, day);
            pstmt.setDouble(4, totalAmount);
            pstmt.executeUpdate();
            System.out.println("✅ Сохранён заказ от " + customerName);
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка сохранения заказа: " + e.getMessage());
        }
    }
    
    // Сохранить ежедневную выручку (с ON CONFLICT)
    public static void saveDailyRevenue(int day, double income, double expenses) {
        try (Connection conn = atabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO daily_revenue (day, total_income, total_expenses) VALUES (?, ?, ?) " +
                 "ON CONFLICT (day) DO UPDATE SET total_income = EXCLUDED.total_income, total_expenses = EXCLUDED.total_expenses")) {
            pstmt.setInt(1, day);
            pstmt.setDouble(2, income);
            pstmt.setDouble(3, expenses);
            pstmt.executeUpdate();
            System.out.println("✅ Выручка за день " + day + " сохранена");
        } catch (SQLException e) {
            System.out.println("⚠️ Ошибка сохранения выручки: " + e.getMessage());
        }
    }
    
    // Сохранить состояние кафе (запасы обновляем через supplies, баланс через что-то?)
    public static void saveCafeState(Cafe cafe) {
        // Здесь можно сохранить текущие запасы, но в исходной схеме нет таблицы для этого
        // Поэтому пока просто логируем
        System.out.println("✅ Состояние кафе: день=" + cafe.getDay() + 
                           ", баланс=" + cafe.getBalance() + 
                           ", репутация=" + cafe.getReputation());
    }
}