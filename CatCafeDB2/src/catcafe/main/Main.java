
package catcafe.main;

import catcafe.model.*;                //импорт всех классов из пакета
import javafx.application.Application; //базовый для интерфейса
import javafx.geometry.Insets;         //задача отступов
import javafx.geometry.Pos;            //выравнивание
import javafx.scene.Scene;             //контейнер сцены
import javafx.scene.control.*;         //все элементы управления(кнопки и тд)
import javafx.scene.image.Image;       //работа с изображениями
import javafx.scene.image.ImageView;   //отображение изображений
import javafx.scene.layout.*;          //все компоновки(vbox,hbox)
import javafx.scene.paint.Color;       //работа с цветами
import javafx.scene.shape.Rectangle;   //прямоугольник
import javafx.scene.text.Font;         //работа со шрифтами
import javafx.stage.Stage;             //окно приложения, первичная сцена
    
import java.util.ArrayList;            //динам список
import java.util.HashMap;              //колекцию ключ-значение
import java.util.Optional;
import java.util.Random;               //рандом
import javafx.application.Platform;    //работа с потоком JavaFX
import javafx.event.ActionEvent;       //событие действие(нажатие кнопки и тд)
import javafx.event.EventHandler;      //обработчик событий
import javafx.scene.Node;              //базовый класс для всех элем. JavaFX
import javafx.util.StringConverter;    //конвертер для преобразования строк

public class Main extends Application {
    
    // Цвета задаются через Color.web() в формате HEX (#RRGGBB)
    private static final Color BG_COLOR = Color.web("#FFE4E1");
    private static final Color PANEL_COLOR = Color.web("#FFF0F5");
    private static final Color TEXT_COLOR = Color.web("#8B4513");
    private static final Color BUTTON_COLOR_1 = Color.web("#98FB98");
    private static final Color BUTTON_COLOR_2 = Color.web("#87CEEB");
    private static final Color BUTTON_COLOR_3 = Color.web("#DDA0DD");
    
    // Модели
    private Cafe cafe;              // Основная модель кафе (хранит баланс, репутацию, сотрудников)
    private GameManager gameManager;// Управляющая логика игры (дни, посетители)
    
    // UI компоненты
    private Stage primaryStage;     // Главное окно приложения
    private StackPane rootStack;    // Корневой контейнер
    private VBox mainMenu;          // Вертикальная панель главного меню
    private VBox hireMenu;          // Вертикальная панель найма сотрудников
    private VBox shopMenu;          // Вертикальная панель магазина
    private VBox cafeScene;         // Вертикальная панель сцены кафе (рабочий день)
    private TextArea logArea;       // Многострочное текстовое поле для логов
    private Label dayLabel;         // Текстовая метка для отображения дня
    private Label balanceLabel;     // Текстовая метка для отображения баланса
    private Label reputationLabel;  // Текстовая метка для отображения репутации
    
    private ArrayList<Employee> availableEmployees; // Список сотрудников доступных для найма
    private VBox infoPanel;                         // Панель с информацией (баланс, день, репутация)
    private VBox recipeEditorMenu;                  // Меню редактора рецептов
    
    // Переопределение метода start() из класса Application
    // Это точка входа в JavaFX приложение
    @Override   
    public void start(Stage primaryStage) {
        
        
                // Показываем выбор БД
            ChoiceDialog<String> dialog = new ChoiceDialog<>("postgresql", "postgresql", "firebird");
            dialog.setTitle("Выбор базы данных");
            dialog.setHeaderText("С какой базой данных запустить приложение?");
            dialog.setContentText("Выберите СУБД:");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                DBConfig.setCurrentDB(result.get());
            } else {
                // Пользователь закрыл окно — выходим
                Platform.exit();
                return;
            }
        // Сохраняем ссылку на главное окно в поле класса
        this.primaryStage = primaryStage;

        // Сначала создаем infoPanel (без cafe)
        infoPanel = new VBox(10);                                   // Создаем вертикальный контейнер с отступами 10px между элементами
        infoPanel.setPadding(new Insets(15));                       // Устанавливаем внутренние отступы панели (15px со всех сторон)
        infoPanel.setBackground(new Background(new BackgroundFill(
            Color.WHITE, new CornerRadii(10), Insets.EMPTY)));      // Задаем фон панели - белый с закругленными углами (радиус 10px)
        infoPanel.setAlignment(Pos.CENTER_LEFT);                    // Выравнивание содержимого по левому краю по центру вертикально

        // Создаем метки с начальными (заглушечными) значениями
        // Устанавливаем CSS-стиль через setStyle() /-fx-font-size: 16 - размер шрифта 16px/-fx-font-weight: bold - жирный шрифт
        dayLabel = new Label("📅 День: 1");                                      
        dayLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");
        balanceLabel = new Label("💰 Баланс: 2000 монет");
        balanceLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");
        reputationLabel = new Label("⭐ Репутация: 50/100");
        reputationLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        // ЦЕЛЬ
        int target = 20000;
        int initialBalance = 2000;
        double progress = Math.min(100.0, (initialBalance / (double)target) * 100);  //расчет прогресса в процентах
        Label goalLabel = new Label("🎯 Цель: " + initialBalance + "/" + target + " монет");
        goalLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");
        // ProgressBar принимает значение от 0.0 до 1.0 (0% до 100%)
        ProgressBar progressBar = new ProgressBar(progress / 100.0);
        progressBar.setPrefWidth(200);
        progressBar.setPrefHeight(15);

        if (progress < 50) {
            progressBar.setStyle("-fx-accent: #FFB6C1;");
        } else if (progress < 80) {
            progressBar.setStyle("-fx-accent: #FFD700;");
        } else {
            progressBar.setStyle("-fx-accent: #98FB98;");}
        
        // Добавляем все элементы в infoPanel
        infoPanel.getChildren().addAll(dayLabel, balanceLabel, reputationLabel, goalLabel, progressBar);

        // Теперь инициализируем модели
        cafe = new Cafe("Мурчальный Рай", 2000);    // Создаем объект кафе с названием и начальным балансом
        gameManager = new GameManager(cafe);        // Создаем менеджер игры, передавая ссылку на кафе
        initializeAvailableEmployees();             // Создаем предопределенных сотрудников

        // Создаем корневой контейнер
        rootStack = new StackPane();
        rootStack.setBackground(new Background(new BackgroundFill(BG_COLOR, null, null)));
        
        createMainMenu();                       // Создаем все сцены
        createHireMenu();
        createShopMenu();
        createCafeScene();
        createRecipeEditorMenu();
        updateInfoLabels();                     // Обновляем инфопанель с актуальными данными

        // Показываем главное меню
        rootStack.getChildren().add(mainMenu);

       // Создаем сцену (контейнер для всего содержимого окна)
        Scene scene = new Scene(rootStack, 900, 700);
        primaryStage.setTitle("🐱 Pixel Cat Cafe Manager");
        primaryStage.setScene(scene);
        primaryStage.show();
        // Попытка загрузить сохранённые данные из БД
        try {
            // Инициализация БД (создаст начальных сотрудников если их нет)
            DatabaseService.initDatabase();
            // Загружаем нанятых сотрудников в cafe
            DatabaseService.loadEmployees(cafe);
            DatabaseService.loadEmployees(cafe);
            DatabaseService.loadIngredients(cafe);
            DatabaseService.loadMenu(cafe);
            log("✅ Данные загружены из базы данных");
        } catch (Exception e) {
            log("⚠️ База данных не настроена, работаем в режиме памяти");
        }
        log("Добро пожаловать в Pixel Cat Cafe!");
    }
    
    // Метод для создания меню редактора рецептов
    private void createRecipeEditorMenu() {
        recipeEditorMenu = new VBox(15);            // Создаем вертикальный контейнер с отступами 15px между элементами
        recipeEditorMenu.setPadding(new Insets(20));// Внутренние отступы контейнера 20px
        recipeEditorMenu.setBackground(new Background(new BackgroundFill(PANEL_COLOR, 
            new CornerRadii(15), Insets.EMPTY)));   // Устанавливаем фон меню с цветом PANEL_COLOR и закругленными углами
        
        updateRecipeEditorContent();                 // Вызываем метод для наполнения меню контентом
    }
    
    // Метод для обновления содержимого меню редактора рецептов
    // Вызывается при каждом открытии меню для отображения актуальных данных
    private void updateRecipeEditorContent() {
        recipeEditorMenu.getChildren().clear();                               // Очищаем все дочерние элементы меню
        
        Label title = new Label("👨‍🍳 Редактор блюд");                         // Создаем заголовок меню
        title.setFont(Font.font(28));
        title.setTextFill(TEXT_COLOR);
        int totalRecipes = cafe.getCustomRecipes().size();                    // Получаем количество пользовательских рецептов из модели Cafe
        Label statsLabel = new Label("Всего блюд: " + totalRecipes);          // Создаем метку со статистикой
        statsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #654321;");
        
        // Кнопка создания нового блюда
        Button createNewBtn = createStyledButton("➕ Создать новое блюдо", Color.web("#FFD700"));
        createNewBtn.setOnAction(e -> showCreateRecipeDialog());              // Устанавливаем обработчик события: при нажатии открываем диалог создания
        
        // Если нет блюд
        if (totalRecipes == 0) {
            Label emptyLabel = new Label("У вас еще нет собственных блюд!\nСоздайте первое блюдо.");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #8B4513; -fx-alignment: center;");
            emptyLabel.setPadding(new Insets(20));

            recipeEditorMenu.getChildren().addAll(title, statsLabel, emptyLabel, createNewBtn);
        } else {
            // Список блюд
            Label existingLabel = new Label("Ваши блюда:");
            existingLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            VBox recipesList = new VBox(10);
            for (CustomRecipe recipe : cafe.getCustomRecipes()) {
                recipesList.getChildren().add(createRecipeCard(recipe));}

            ScrollPane scrollPane = new ScrollPane(recipesList);
            scrollPane.setFitToWidth(true);
            scrollPane.setPrefHeight(300);

            recipeEditorMenu.getChildren().addAll(title, statsLabel, createNewBtn, 
                existingLabel, scrollPane);}
        
        // Кнопка возврата в главное меню
        Button backBtn = createStyledButton("← Назад", Color.web("#FFB6C1"));
        backBtn.setOnAction(e -> {
            updateInfoLabels();
            showScene(mainMenu);
        });

        recipeEditorMenu.getChildren().add(backBtn);
    }
    
    // Метод для создания карточки рецепта
    // Принимает объект CustomRecipe и возвращает VBox с его описанием
    private VBox createRecipeCard(CustomRecipe recipe) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setBackground(new Background(new BackgroundFill(Color.WHITE, 
            new CornerRadii(10), Insets.EMPTY)));
        card.setStyle("-fx-border-color: #8B4513; -fx-border-radius: 10;");

        // Заголовок
        Label nameLabel = new Label("🍽️ " + recipe.getName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Информация // String.format() для форматирования строк
        Label detailsLabel = new Label(String.format(
            "Тип: %s | Цена: %d монет | Время: %d | Репутация: +%d",
            recipe.getType().equals("COFFEE") ? "Кофе" : "Еда", // Если "COFFEE" → "Кофе", иначе "Еда"
            recipe.getPrice(),
            recipe.getPreparationTime(),
            recipe.getReputationReward()
        ));

        // Ингредиенты
        Label ingLabel = new Label("Ингредиенты:");
        ingLabel.setStyle("-fx-font-weight: bold;");
        VBox ingredientsBox = new VBox(5);
        HashMap<String, Integer> ings = recipe.getIngredients(); // HashMap<String, Integer> где: ключ - название, значение - количество
        // Цикл по всем ключам (названиям ингредиентов) в HashMap // keySet() возвращает множество всех ключей
        for (String ing : ings.keySet()) {
            Label ingItem = new Label("  • " + ing + ": " + ings.get(ing) + " ед.");
            ingredientsBox.getChildren().add(ingItem);
        }

        //ПАНЕЛЬ КНОПОК ДЕЙСТВИЙ 
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button editBtn = new Button("✏️ Изменить");
        editBtn.setStyle("-fx-background-color: #87CEEB; -fx-text-fill: white; -fx-font-size: 12px;");
        editBtn.setOnAction(e -> showEditRecipeDialog(recipe));

        Button deleteBtn = new Button("🗑️ Удалить");
        deleteBtn.setStyle("-fx-background-color: #FFB6C1; -fx-text-fill: white; -fx-font-size: 12px;");
        deleteBtn.setOnAction(e -> showDeleteConfirmation(recipe));
        
        // Добавляем кнопки в горизонтальный контейнер
        buttonBox.getChildren().addAll(editBtn, deleteBtn); 
        // Собираем все элементы карточки вместе
        card.getChildren().addAll(nameLabel, detailsLabel, ingLabel, ingredientsBox, buttonBox);
        return card;
    }
    
    // Метод для показа диалогового окна создания нового рецепта
    private void showCreateRecipeDialog() {
        // Создаем диалоговое окно типа Dialog с параметром CustomRecipe
        // Dialog<T> - дженерик диалог, возвращает объект типа T при подтверждении
        Dialog<CustomRecipe> dialog = new Dialog<>();
        dialog.setTitle("Создание нового блюда");
        dialog.setHeaderText("Придумайте уникальное блюдо для вашего кафе!\nМаксимум 10 единиц любого ингредиента.");

        // Кнопки
        ButtonType createButtonType = new ButtonType("Создать", ButtonBar.ButtonData.OK_DONE); // ButtonBar.ButtonData.OK_DONE - тип данных для кнопки "OK/Создать"
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);   // ButtonType.CANCEL - встроенная константа для кнопки отмены

        // Сетка для полей ввода // GridPane - контейнер с табличной компоновкой (строки и столбцы)
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // Поля ввода
        TextField nameField = new TextField();
        nameField.setPromptText("Название блюда");

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("COFFEE", "FOOD");
        typeCombo.setValue("COFFEE");

        TextField priceField = new TextField();
        priceField.setPromptText("Цена (только целые числа)");

        TextField timeField = new TextField();
        timeField.setPromptText("Время приготовления");
        timeField.setText("3");

        TextField repField = new TextField();
        repField.setPromptText("Бонус репутации");
        repField.setText("5");

        // Добавление элементов в GridPane
        // grid.add(элемент, columnIndex, rowIndex)
        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Тип:"), 0, 1);
        grid.add(typeCombo, 1, 1);
        grid.add(new Label("Цена:"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Время:"), 0, 3);
        grid.add(timeField, 1, 3);
        grid.add(new Label("Репутация:"), 0, 4);
        grid.add(repField, 1, 4);

        //ПАНЕЛЬ ВЫБОРА ИНГРЕДИЕНТОВ
        Label ingLabel = new Label("Ингредиенты (от 1 до 10 единиц каждого):");
        grid.add(ingLabel, 0, 5);                // Добавляем метку в столбец 0, строку 5
        VBox ingredientsPanel = new VBox(10);    // Вертикальный контейнер для списка ингредиентов

         // Цикл по всем доступным ингредиентам из кафе
        for (Ingredient ing : cafe.getAvailableIngredients()) {
            HBox ingRow = new HBox(10);                         // Горизонтальная строка для каждого ингредиента
            ingRow.setAlignment(Pos.CENTER_LEFT);               
            Label ingName = new Label(ing.toDisplayString());   // Метка с названием ингредиента // ing.toDisplayString() предположительно возвращает форматированную строку
            ingName.setPrefWidth(200);

            // Создаем спиннер (Spinner) для выбора количества  // createValidatedSpinner() - пользовательский метод создания валидированного спиннера
            Spinner<Integer> amountSpinner = createValidatedSpinner();    

            // Сохраняем связь между ингредиентом и спиннером   // setUserData() позволяет хранить произвольные данные в элементе UI
            amountSpinner.setUserData(ing.getName());

            ingRow.getChildren().addAll(ingName, amountSpinner);// Добавляем элементы в строку
            ingredientsPanel.getChildren().add(ingRow);         // Добавляем строку в панель ингредиентов
        }
        // Создаем ScrollPane для прокрутки списка ингредиентов
        ScrollPane scrollPane = new ScrollPane(ingredientsPanel);
        scrollPane.setPrefHeight(200);
        // Добавляем ScrollPane в GridPane, занимая 2 колонки и 1 строку
        // grid.add(элемент, columnIndex, rowIndex, columnSpan, rowSpan)
        grid.add(scrollPane, 0, 6, 2, 1);
        // Устанавливаем GridPane как содержимое диалога
        dialog.getDialogPane().setContent(grid);

        // Преобразование результата    // ResultConverter преобразует нажатие кнопки в возвращаемое значение
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {                             // Проверяем, была ли нажата кнопка "Создать"
                try {
                    // ПРОВЕРКА ОСНОВНЫХ ПОЛЕЙ 
                    String name = nameField.getText().trim();                   // trim() удаляет пробелы по краям
                    if (name.isEmpty()) {
                        showAlert(Alert.AlertType.ERROR, "Ошибка", "Пустое название",
                                "Название блюда не может быть пустым!");
                        return null;      }                                     // Возвращаем null при ошибке валидации
                    
                    // Проверка длины названия
                    if (name.length() > 30) {
                        showAlert(Alert.AlertType.ERROR, "Ошибка", "Слишком длинное название",
                                "Название блюда не должно превышать 30 символов!");
                        return null;}
                    
                    // Получаем значения из полей
                    String type = typeCombo.getValue();     // Текущее значение ComboBox
                    // Integer.parseInt() преобразует строку в целое число // trim() удаляет лишние пробелы
                    int price = Integer.parseInt(priceField.getText().trim());
                    int time = Integer.parseInt(timeField.getText().trim());
                    int rep = Integer.parseInt(repField.getText().trim());

                    //ПРОВЕРКИ ЧИСЕЛ 
                    if (price <= 0 || price > 1000) {
                        showAlert(Alert.AlertType.ERROR, "Ошибка", "Некорректная цена",
                                "Цена должна быть от 1 до 1000 монет!");
                        return null;}
                    if (time <= 0 || time > 60) {
                        showAlert(Alert.AlertType.ERROR, "Ошибка", "Некорректное время",
                                "Время приготовления должно быть от 1 до 60 единиц!");
                        return null;}
                    if (rep < 0 || rep > 50) {
                        showAlert(Alert.AlertType.ERROR, "Ошибка", "Некорректная репутация",
                                "Бонус репутации должен быть от 0 до 50!");
                        return null;}
                    

                    // СОБИРАЕМ ИНГРЕДИЕНТЫ 
                    HashMap<String, Integer> ingredients = new HashMap<>();
                    boolean hasIngredients = false; // Флаг наличия хотя бы одного ингредиента
                    
                    // Перебираем все дочерние элементы панели ингредиентов
                    for (Node node : ingredientsPanel.getChildren()) {          // Проверяем, является ли элемент HBox (строкой ингредиента)
                        if (node instanceof HBox) {
                            HBox row = (HBox) node; 
                            Spinner<Integer> spinner = (Spinner<Integer>) row.getChildren().get(1); // Получаем спиннер из строки (второй элемент, индекс 1)
                            int amount = spinner.getValue();                    // Текущее значение спиннера

                            if (amount > 0) {
                                hasIngredients = true;
                                String ingName = (String) spinner.getUserData();

                                // Проверяем максимум 10 единиц
                                if (amount > 10) {
                                    showAlert(Alert.AlertType.ERROR, "Ошибка", "Слишком много ингредиента",
                                            "Максимальное количество любого ингредиента - 10 единиц!\n" +
                                                    ingName + ": " + amount + " > 10");
                                    return null;}
                                ingredients.put(ingName, amount);               // Добавляем ингредиент в HashMap
                    }}}
                    
                    // Проверяем на наличие ингредиентов   
                    if (!hasIngredients) {
                        showAlert(Alert.AlertType.ERROR, "Ошибка", "Нет ингредиентов",
                                "Блюдо должно содержать хотя бы один ингредиент!");
                        return null;}

                    // Проверяем общее количество ингредиентов
                    int totalIngredients = ingredients.values().stream().mapToInt(Integer::intValue).sum();
                    if (totalIngredients > 30) {
                        showAlert(Alert.AlertType.ERROR, "Ошибка", "Слишком много ингредиентов",
                                "Общее количество всех ингредиентов не должно превышать 30 единиц!\n" +
                                        "У вас: " + totalIngredients + " единиц.");
                        return null;}
                    

                    // СОЗДАЕМ РЕЦЕПТ
                    CustomRecipe newRecipe = new CustomRecipe(name, type, price, time, rep, "");
                    DatabaseService.saveRecipe(newRecipe);
                    
                    // Добавляем ингредиенты
                    for (String ingName : ingredients.keySet()) {
                        // Вызываем метод addIngredient рецепта
                        boolean added = newRecipe.addIngredient(ingName, ingredients.get(ingName));
                        if (!added) {
                            showAlert(Alert.AlertType.ERROR, "Ошибка", "Проблема с ингредиентом",
                                    "Не удалось добавить ингредиент: " + ingName);
                            return null;
                    }}

                    // Проверяем что рецепт действительно создан
                    if (newRecipe.getIngredients().isEmpty()) {
                        showAlert(Alert.AlertType.ERROR, "Ошибка", "Пустой рецепт",
                                "Не удалось создать рецепт с указанными ингредиентами!");
                        return null;}
                    
                    // Возвращаем созданный рецепт
                    return newRecipe;}

                 
                // Обработка исключения при некорректном вводе чисел
                catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Ошибка", "Некорректный ввод",
                            "Пожалуйста, введите корректные целые числа в поля:\n" +
                                    "• Цена\n• Время приготовления\n• Бонус репутации\n\n" +
                                    "Пример: 100, 5, 10");
                    return null;}
                 catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Ошибка", "Неизвестная ошибка",
                            e.getMessage() != null ? e.getMessage() : "Неизвестная ошибка при создании рецепта");
                    return null;
            }}
            return null;    // Для кнопки Cancel возвращаем null
        });

        // Обработка результата  // showAndWait() показывает диалог и ждет его закрытия
        // ifPresent() выполняется только если диалог вернул не-null значение
        dialog.showAndWait().ifPresent(recipe -> {
            if (recipe != null && !recipe.getIngredients().isEmpty()) { // Проверяем что рецепт создан и содержит ингредиенты
                cafe.addCustomRecipe(recipe);
                log("✅ Создано новое блюдо: " + recipe.getName());
                updateRecipeEditorContent();
                DatabaseService.saveRecipe(recipe);
                // Показываем подтверждение с деталями
                StringBuilder ingredientsDetails = new StringBuilder();
                for (String ing : recipe.getIngredients().keySet()) {
                    ingredientsDetails.append("\n  • ").append(ing).append(": ").append(recipe.getIngredients().get(ing)).append(" ед.");}
                
                showAlert(Alert.AlertType.INFORMATION, "Успех!", "Блюдо создано!",
                        "Блюдо \"" + recipe.getName() + "\" успешно добавлено в меню!\n\n" +
                                "Детали:\n" +
                                "• Тип: " + (recipe.getType().equals("COFFEE") ? "Кофе" : "Еда") + "\n" +
                                "• Цена: " + recipe.getPrice() + " монет\n" +
                                "• Время приготовления: " + recipe.getPreparationTime() + "\n" +
                                "• Репутация: +" + recipe.getReputationReward() + "\n" +
                                "• Ингредиенты:" + ingredientsDetails.toString());
            } else {
                log("❌ Не удалось создать блюдо!");
            }
        });
    }

    // Вспомогательный метод для создания валидированного спиннера (Spinner)
    // Спиннер - элемент UI для выбора числового значения с кнопками вверх/вниз
    private Spinner<Integer> createValidatedSpinner() {
        // Создаем спиннер с параметрами:
        // new Spinner<>(minValue, maxValue, initialValue, step)
        Spinner<Integer> spinner = new Spinner<>(0, 10, 0, 1);
        spinner.setPrefWidth(80);
        spinner.setEditable(true);

        // Получаем фабрику значений// SpinnerValueFactory - управляет значениями спиннера
        // IntegerSpinnerValueFactory - фабрика для целочисленных значений
        SpinnerValueFactory.IntegerSpinnerValueFactory valueFactory =
                (SpinnerValueFactory.IntegerSpinnerValueFactory) spinner.getValueFactory();
        // Приведение типа (cast) необходимо, так как getValueFactory() возвращает общий тип
        
        // Настраиваем конвертер для отображения // StringConverter преобразует между Integer и String для отображения/ввода
        valueFactory.setConverter(new StringConverter<Integer>() {
            
            @Override // Метод преобразует Integer в String для отображения
            public String toString(Integer value) {
                return value != null ? value.toString() : "0";}
            
            @Override  // Метод преобразует String в Integer при вводе пользователя
            public Integer fromString(String string) {
                try {
                    if (string == null || string.trim().isEmpty()) {
                        return 0;}
                    
                    return Integer.parseInt(string.trim());}
                 catch (NumberFormatException e) {
                    return 0; // Если преобразование не удалось (например, введены буквы)
            }}
        });

        // ВАЛИДАЦИЯ ВВОДА // Получаем текстовое поле редактора спиннера
        // Когда spinner.setEditable(true), спиннер содержит TextField для ручного ввода
        TextField editor = spinner.getEditor();

        // 1. Разрешаем только цифры СЛУШАТЕЛЬ ДЛЯ ВАЛИДАЦИИ ВВОДА В РЕАЛЬНОМ ВРЕМЕНИ
        // obs - ObservableValue (наблюдаемое значение)
        // oldVal - старое значение текста
        // newVal - новое значение текста
        editor.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) {
                // Удаляем все не-цифры
                String cleaned = newVal.replaceAll("[^0-9]", "");
                // Если очищенная строка отличается от исходной
                if (!cleaned.equals(newVal)) {
                    editor.setText(cleaned);// Устанавливаем очищенный текст обратно в поле
                }

                // Проверяем что число не больше 10
                if (!cleaned.isEmpty()) {
                    try {
                        int value = Integer.parseInt(cleaned);
                        if (value > 10) {
                            // Если больше 10, показываем предупреждение и ставим 10
                            Platform.runLater(() -> {
                                showAlert(Alert.AlertType.WARNING, "Предупреждение",
                                        "Максимум 10!",
                                        "Максимальное количество ингредиента - 10 единиц.");
                                editor.setText("10");
                                valueFactory.setValue(10);
                            });
                        } else if (value < 0) {
                            editor.setText("0");
                            valueFactory.setValue(0);
                        }
                    } catch (NumberFormatException e) {
                        editor.setText("0");
                        valueFactory.setValue(0);
            }}}
        });

        // 2. При потере фокуса - синхронизируем значение СЛУШАТЕЛЬ ДЛЯ СИНХРОНИЗАЦИИ ПРИ ПОТЕРЕ ФОКУСА
        // focusedProperty() - наблюдаемое свойство фокуса элемента
        spinner.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {                                  // Когда теряем фокус (newVal == false)
                String text = editor.getText();
                if (text == null || text.trim().isEmpty()) {
                    valueFactory.setValue(0);               // Если текст пустой, устанавливаем 0
                    editor.setText("0");
                } else {
                    try {
                        int value = Integer.parseInt(text.trim());
                        if (value < 0) {                    // Проверяем границы значения
                            valueFactory.setValue(0);
                            editor.setText("0");
                        } else if (value > 10) {
                            valueFactory.setValue(10);
                            editor.setText("10");
                        } else {
                            valueFactory.setValue(value);   // Значение в допустимом диапазоне
                        }
                    } catch (NumberFormatException e) {
                        valueFactory.setValue(0);           // Некорректный ввод, устанавливаем 0
                        editor.setText("0");
            }}}
        });

        // 3. При нажатии Enter - тоже синхронизируем ОБРАБОТЧИК ДЛЯ СИНХРОНИЗАЦИИ ПРИ НАЖАТИИ ENTER
        // setOnAction() - обработчик события нажатия Enter в текстовом поле
        editor.setOnAction(e -> {
            String text = editor.getText();
            try {
                int value = Integer.parseInt(text.trim());
                if (value < 0) {                             // Аналогичная проверка границ
                    valueFactory.setValue(0);
                    editor.setText("0");
                } else if (value > 10) {
                    valueFactory.setValue(10);
                    editor.setText("10");
                } else {
                    valueFactory.setValue(value);
                }
            } catch (NumberFormatException ex) {
                valueFactory.setValue(0);
                editor.setText("0");
            }
        });

        return spinner;                                      // Возвращаем настроенный спиннер
    }

    // МЕТОД ДЛЯ ПОКАЗА АЛЕРТОВ
    // Platform.runLater() гарантирует выполнение кода в потоке JavaFX Application Thread
    // Это важно, потому что алерты должны показываться только из основного потока UI
    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Platform.runLater(() -> {                   // Создаем объект Alert - стандартное диалоговое окно JavaFX
            Alert alert = new Alert(type);          // AlertType определяет иконку и поведение: ERROR, WARNING, INFORMATION, CONFIRMATION
            alert.setTitle(title);                  // Заголовок окна (в строке заголовка)
            alert.setHeaderText(header);            // Заголовок внутри окна (крупный текст)
            alert.setContentText(content);          // Основное содержание сообщения
            alert.showAndWait();                     // showAndWait() показывает диалог и БЛОКИРУЕТ дальнейшее выполнение пока пользователь не закроет окно. Модальное поведение.
        });
    }
    
    // Метод для создания меню редактора ингредиентов (продуктов)
    private VBox createIngredientEditorMenu() {
        VBox editor = new VBox(15);
        editor.setPadding(new Insets(20));
        editor.setAlignment(Pos.CENTER);
        editor.setBackground(new Background(new BackgroundFill(PANEL_COLOR, 
            new CornerRadii(15), Insets.EMPTY)));

        Label title = new Label("📦 Редактор продуктов");
        title.setFont(Font.font(28));
        title.setTextFill(TEXT_COLOR);

        // Кнопка добавления нового продукта
        Button addNewBtn = createStyledButton("➕ Добавить новый продукт", Color.web("#98FB98"));
        addNewBtn.setOnAction(e -> showAddIngredientDialog());

        // Список существующих продуктов
        Label existingLabel = new Label("Доступные продукты:");
        existingLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox ingredientsList = new VBox(10);
        for (Ingredient ing : cafe.getAvailableIngredients()) {                 // cafe.getAvailableIngredients() возвращает коллекцию объектов Ingredient
            ingredientsList.getChildren().add(createIngredientCard(ing));}
        
        // Создаем ScrollPane для прокрутки списка ингредиентов
        ScrollPane scrollPane = new ScrollPane(ingredientsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(300);

        // Кнопка назад
        Button backBtn = createStyledButton("← Назад в главное меню", Color.web("#FFB6C1"));
        backBtn.setOnAction(e -> showScene(mainMenu));                          // Обработчик: при нажатии показываем главное меню

        editor.getChildren().addAll(title, addNewBtn, existingLabel, scrollPane, backBtn);

        return editor;                                                          // ВАЖНО: возвращаем созданный VBox для использования вызывающим кодом
    }
    
    // Метод для создания карточки ингредиента (горизонтальная карточка)
    private HBox createIngredientCard(Ingredient ing) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(10));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setBackground(new Background(new BackgroundFill(Color.WHITE, 
            new CornerRadii(8), Insets.EMPTY)));
         // Иконка ингредиента (эмоджи)
        Label iconLabel = new Label(ing.getIcon());                 // ing.getIcon() возвращает строку с эмоджи
        iconLabel.setFont(Font.font(20));

        VBox infoBox = new VBox(5);
        Label nameLabel = new Label(ing.getName());
        nameLabel.setStyle("-fx-font-weight: bold;");
        Label detailsLabel = new Label(String.format("%.1f монет/%s", 
            ing.getPricePerUnit(), ing.getUnit()));

        infoBox.getChildren().addAll(nameLabel, detailsLabel);      // Добавляем оба Label в VBox

        // Кнопка изменения цены
        Button editBtn = new Button("Изменить цену");
        editBtn.setStyle("-fx-background-color: #87CEEB; -fx-font-size: 12px;");
        editBtn.setOnAction(e -> showEditIngredientDialog(ing));    // При нажатии открываем диалог редактирования

        card.getChildren().addAll(iconLabel, infoBox, editBtn);
        return card;                                                // Возвращаем готовую карточку
    }

    // Метод для показа диалогового окна добавления нового ингредиента
    private void showAddIngredientDialog() {
        // Создаем диалоговое окно с параметром типа Ingredient для добавления продукта
        Dialog<Ingredient> dialog = new Dialog<>();
        dialog.setTitle("Добавление продукта");
        dialog.setHeaderText("Добавьте новый ингредиент для вашего кафе");

        // Кнопки
        ButtonType addButton = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButton, ButtonType.CANCEL);

        // Поля ввода(сетка)
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField nameField = new TextField();
        nameField.setPromptText("Название (например: Корица)");

        ComboBox<String> unitCombo = new ComboBox<>();
        unitCombo.getItems().addAll("кг", "г", "л", "мл", "шт", "уп", "пачка");
        unitCombo.setValue("кг");

        TextField priceField = new TextField();
        priceField.setPromptText("Цена за единицу (только положительные числа)");

        TextField iconField = new TextField();
        iconField.setPromptText("Эмоджи (например: 🍵)");
        iconField.setText("📦");

         // Добавление элементов в GridPane с указанием позиций (колонка, строка)
        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Единица измерения:"), 0, 1);
        grid.add(unitCombo, 1, 1);
        grid.add(new Label("Цена:"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Иконка:"), 0, 3);
        grid.add(iconField, 1, 3);

        // Устанавливаем GridPane как содержимое диалога
        dialog.getDialogPane().setContent(grid);

        // Преобразование результата
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButton) {                            // Проверяем, была ли нажата кнопка "Добавить"
                try {
                    String name = nameField.getText().trim();           //проверка пустое ли название
                    if (name.isEmpty()) {
                        showErrorAlert("Пустое название", 
                            "Название продукта не может быть пустым!", 
                            "Введите название продукта");
                        return null;}
                    
                    if (name.length() > 50) {                           // Проверка на слишком длинное название
                        showErrorAlert("Слишком длинное название", 
                            "Название слишком длинное!", 
                            "Максимальная длина названия: 50 символов");
                        return null;}
                    
                    String priceText = priceField.getText().trim();     // Проверка цены
                    if (priceText.isEmpty()) {
                        showErrorAlert("Пустая цена", 
                            "Цена не может быть пустой!", 
                            "Введите цену продукта");
                        return null;}
                    
                    double price = Double.parseDouble(priceText);       // Преобразование строки в число с плавающей точкой

                    if (price <= 0) {                                   // Проверка на слишком низку. цену
                        showErrorAlert("Некорректная цена", 
                            "Цена должна быть больше 0!", 
                            "Введите положительное число для цены");
                        return null;}
                    
                    if (price > 10000) {                                // Проверка на слишком высокую цену
                        showErrorAlert("Слишком высокая цена", 
                            "Цена слишком высокая!", 
                            "Максимальная цена: 10000 монет");
                        return null;}
                    

                    // ПРОВЕРКА ИКОНКИ и единиц измерения
                    String unit = unitCombo.getValue();         // Получаем выбранную единицу измерени
                    String icon = iconField.getText().trim();   // Иконка без пробелов
                    if (icon.isEmpty()) icon = "📦";            // Значение по умолчанию если поле пустое
                        
                    // Проверка что такого ингредиента еще нет
                    // equalsIgnoreCase() - сравнение без учета регистра
                    for (Ingredient existingIng : cafe.getAvailableIngredients()) {
                        if (existingIng.getName().equalsIgnoreCase(name)) {
                            showErrorAlert("Продукт уже существует", 
                                "Продукт с таким названием уже есть!", 
                                "Выберите другое название");
                            return null;
                    }}
                    return new Ingredient(name, unit, price, icon); 
                }   // Если все проверки пройдены, создаем новый объект Ingredient
                    
                
                 catch (NumberFormatException e) {                      // Обработка ошибки преобразования строки в число
                    showErrorAlert("Некорректное число", 
                        "Введите корректное число для цены!", 
                        "Пример: 50.0 или 100");
                    return null;}
                 catch (Exception e) {                                  // Обработка любых других исключений
                    showErrorAlert("Ошибка", 
                        "Произошла ошибка при создании продукта", 
                        e.getMessage());
                    return null;
            }}
            return null;                                               // Для кнопки Cancel возвращаем null
        });

        // Обработка результата
        dialog.showAndWait().ifPresent(ingredient -> {
        if (ingredient != null) {                                 // Пытаемся добавить ингредиент в модель кафе
            if (cafe.addIngredient(ingredient)) {               
                cafe.initializeStockForAllIngredients();          // Инициализируем запасы для нового продукта // Это создает запись в HashMap запасов с начальным значением 0
                log("✅ Добавлен новый продукт: " + ingredient.getName());      // Логируем действие

                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);    // Показываем сообщение об успехе
                successAlert.setTitle("Успех!");
                DatabaseService.saveIngredient(ingredient);
                successAlert.setHeaderText("Продукт добавлен");
                successAlert.setContentText("Продукт \"" + ingredient.getName() + 
                    "\" успешно добавлен в магазин!\n" +
                    "Цена: " + ingredient.getPricePerUnit() + " монет/" + ingredient.getUnit() + "\n" +
                    "Теперь вы можете покупать его в магазине!");
                successAlert.showAndWait();

                updateShopMenu();}                                   // Обновляем магазин
             else {
                log("❌ Продукт с таким названием уже существует!");
                showErrorAlert("Ошибка", 
                    "Продукт уже существует", 
                    "Продукт с названием \"" + ingredient.getName() + "\" уже есть в магазине!");
        }}
    });
}

    // Вспомогательный метод для показа ошибок
    //Спец версия showAlert только для ошибок
    private void showErrorAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);         // Alert с типом ERROR (красный крестик)
        alert.setTitle(title);                                  // Заголовок окна
        alert.setHeaderText(header);                            // Крупный заголовок внутри окна
        alert.setContentText(content);                          // Основное сообщение об ошибке
        alert.showAndWait();                                     // Показываем и ждем закрытия (модальный)
    }

    // Метод для показа диалога редактирования цены ингредиента
    private void showEditIngredientDialog(Ingredient ing) {
         // TextInputDialog - предопределенный диалог для ввода одной строки текста // В конструктор передается начальное значение - текущая цена ингредиента
        TextInputDialog dialog = new TextInputDialog(String.valueOf(ing.getPricePerUnit()));
        dialog.setTitle("Изменение цены");
        dialog.setHeaderText("Изменение цены для: " + ing.getName());           // Информация о редактируемом продукте
        dialog.setContentText("Новая цена за " + ing.getUnit() + ":\n(только положительные числа)");

        dialog.showAndWait().ifPresent(newPriceStr -> {
            try {
                if (newPriceStr.trim().isEmpty()) {                             // Проверка на пустую строку
                    showErrorAlert("Пустая цена", "Цена не может быть пустой!", "Введите новую цену");
                    return;}

                double newPrice = Double.parseDouble(newPriceStr.trim());       // Преобразование строки в число с плавающей точкой

                if (newPrice <= 0) {                                            // Проверка что цена положительная
                    showErrorAlert("Некорректная цена", 
                        "Цена должна быть больше 0!", 
                        "Введите положительное число");
                    return;}

                if (newPrice > 10000) {                                         // Проверка максимальной цены
                    showErrorAlert("Слишком высокая цена", 
                        "Цена слишком высокая!", 
                        "Максимальная цена: 10000 монет");
                    return;}

                double oldPrice = ing.getPricePerUnit();                        // Сохраняем старую цену для лога
                ing.setPricePerUnit(newPrice);                                  // Устанавливаем новую цену напрямую в объекте
                log("✅ Цена " + ing.getName() + " изменена: " + 
                    oldPrice + " → " + newPrice + " монет/" + ing.getUnit());

                // Показываем подтверждение
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Цена изменена");
                successAlert.setHeaderText("Цена успешно обновлена!");
                successAlert.setContentText(ing.getName() + ": " + 
                    oldPrice + " → " + newPrice + " монет/" + ing.getUnit());
                successAlert.showAndWait();                                     // Модальное окно успеха

            } catch (NumberFormatException e) {                                 // Обработка исключения при некорректном формате числа
                showErrorAlert("Некорректное число", 
                    "Введите корректное число!", 
                    "Пример: 50.0 или 100");
            }
        });
    }
    
    // Метод инициализации списка доступных сотрудников для найма
    private void initializeAvailableEmployees() {
        availableEmployees = new ArrayList<>();
        
        // Бариста
        availableEmployees.add(new Employee("Барсик", "BARISTA", 85, 70, 90, 150, ""));
        availableEmployees.add(new Employee("Кофеин", "BARISTA", 95, 60, 80, 180, ""));
        availableEmployees.add(new Employee("Латте", "BARISTA", 70, 95, 85, 170, ""));
        
        // Повара
        availableEmployees.add(new Employee("Шеф-повар Мурзик", "CHEF", 75, 90, 80, 200, ""));
        availableEmployees.add(new Employee("Рыбак Васька", "CHEF", 65, 85, 95, 190, ""));
        availableEmployees.add(new Employee("Сладкоежка", "CHEF", 80, 75, 70, 160, ""));
    }
    
    //Метод создания главного меню игры
    private void createMainMenu() {
        mainMenu = new VBox(20);
        mainMenu.setPadding(new Insets(30));
        mainMenu.setAlignment(Pos.CENTER);
        mainMenu.setBackground(new Background(new BackgroundFill(PANEL_COLOR, 
            new CornerRadii(15), Insets.EMPTY)));

        // Заголовок
        Label titleLabel = new Label("🐾 PIXEL CAT CAFE MANAGER");
        titleLabel.setFont(Font.font("Arial", 36));
        titleLabel.setTextFill(TEXT_COLOR);

        // Кнопки главного меню
        Button startDayBtn = createStyledButton("🎮 Начать рабочий день", BUTTON_COLOR_1);
        startDayBtn.setOnAction(e -> startWorkDay());

        Button hireBtn = createStyledButton("👔 Нанять сотрудника", BUTTON_COLOR_2);
        hireBtn.setOnAction(e -> {
            // Проверяем не появились ли новые сотрудники
            generateNewEmployeesIfNeeded();
             // Проверяем есть ли доступные сотрудники для найма
            if (availableEmployees.isEmpty()) {
                log("Все сотрудники уже наняты! Нужно ждать новых кандидатов.");

                // СООБЩЕНИЕ ДЛЯ ПОЛЬЗОВАТЕЛЯ в виде Alert
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Все наняты!");
                alert.setHeaderText("Все доступные котики уже работают у вас! 🐱");
                alert.setContentText("Возвращайтесь после следующего рабочего дня,\nвозможно появятся новые кандидаты.");

                // Добавляем свою кнопку "OK"
                ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
                alert.getButtonTypes().setAll(okButton);

                alert.showAndWait();
            } else {                        // Если есть доступные сотрудники - открываем меню найма
                updateHireMenuContent();    // Обновляем содержимое меню найма
                showScene(hireMenu);        // Переключаемся на сцену найма
            }
        });

        Button shopBtn = createStyledButton("🛒 Купить продукты", BUTTON_COLOR_3);
        shopBtn.setOnAction(e -> {
            updateShopMenu();               // Обновляем содержимое магазина
            showScene(shopMenu);            // Переключаемся на сцену магазина
        });

        Button exitBtn = createStyledButton("🚪 Выход", Color.web("#FFB6C1"));
        exitBtn.setOnAction(e -> primaryStage.close());     // Закрываем главное окно

        
        Button recipeEditorBtn = createStyledButton("👨‍🍳 Редактор блюд", Color.web("#FFA07A"));
        recipeEditorBtn.setOnAction(e -> {
            updateRecipeEditorContent();    // Обновляем содержимое редактора рецептов
            showScene(recipeEditorMenu);    // Переключаемся на сцену редактора
        });

        Button ingredientEditorBtn = createStyledButton("📦 Редактор продуктов", Color.web("#20B2AA"));
        ingredientEditorBtn.setOnAction(e -> {
            createIngredientEditorMenu();   // Создаем меню редактора ингредиентов (динамически)
            VBox ingredientEditor = createIngredientEditorMenu();
            showScene(ingredientEditor);    // Показываем созданное меню
        });
        Button restartBtn = createStyledButton("🔄 Перезапуск игры", Color.web("#FF6347"));
        restartBtn.setOnAction(e -> showRestartConfirmation());     // Показываем подтверждение перезапуска


        // Журнал событий
        logArea = new TextArea();       // Многострочное текстовое поле для логов
        logArea.setEditable(false);     // Запрещаем редактирование (только чтение)
        logArea.setWrapText(true);      // Включение переноса текста
        logArea.setPrefHeight(150);
        logArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12;");

        // Создаем вертикальный контейнер для всех кнопок
        VBox buttonsBox = new VBox(15, startDayBtn, hireBtn, shopBtn, 
            recipeEditorBtn, ingredientEditorBtn, restartBtn, exitBtn); // ← добавили restartBtn
        buttonsBox.setAlignment(Pos.CENTER);

         // Добавляем все элементы в главное меню в правильном порядке // 1. Заголовок игры // 2. Информационная панель // 3. Контейнер со всеми кнопками 
        mainMenu.getChildren().addAll(titleLabel, infoPanel, buttonsBox, 
            new Label("📝 Журнал событий:"), logArea);                 // 4. Заголовок для лога // 5. Сама область логов
    }

    //перезапуск игры
    private void restartGame() {
    log("Игра перезапускается...");
    
    // Очищаем таблицу сотрудников в БД
    DatabaseService.clearEmployees();
    // Создаём начальных сотрудников заново
    DatabaseService.saveInitialEmployees();
    
    // Пересоздаём кафе
    cafe = new Cafe("Мурчальный Рай", 2000);
    gameManager = new GameManager(cafe);
    initializeAvailableEmployees();
    
    // Загружаем сотрудников из БД
    DatabaseService.loadEmployees(cafe);
    
    updateInfoLabels();
    logArea.clear();
    log("Игра перезапущена!");
    showScene(mainMenu);
}
   
    //обновление информации 
    private void updateInfoLabels() {
        if (cafe == null) {
        return; // выходим если cafe еще не инициализирован
    }
        dayLabel.setText("📅 День: " + cafe.getDay());
        dayLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");
        
        balanceLabel.setText("💰 Баланс: " + (int)cafe.getBalance() + " монет");
        balanceLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");
        
        reputationLabel.setText("⭐ Репутация: " + cafe.getReputation() + "/100");
        reputationLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");
        updateGoalProgress();
    }
    
    //Обновление прогресса по цели
    private void updateGoalProgress() {
        if (infoPanel == null || cafe == null) {
            return;}

        try {
            int target = 20000;
            int currentBalance = (int)cafe.getBalance();
            double progress = Math.min(100.0, (currentBalance / (double)target) * 100);

            // Обновляем текст цели (индекс 3)
            if (infoPanel.getChildren().size() > 3) {
                Node goalNode = infoPanel.getChildren().get(3);
                if (goalNode instanceof Label) {
                    Label goalLabel = (Label) goalNode;
                    goalLabel.setText("🎯 Цель: " + currentBalance + "/" + target + " монет");
            }}

            // Обновляем прогресс-бар (индекс 4)
            if (infoPanel.getChildren().size() > 4) {
                Node progressNode = infoPanel.getChildren().get(4);
                if (progressNode instanceof ProgressBar) {
                    ProgressBar progressBar = (ProgressBar) progressNode;
                    progressBar.setProgress(progress / 100.0);

                    // Обновляем цвет
                    if (progress < 50) {
                        progressBar.setStyle("-fx-accent: #FFB6C1;");
                    } else if (progress < 80) {
                        progressBar.setStyle("-fx-accent: #FFD700;");
                    } else {
                        progressBar.setStyle("-fx-accent: #98FB98;");
                    }
            }}
        } catch (Exception e) {
            System.err.println("Ошибка при обновлении цели: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    //создание меню найма
    private void createHireMenu() {
        hireMenu = new VBox(15);
        hireMenu.setPadding(new Insets(20));
        hireMenu.setBackground(new Background(new BackgroundFill(PANEL_COLOR, 
            new CornerRadii(15), Insets.EMPTY)));

        updateHireMenuContent();

        Button backBtn = createStyledButton("← Назад", Color.web("#FFB6C1"));
        backBtn.setOnAction(e -> {
            updateInfoLabels();
            showScene(mainMenu);
        });

        hireMenu.getChildren().add(backBtn);
    }

    //обновление меню найма, если например все сотрудники наняты, то будет отображаться это меню
    private void updateHireMenuContent() {
        // Очищаем меню
        hireMenu.getChildren().clear();

        Label title = new Label("👔 Найм сотрудников");
        title.setFont(Font.font(24));
        title.setTextFill(TEXT_COLOR);
        hireMenu.getChildren().add(title);

        if (availableEmployees.isEmpty()) {
            Label emptyLabel = new Label("Все сотрудники уже наняты! 🐱");
            emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #8B4513;");
            hireMenu.getChildren().add(emptyLabel);

            // ДОБАВЛЯЕМ КНОПКУ "НАЗАД" ДАЖЕ ЕСЛИ СОТРУДНИКОВ НЕТ
            Button backBtn = createStyledButton("← Назад в главное меню", Color.web("#FFB6C1"));
            backBtn.setOnAction(e -> {
                updateInfoLabels();
                showScene(mainMenu);
            });
            hireMenu.getChildren().add(backBtn);

            return;
        }

        ScrollPane scrollPane = new ScrollPane();
        VBox employeesBox = new VBox(10);

        // Заполняем список только доступных сотрудников
        for (Employee emp : availableEmployees) {
            employeesBox.getChildren().add(createEmployeeCard(emp));
        }

        scrollPane.setContent(employeesBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        hireMenu.getChildren().add(scrollPane);

        // ДОБАВЛЯЕМ КНОПКУ "НАЗАД" ПОД СПИСКОМ
        Button backBtn = createStyledButton("← Назад в главное меню", Color.web("#FFB6C1"));
        backBtn.setOnAction(e -> {
            updateInfoLabels();
            showScene(mainMenu);
        });
        hireMenu.getChildren().add(backBtn);
    }
    
    //карты сотрудников
    private VBox createEmployeeCard(Employee emp) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setBackground(new Background(new BackgroundFill(
            Color.WHITE, new CornerRadii(10), Insets.EMPTY)));
        card.setStyle("-fx-border-color: #8B4513; -fx-border-radius: 10;");

        // Имя и тип
        Label nameLabel = new Label(emp.getName() + " (" + 
            (emp.getType().equals("BARISTA") ? "Бариста" : "Повар") + ")");
        nameLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        ImageView empImageView = new ImageView();
        Image empImage = emp.getImage();
        if (empImage != null) {
            empImageView.setImage(empImage);
            empImageView.setFitWidth(80);
            empImageView.setFitHeight(80);
            card.getChildren().add(0, empImageView); // Добавляем картинку в начало
        } else {
            // Дефолтная иконка
            Label defaultIcon = new Label("🐱");
            defaultIcon.setFont(Font.font(40));
            card.getChildren().add(0, defaultIcon);
        }

        // Характеристики с цветными индикаторами
        HBox statsBox = new HBox(20);

        VBox speedBox = createStatBox("⚡ Скорость", emp.getSpeed(), emp.getSpeedColor());
        VBox accuracyBox = createStatBox("🎯 Аккуратность", emp.getAccuracy(), emp.getAccuracyColor());
        VBox learnBox = createStatBox("📚 Обучаемость", emp.getLearnability(), emp.getLearnabilityColor());

        statsBox.getChildren().addAll(speedBox, accuracyBox, learnBox);

        // Зарплата и эффективность
        HBox infoBox = new HBox(20);
        Label salaryLabel = new Label("💵 Зарплата: " + emp.getSalary() + "/день");
        Label efficiencyLabel = new Label("📊 Эффективность: " + 
            String.format("%.1f", emp.getEfficiency() * 100) + "%");

        infoBox.getChildren().addAll(salaryLabel, efficiencyLabel);

        // Кнопка найма
        Button hireBtn = new Button("Нанять");
        hireBtn.setStyle("-fx-background-color: #98FB98; -fx-font-weight: bold; -fx-padding: 8 20;");
        hireBtn.setOnAction(e -> {
            if (cafe.hireEmployee(emp)) {
                log("Нанят новый сотрудник: " + emp.getName());
                availableEmployees.remove(emp); // УДАЛЯЕМ ИЗ СПИСКА ДОСТУПНЫХ
                if (cafe.hireEmployee(emp)) {
                    log("Нанят новый сотрудник: " + emp.getName());
                    availableEmployees.remove(emp);
                    DatabaseService.saveHiredEmployee(emp, cafe.getDay()); // Теперь работает
                    updateInfoLabels();
                    updateHireMenuContent();
                }
                updateInfoLabels();
                updateHireMenuContent(); // ОБНОВЛЯЕМ МЕНЮ
            } else {
                log("Недостаточно денег для найма " + emp.getName());
            }
        });

        card.getChildren().addAll(nameLabel, statsBox, infoBox, hireBtn);
        return card;
    }
    
    // МЕТОД ДЛЯ СОЗДАНИЯ ВАЛИДИРОВАННОГО СПИННЕРА ДЛЯ ПОКУПКИ 
    private Spinner<Double> createPurchaseSpinner(double maxAmount) {
        Spinner<Double> spinner = new Spinner<>(0.1, maxAmount, 1.0, 0.1);
        spinner.setPrefWidth(120); // Немного шире
        spinner.setEditable(true);

        // Получаем фабрику значений
        SpinnerValueFactory.DoubleSpinnerValueFactory valueFactory = 
            (SpinnerValueFactory.DoubleSpinnerValueFactory) spinner.getValueFactory();

        // Настраиваем конвертер
        valueFactory.setConverter(new StringConverter<Double>() {
            @Override
            public String toString(Double value) {
                if (value == null) return "1.0";
                // Показываем без .0 если число целое
                if (value == Math.floor(value)) {
                    return String.format("%d", value.intValue());
                }
                // Иначе с одной цифрой после запятой
                return String.format("%.1f", value);
            }

            @Override
            public Double fromString(String string) {
                try {
                    if (string == null || string.trim().isEmpty()) {
                        return 1.0;
                    }

                    // Заменяем запятую на точку
                    string = string.trim().replace(",", ".");

                    return Double.parseDouble(string);
                } catch (NumberFormatException e) {
                    return 1.0;
                }
            }
        });

        // СИНХРОНИЗАЦИЯ
        TextField editor = spinner.getEditor();

        // 1. При изменении текста проверяем и синхронизируем
        editor.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) {
                // Разрешаем цифры, точку и запятую
                String cleaned = newVal.replaceAll("[^0-9.,]", "");

                // Заменяем все запятые на точки
                cleaned = cleaned.replace(",", ".");

                // Проверяем что точка только одна
                int dotCount = cleaned.length() - cleaned.replace(".", "").length();
                if (dotCount > 1) {
                    int firstDot = cleaned.indexOf(".");
                    if (firstDot != -1) {
                        cleaned = cleaned.substring(0, firstDot + 1) + 
                                  cleaned.substring(firstDot + 1).replace(".", "");
                    }
                }

                if (!cleaned.equals(newVal)) {
                    editor.setText(cleaned);
                }
            }
        });

        // 2. При потере фокуса или нажатии Enter - ОБЯЗАТЕЛЬНО синхронизируем
        EventHandler<ActionEvent> syncHandler = e -> {
            syncSpinnerValue(spinner, valueFactory, editor, maxAmount);
        };

        editor.setOnAction(syncHandler);

        spinner.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) { // Когда теряем фокус
                syncSpinnerValue(spinner, valueFactory, editor, maxAmount);
            }
        });

        // 3. Также синхронизируем при нажатии кнопки "Купить"
        // (это добавим в обработчик кнопки)

        return spinner;
    }

    //  МЕТОД ДЛЯ СИНХРОНИЗАЦИИ ЗНАЧЕНИЯ 
    private void syncSpinnerValue(Spinner<Double> spinner, 
                                  SpinnerValueFactory.DoubleSpinnerValueFactory valueFactory,
                                  TextField editor, 
                                  double maxAmount) {
        try {
            String text = editor.getText();
            if (text == null || text.trim().isEmpty()) {
                valueFactory.setValue(1.0);
                editor.setText("1.0");
                return;
            }

            // Заменяем запятую на точку
            text = text.trim().replace(",", ".");

            double value;
            try {
                value = Double.parseDouble(text);
            } catch (NumberFormatException e) {
                value = 1.0;
            }

            // Проверяем границы
            if (value < 0.1) {
                value = 0.1;
            }
            if (value > maxAmount) {
                value = maxAmount;
                showAlert(Alert.AlertType.WARNING, "Ограничение", 
                    "Максимум " + maxAmount, 
                    "Максимальное количество для покупки - " + maxAmount + " единиц!");
            }

            // Устанавливаем значение
            valueFactory.setValue(value);

            // Обновляем текст в поле
            if (value == Math.floor(value)) {
                editor.setText(String.format("%d", (int)value));
            } else {
                editor.setText(String.format("%.1f", value));
            }

        } catch (Exception e) {
            valueFactory.setValue(1.0);
            editor.setText("1.0");
        }
    }
    
    //статы, цвеет 
    private VBox createStatBox(String label, int value, String color) {
        VBox box = new VBox(5);
        
        Label statLabel = new Label(label + ": " + value);
        
        // Цветной индикатор
        Rectangle indicator = new Rectangle(100, 10);
        indicator.setFill(Color.web(color));
        indicator.setArcWidth(5);
        indicator.setArcHeight(5);
        
        box.getChildren().addAll(statLabel, indicator);
        return box;
    }
    
    //меню магазина
    private void createShopMenu() {
        shopMenu = new VBox(15);
        shopMenu.setPadding(new Insets(20));
        shopMenu.setBackground(new Background(new BackgroundFill(PANEL_COLOR, 
            new CornerRadii(15), Insets.EMPTY)));
        
        Label title = new Label("🛒 Магазин продуктов");
        title.setFont(Font.font(24));
        title.setTextFill(TEXT_COLOR);
    }
    
    //обновление меню магазина
    private void updateShopMenu() {
        shopMenu.getChildren().clear();

        Label title = new Label("🛒 Магазин продуктов");
        title.setFont(Font.font(24));
        title.setTextFill(TEXT_COLOR);

        // Информация о лимитах
        Label limitInfo = new Label("⚠️ Максимум 100 единиц за одну покупку любого продукта");
        limitInfo.setStyle("-fx-font-size: 14px; -fx-text-fill: #DC143C; -fx-font-weight: bold;");
        limitInfo.setPadding(new Insets(0, 0, 10, 0));

        VBox productsBox = new VBox(10);

        // Используем список доступных ингредиентов из Cafe
        for (Ingredient ing : cafe.getAvailableIngredients()) {
            HBox productRow = createProductRow(ing);
            productsBox.getChildren().add(productRow);
        }

        ScrollPane scrollPane = new ScrollPane(productsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        // Кнопка назад
        Button backBtn = createStyledButton("← Назад", Color.web("#FFB6C1"));
        backBtn.setOnAction(e -> {
            updateInfoLabels();
            showScene(mainMenu);
        });

        // Кнопка обновить
        Button refreshBtn = createStyledButton("🔄 Обновить", Color.web("#87CEEB"));
        refreshBtn.setOnAction(e -> {
            updateShopMenu();
            updateInfoLabels();
            log("Магазин обновлен!");
        });

        HBox buttonsBox = new HBox(10, refreshBtn, backBtn);
        buttonsBox.setAlignment(Pos.CENTER);

        shopMenu.getChildren().addAll(title, limitInfo, scrollPane, buttonsBox);
    }

    //создание ряда продуктов для магазина
    private HBox createProductRow(Ingredient ing) {
        HBox productRow = new HBox(15);
        productRow.setAlignment(Pos.CENTER_LEFT);
        productRow.setPadding(new Insets(10));
        productRow.setBackground(new Background(new BackgroundFill(
            Color.WHITE, new CornerRadii(8), Insets.EMPTY)));

        // Иконка
        Label iconLabel = new Label(ing.getIcon());
        iconLabel.setFont(Font.font(20));

        // Информация
        VBox infoBox = new VBox(5);
        Label nameLabel = new Label(ing.getName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label detailsLabel = new Label(String.format("%.1f монет/%s", 
            ing.getPricePerUnit(), ing.getUnit()));
        detailsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #654321;");

        // Текущее количество на складе
        int currentStock = cafe.getStock().getOrDefault(ing.getName(), 0);
        Label stockLabel = new Label("На складе: " + currentStock + " " + ing.getUnit());
        stockLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8B4513;");

        infoBox.getChildren().addAll(nameLabel, detailsLabel, stockLabel);

        // ИСПРАВЛЕННЫЙ СПИННЕР 
        double maxPurchaseAmount = 100.0;
        Spinner<Double> amountSpinner = createPurchaseSpinner(maxPurchaseAmount);

        //КНОПКА ПОКУПКИ С ПРИНУДИТЕЛЬНОЙ СИНХРОНИЗАЦИЕЙ 
        Button buyBtn = new Button("Купить");
        buyBtn.setStyle("-fx-background-color: #98FB98; -fx-font-weight: bold; -fx-padding: 8 20;");

        // Сохраняем ссылки для использования в лямбде
        SpinnerValueFactory.DoubleSpinnerValueFactory valueFactory = 
            (SpinnerValueFactory.DoubleSpinnerValueFactory) amountSpinner.getValueFactory();
        TextField editor = amountSpinner.getEditor();

        buyBtn.setOnAction(e -> {
            try {
                // ВАЖНО: ПРИНУДИТЕЛЬНО СИНХРОНИЗИРУЕМ перед получением значения
                syncSpinnerValue(amountSpinner, valueFactory, editor, maxPurchaseAmount);

                // Теперь получаем актуальное значение
                double amount = amountSpinner.getValue();

                System.out.println("Попытка купить: " + amount + " " + ing.getUnit() + " " + ing.getName());

                // Дополнительные проверки
                if (amount <= 0) {
                    showAlert(Alert.AlertType.ERROR, "Ошибка", 
                        "Некорректное количество", 
                        "Количество должно быть больше 0!");
                    return;
                }

                if (amount > maxPurchaseAmount) {
                    showAlert(Alert.AlertType.WARNING, "Предупреждение",
                        "Превышен лимит",
                        String.format("Максимальное количество для покупки - %.1f %s!", 
                            maxPurchaseAmount, ing.getUnit()));

                    // Устанавливаем максимальное значение
                    valueFactory.setValue(maxPurchaseAmount);
                    if (maxPurchaseAmount == Math.floor(maxPurchaseAmount)) {
                        editor.setText(String.format("%d", (int)maxPurchaseAmount));
                    } else {
                        editor.setText(String.format("%.1f", maxPurchaseAmount));
                    }
                    return;
                }

                // Проверяем баланс
                double totalCost = amount * ing.getPricePerUnit();

                if (totalCost > cafe.getBalance()) {
                    double needed = totalCost - cafe.getBalance();
                    showAlert(Alert.AlertType.ERROR, "Недостаточно денег",
                        String.format("Нужно: %.1f монет", totalCost),
                        String.format("У вас: %.0f монет\nНе хватает: %.1f монет",
                            cafe.getBalance(), needed));
                    return;
                }

                // Пытаемся купить
                if (cafe.buyIngredient(ing.getName(), amount)) {
                    // Успешная покупка
                    int newStock = cafe.getStock().getOrDefault(ing.getName(), 0);
                    stockLabel.setText("На складе: " + newStock + " " + ing.getUnit());
                    
                    updateInfoLabels();

                    // Показываем подтверждение
                    showAlert(Alert.AlertType.INFORMATION, "Успех!",
                        ing.getName() + " куплен!",
                        String.format(
                            "✅ Куплено: %.1f %s %s\n" +
                            "💵 Стоимость: %.1f монет\n" +
                            "💰 Новый баланс: %.0f монет\n" +
                            "📦 Теперь на складе: %d %s",
                            amount, ing.getUnit(), ing.getName(),
                            totalCost,
                            cafe.getBalance(),
                            newStock, ing.getUnit()
                        ));

                    log(String.format("✅ Куплено %.1f %s %s за %.1f монет",
                        amount, ing.getUnit(), ing.getName(), totalCost));
                    DatabaseService.saveSupply(ing.getName(), amount, totalCost, cafe.getDay());
                    // Сбрасываем спиннер на минимальное значение
                    valueFactory.setValue(0.1);
                    editor.setText("0.1");

                } else {
                    showAlert(Alert.AlertType.ERROR, "Ошибка",
                        "Не удалось купить " + ing.getName(),
                        "Проверьте баланс и попробуйте снова.");
                }

            } catch (Exception ex) {
                System.err.println("Ошибка при покупке: " + ex.getMessage());
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Ошибка",
                    "Произошла ошибка при покупке",
                    ex.getMessage() != null ? ex.getMessage() : "Неизвестная ошибка");
            }
        });

        productRow.getChildren().addAll(iconLabel, infoBox, amountSpinner, buyBtn);
        return productRow;
    }
    
    //создание сцены кафе
    private void createCafeScene() {
        cafeScene = new VBox(15);
        cafeScene.setPadding(new Insets(20));
        cafeScene.setBackground(new Background(new BackgroundFill(
            Color.web("#FAF0E6"), new CornerRadii(15), Insets.EMPTY)));
    }
    
    //начало рабочего дня
   private void startWorkDay() {
        cafe.startDay();
        if (gameManager.getCurrentCustomers().isEmpty()) {
            gameManager.startNewDay();
        }
        // Очищаем старую сцену
        cafeScene = new VBox();
        cafeScene.setPadding(new Insets(0));

        // ==================== КАРТИНКА ФОНА КАФЕ ====================
        StackPane rootWithBackground = new StackPane();

        // Фон кафе (замени путь на свой)
        try {
            // ЗАГРУЗИ СВОЮ КАРТИНКУ КАФЕ ЗДЕСЬ:
            // Пример: Image cafeImage = new Image(new File("путь/к/cafe_background.png").toURI().toString());
            Image cafeImage = null; // Замени на загрузку своей картинки

            if (cafeImage != null) {
                ImageView cafeBackground = new ImageView(cafeImage);
                cafeBackground.setFitWidth(900);
                cafeBackground.setFitHeight(700);
                cafeBackground.setPreserveRatio(false);
                rootWithBackground.getChildren().add(cafeBackground);
            } else {
                // Временный цветной фон (удали когда будет картинка)
                Rectangle bgRect = new Rectangle(900, 700, Color.web("#FAF0E6"));
                rootWithBackground.getChildren().add(bgRect);

                // Подпись для теста
                Label placeholder = new Label("🏪 ФОН КАФЕ (ЗДЕСЬ БУДЕТ КАРТИНКА)");
                placeholder.setFont(Font.font(20));
                placeholder.setTextFill(Color.GRAY);
                placeholder.setOpacity(0.3);
                rootWithBackground.getChildren().add(placeholder);
            }
        } catch (Exception e) {
            System.out.println("Не удалось загрузить фон кафе: " + e.getMessage());
            // Фон по умолчанию
            Rectangle bgRect = new Rectangle(900, 700, Color.web("#FAF0E6"));
            rootWithBackground.getChildren().add(bgRect);
        }
        // ==================== КОНЕЦ КАРТИНКИ ====================

        // Основной контент поверх фона
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setBackground(new Background(new BackgroundFill(
            Color.rgb(255, 255, 255, 0.85), new CornerRadii(15), Insets.EMPTY)));
        content.setMaxWidth(850);
        content.setMaxHeight(650);

        // Заголовок
        Label title = new Label("🏪 Рабочий день " + cafe.getDay());
        title.setFont(Font.font(28));
        title.setTextFill(TEXT_COLOR);

        // Информация о кафе
        HBox cafeInfo = createCafeInfoPanel();

        // ==================== ПОСЕТИТЕЛИ НА СТУЛЬЯХ ====================
        Label customersTitle = new Label("🐱 Посетители:");
        customersTitle.setFont(Font.font(20));
        customersTitle.setTextFill(TEXT_COLOR);

        HBox chairsDisplay = createChairsDisplay();

        // Кнопки управления
        HBox controlButtons = new HBox(15);
        controlButtons.setAlignment(Pos.CENTER);


        Button endDayBtn = createStyledButton("🏁 Завершить день", BUTTON_COLOR_2);
        endDayBtn.setOnAction(e -> endWorkDay());

        controlButtons.getChildren().addAll(endDayBtn);

        content.getChildren().addAll(title, cafeInfo, customersTitle, 
            chairsDisplay, controlButtons);
        rootWithBackground.getChildren().add(content);
        rootWithBackground.setAlignment(Pos.CENTER);

        cafeScene.getChildren().add(rootWithBackground);

        showScene(cafeScene);
        log("Начат рабочий день " + cafe.getDay());
    }

   //создание инфопанели во время дня, запасы, сотрудники
    private HBox createCafeInfoPanel() {
        HBox cafeInfo = new HBox(20);
        cafeInfo.setAlignment(Pos.CENTER);

        // Панель запасов
        VBox stockBox = new VBox(5);
        stockBox.setPadding(new Insets(10));
        stockBox.setBackground(new Background(new BackgroundFill(
            Color.WHITE, new CornerRadii(8), Insets.EMPTY)));
        stockBox.setPrefWidth(300);

        Label stockTitle = new Label("📦 Запасы:");
        stockTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        stockBox.getChildren().add(stockTitle);

        for (String item : cafe.getStock().keySet()) {
            int amount = cafe.getStock().get(item);
            if (amount > 0) {
                Label itemLabel = new Label("  " + item + ": " + amount + " ед.");
                stockBox.getChildren().add(itemLabel);
            }
        }

        // Панель сотрудников
        VBox employeesBox = new VBox(5);
        employeesBox.setPadding(new Insets(10));
        employeesBox.setBackground(new Background(new BackgroundFill(
            Color.WHITE, new CornerRadii(8), Insets.EMPTY)));
        employeesBox.setPrefWidth(300);

        Label empTitle = new Label("👥 Сотрудники:");
        empTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        employeesBox.getChildren().add(empTitle);

        if (cafe.getEmployees().isEmpty()) {
            Label noEmpLabel = new Label("  Нет сотрудников");
            noEmpLabel.setStyle("-fx-text-fill: gray;");
            employeesBox.getChildren().add(noEmpLabel);
        } else {
            for (Employee emp : cafe.getEmployees()) {
                Label empLabel = new Label("  " + emp.getName() + " (" + 
                    (emp.getType().equals("BARISTA") ? "Бариста" : "Повар") + ")");
                employeesBox.getChildren().add(empLabel);
            }
        }

        cafeInfo.getChildren().addAll(stockBox, employeesBox);
        return cafeInfo;
    }

    //создание стульев отображение
    private HBox createChairsDisplay() {
        HBox chairsRow = new HBox(20);
        chairsRow.setAlignment(Pos.CENTER);
        chairsRow.setPadding(new Insets(10));
        chairsRow.setStyle("-fx-background-color: rgba(139, 69, 19, 0.1); -fx-background-radius: 10;");

        // ==================== НАСТРОЙКА ПОСЕТИТЕЛЕЙ ====================
        // Создаем 5 стульев
        for (int i = 0; i < 5; i++) {
            VBox chair = createChair(i);
            chairsRow.getChildren().add(chair);
        }
        // ==================== КОНЕЦ НАСТРОЙКИ ====================

        return chairsRow;
    }

    //создание стульев основа
    private VBox createChair(int chairNumber) {
        VBox chair = new VBox(5);
        chair.setAlignment(Pos.CENTER);
        chair.setPadding(new Insets(10));
        chair.setBackground(new Background(new BackgroundFill(
            Color.web("#8B4513"), new CornerRadii(10), Insets.EMPTY)));
        chair.setPrefWidth(140); // Увеличили ширину для двух кнопок
        chair.setPrefHeight(200); // Увеличили высоту

        // Номер стула
        Label chairNumberLabel = new Label("Стул " + (chairNumber + 1));
        chairNumberLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-font-weight: bold;");
        chair.getChildren().add(chairNumberLabel);

        // Ищем посетителя на этом стуле
        Customer customerOnChair = null;
        for (Customer customer : gameManager.getCurrentCustomers()) {
            if (customer.getChairPosition() == chairNumber && !customer.isServed() && !customer.hasLeft()) {
                customerOnChair = customer;
                break;
            }
        }

        if (customerOnChair != null) {
            // Есть посетитель
            String emoji = customerOnChair.getEmoji();
            if (emoji == null || emoji.isEmpty()) {
                emoji = "🐱"; // дефолтный эмоджи
            }

            // Отображение посетителя
            Label catEmoji = new Label(emoji);
            catEmoji.setFont(Font.font(36));

            // Информация о посетителе
            Label nameLabel = new Label(customerOnChair.getName());
            nameLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: white; -fx-font-weight: bold;");
            nameLabel.setWrapText(true);
            nameLabel.setMaxWidth(120);

            Label orderLabel = new Label(customerOnChair.getDesiredRecipe().getName());
            orderLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #FFD700;");
            orderLabel.setWrapText(true);
            orderLabel.setMaxWidth(120);

            // ==================== ПАНЕЛЬ КНОПОК ====================
            HBox buttonPanel = new HBox(5);
            buttonPanel.setAlignment(Pos.CENTER);
            final Customer finalCustomer = customerOnChair;

            // Кнопка "Обслужить" (зеленая)
            Button serveBtn = new Button("✅");
            serveBtn.setTooltip(new Tooltip("Обслужить этого котика"));
            serveBtn.setStyle("-fx-background-color: #98FB98; -fx-font-size: 12px; -fx-padding: 5 10; -fx-min-width: 50px;");
            serveBtn.setOnAction(e -> {
                if (finalCustomer != null) {
                    tryServeCustomer(finalCustomer);
                }
            });

            // Кнопка "Отказать" (красная)
            Button rejectBtn = new Button("❌");
            rejectBtn.setTooltip(new Tooltip("Отказать этому котику"));
            rejectBtn.setStyle("-fx-background-color: #FFB6C1; -fx-font-size: 12px; -fx-padding: 5 10; -fx-min-width: 50px;");
            rejectBtn.setOnAction(e -> {
                if (finalCustomer != null) {
                    tryRejectCustomer(finalCustomer);
                }
            });

            // Проверяем можем ли обслужить (есть ли ингредиенты и сотрудник)
            if (!canServeCustomer(customerOnChair)) {
                serveBtn.setDisable(true);
                serveBtn.setTooltip(new Tooltip("Нельзя обслужить: нет ингредиентов или сотрудника"));
                serveBtn.setStyle("-fx-background-color: #CCCCCC; -fx-font-size: 12px; -fx-padding: 5 10;");
            }

            buttonPanel.getChildren().addAll(serveBtn, rejectBtn);
            // ==================== КОНЕЦ ПАНЕЛИ КНОПОК ====================

            chair.getChildren().addAll(catEmoji, nameLabel, orderLabel, buttonPanel);

        } else {
            // Пустой стул
            Label emptyLabel = new Label("🪑");
            emptyLabel.setFont(Font.font(36));
            emptyLabel.setTextFill(Color.web("#D2B48C"));

            Label waitingLabel = new Label("Свободно");
            waitingLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #D2B48C;");

            chair.getChildren().addAll(emptyLabel, waitingLabel);
        }

        return chair;
    }

    //проверка можно ли обслужить(есть ли ингредиенты и сотрудники
    private boolean canServeCustomer(Customer customer) {
        if (customer == null) return false;

        Recipe recipe = customer.getDesiredRecipe();

        // 1. Проверка ингредиентов
        if (!recipe.canPrepare(cafe.getStock())) {
            return false;
        }

        // 2. Проверка сотрудников
        String requiredType = recipe.getType().equals("COFFEE") ? "BARISTA" : "CHEF";
        boolean hasEmployee = false;

        for (Employee emp : cafe.getEmployees()) {
            if (emp.getType().equals(requiredType)) {
                hasEmployee = true;
                break;
            }
        }

        return hasEmployee;
    }

    //отказ клиенту
    private void tryRejectCustomer(Customer customer) {
        if (customer == null || customer.isServed() || customer.hasLeft()) {
            return;
        }

        // 2. Убираем из списка текущих
        gameManager.getCurrentCustomers().remove(customer);

        // 3. Штраф за отказ
        cafe.updateReputation(-10); // Больший штраф за отказ
        log("❌ Вы отказали " + customer.getName() + ". Репутация -10!");

        // 4. Добавляем нового из очереди
        addNewCustomersToEmptyChairs();

        // 5. Обновляем интерфейс
        updateCafeSceneImmediately();
    }

    //обновление сцены рабочего дня(убираем обслуженых, новых на пустые стулья, проверяем закончен ли день
    private void updateCafeScene() {
        // 1. Убираем обслуженных
        gameManager.removeLeftCustomers();

        // 2. Добавляем новых на пустые стулья
        addNewCustomersToEmptyChairs();

        // 3. Проверяем завершен ли день
        if (gameManager.isDayFinished()) {
            endWorkDay();
            return;
        }

        // 4. Просто пересоздаем сцену с текущими посетителями
        recreateCafeSceneSimple();
    }

    // Новый упрощенный метод:
    private void recreateCafeSceneSimple() {
        // Сохраняем текущих посетителей
        ArrayList<Customer> currentCustomers = new ArrayList<>(gameManager.getCurrentCustomers());

        // Создаем новую сцену
        startWorkDay();

        // Восстанавливаем посетителей
        gameManager.getCurrentCustomers().clear();
        gameManager.getCurrentCustomers().addAll(currentCustomers);
    }

    //Добавление новых на пустые стулья
    private void addNewCustomersToEmptyChairs() {
        int addedCount = 0;

        while (gameManager.canAddMoreCustomers()) {
            boolean added = gameManager.addNewCustomerToEmptyChair();
            if (added) {
                addedCount++;
            } else {
                break;
            }
        }

        if (addedCount > 0) {
            log("🐱 Пришло новых посетителей: " + addedCount);
        }
    }

    //попытка обслужить клиента! 
    private void tryServeCustomer(Customer customer) {
        if (customer == null || customer.isServed() || customer.hasLeft()) {
            return;
        }

        Recipe recipe = customer.getDesiredRecipe();

        // Проверка ингредиентов
        if (!recipe.canPrepare(cafe.getStock())) {
            log("❌ Не хватает ингредиентов для " + recipe.getName());
            return;
        }

        // Проверка сотрудников
        String requiredType = recipe.getType().equals("COFFEE") ? "BARISTA" : "CHEF";
        Employee assignedEmp = null;

        for (Employee emp : cafe.getEmployees()) {
            if (emp.getType().equals(requiredType)) {
                assignedEmp = emp;
                break;
            }
        }

        if (assignedEmp == null) {
            log("Нужен " + (requiredType.equals("BARISTA") ? "бариста" : "повар"));
            return;
        }

        // Приготовление и обслуживание
        if (cafe.prepareDish(recipe, assignedEmp)) {
            // 1. ОБЯЗАТЕЛЬНО используем gameManager.serveCustomer()
            gameManager.serveCustomer(customer); // ← ЭТО УВЕЛИЧИВАЕТ СЧЕТЧИК!

            log("✅ " + customer.getName() + " обслужен и ушел!");
            // Сохраняем заказ в БД
            try {
                int orderId = cafe.getDay() * 100 + (int)(Math.random() * 100);
                int itemId = recipe.getName().hashCode(); // генерируем ID из названия
                int empId = cafe.getEmployees().indexOf(assignedEmp) + 1; // получаем ID сотрудника

                DatabaseService.saveOrder(empId, customer.getName(), cafe.getDay(), recipe.getPrice());
            } catch (Exception ex) {
                log("⚠️ Не удалось сохранить заказ в БД: " + ex.getMessage());
            }
            // 2. Удаляем из списка текущих посетителей (чтобы не отображался)
            gameManager.getCurrentCustomers().remove(customer);

            // 3. Проверяем можно ли добавить нового
            addNewCustomersToEmptyChairs();

            // 4. Обновляем интерфейс
            updateCafeSceneImmediately();
        }
    }
    
    //срочное обновление сцена рабочего дня, убираем ушедших,, также стулья проверяем
    private void updateCafeSceneImmediately() {
        // 1. Убираем ушедших
        gameManager.removeLeftCustomers();

        // 2. Проверяем завершен ли день
        if (gameManager.isDayFinished()) {
            endWorkDay();
            return;
        }

        // 3. Находим и обновляем панель со стульями
        if (cafeScene != null) {
            for (Node node : cafeScene.getChildren()) {
                if (node instanceof StackPane) {
                    StackPane stackPane = (StackPane) node;
                    for (Node child : stackPane.getChildren()) {
                        if (child instanceof VBox) {
                            VBox content = (VBox) child;
                            for (int i = 0; i < content.getChildren().size(); i++) {
                                Node contentChild = content.getChildren().get(i);
                                if (contentChild instanceof HBox) {
                                    HBox chairsRow = (HBox) contentChild;
                                    if (chairsRow.getChildren().size() == 5) {
                                        // Обновляем стулья
                                        chairsRow.getChildren().clear();
                                        for (int chairNum = 0; chairNum < 5; chairNum++) {
                                            chairsRow.getChildren().add(createChair(chairNum));
                                        }
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Если не нашли, пересоздаем сцену
        updateCafeScene();
    }

    //Генерируем новых сотрудников каждый 3й день, если все были заняты
    private void generateNewEmployeesIfNeeded() {
        // Каждый 3-й день появляется новый случайный сотрудник
        if (cafe.getDay() % 3 == 0 && availableEmployees.size() < 6) {
            String[] baristaNames = {"Барсик", "Кофеин", "Латте", "Эспрессо", "Мока", "Фраппе"};
            String[] chefNames = {"Шеф Мурзик", "Рыбак Васька", "Сладкоежка", "Пирожок", "Пончик", "Вафелька"};

            Random random = new Random();

            // Добавляем случайного бариста или повара
            if (random.nextBoolean()) {
                String name = baristaNames[random.nextInt(baristaNames.length)] + " " + (cafe.getDay());
                Employee newEmp = new Employee(
                    name, 
                    "BARISTA", 
                    60 + random.nextInt(30), // скорость 60-90
                    50 + random.nextInt(40), // аккуратность 50-90
                    40 + random.nextInt(50), // обучаемость 40-90
                    120 + random.nextInt(80), // зарплата 120-200
                    ""
                );
                availableEmployees.add(newEmp);
                log("Появился новый кандидат на работу: " + name + " (Бариста)");
            } else {
                String name = chefNames[random.nextInt(chefNames.length)] + " " + (cafe.getDay());
                Employee newEmp = new Employee(
                    name, 
                    "CHEF", 
                    50 + random.nextInt(40), // скорость 50-90
                    60 + random.nextInt(35), // аккуратность 60-95
                    55 + random.nextInt(40), // обучаемость 55-95
                    150 + random.nextInt(100), // зарплата 150-250
                    ""
                );
                availableEmployees.add(newEmp);
                log("Появился новый кандидат на работу: " + name + " (Повар)");
            }
        }
    }

    //добавление клиента на стул
    private void addNewCustomerToChair(int chairNumber) {
        // Проверяем общее количество посетителей за день
        int totalServed = gameManager.getCustomersServedToday();
        int totalForDay = gameManager.getTotalCustomersForDay();

        if (totalServed < totalForDay) {
            String[] catNames = {"Новый гость 1", "Новый гость 2", "Новый гость 3"};
            String[] catEmojis = {"😸", "😺", "😻"};

            String name = catNames[new Random().nextInt(catNames.length)];
            String emoji = catEmojis[new Random().nextInt(catEmojis.length)];
            Recipe randomRecipe = cafe.getMenu().get(new Random().nextInt(cafe.getMenu().size()));

            Customer newCustomer = new Customer(name, randomRecipe);
            newCustomer.setEmoji(emoji);
            newCustomer.setChairPosition(chairNumber);
            gameManager.getCurrentCustomers().add(newCustomer);

            log("На стул " + (chairNumber + 1) + " пришел новый посетитель!");
        }
    }

    //вопрос, хотим ли перезагрузить
     private void showRestartConfirmation() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Перезапуск игры");
        alert.setHeaderText("Вы точно хотите перезапустить игру?");
        alert.setContentText("Весь прогресс будет потерян!");

        ButtonType yesButton = new ButtonType("Да, перезапустить", ButtonBar.ButtonData.OK_DONE);
        ButtonType noButton = new ButtonType("Нет, отмена", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(yesButton, noButton);

        alert.showAndWait().ifPresent(response -> {
            if (response == yesButton) {
                restartGame();
            }
        });
    }
     
    //информация перезагрузки при достижении цели
    private void showRestartConfirmation(String achievementMessage) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("🎉 ПОЗДРАВЛЯЕМ!");
        alert.setHeaderText("ДОСТИЖЕНИЕ: " + achievementMessage);
        alert.setContentText("Хотите начать новую игру с сохранением достижения?");

        ButtonType yesButton = new ButtonType("Да, начать заново", ButtonBar.ButtonData.OK_DONE);
        ButtonType noButton = new ButtonType("Нет, продолжить", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(yesButton, noButton);

        alert.showAndWait().ifPresent(response -> {
            if (response == yesButton) {
                restartGame();
                log("🏆 Достижение засчитано: " + achievementMessage);
            }
        });
    }
    
    //итоги рабочего дня
   private void endWorkDay() {
    // Показываем итоги ПЕРЕД сбросом
    log("========================");
    log("День " + cafe.getDay() + " завершен!");
    log("Обслужено: " + gameManager.getCustomersServedToday() + 
        "/" + gameManager.getTotalCustomersForDay());
    log("========================");

    double currentBalance = cafe.getBalance();
    
    // Считаем доход и расход за день (примерно)
    // В реальности нужно хранить эти значения, но для сохранения сделаем так:
    double dailyIncome = gameManager.getCustomersServedToday() * 300; // примерный доход
    double dailyExpenses = 0;
    for (Employee emp : cafe.getEmployees()) {
        dailyExpenses += emp.getSalary();
    }
    
    // Завершаем день в кафе
    cafe.endDay();
    
    // Сохраняем в БД
    try {
      	DatabaseService.saveDailyRevenue(cafe.getDay(), dailyIncome, dailyExpenses);
    } catch (Exception e) {
        log("⚠️ Ошибка сохранения в БД: " + e.getMessage());
    }
    
    if (currentBalance >= 20000) {
        showRestartConfirmation("Цель достигнута");
    }

    // Сбрасываем менеджер для нового дня
    gameManager.resetForNewDay();

    updateInfoLabels();
    showScene(mainMenu);
}

    //удаление блюда
   private void showDeleteConfirmation(CustomRecipe recipe) {
       Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
       alert.setTitle("Удаление блюда");
       alert.setHeaderText("Вы точно хотите удалить \"" + recipe.getName() + "\"?");
       alert.setContentText("Это действие нельзя отменить!\n" +
                           "Блюдо пропадет из меню и его нельзя будет приготовить.");

       ButtonType yesButton = new ButtonType("Да, удалить", ButtonBar.ButtonData.OK_DONE);
       ButtonType noButton = new ButtonType("Нет, отмена", ButtonBar.ButtonData.CANCEL_CLOSE);

       alert.getButtonTypes().setAll(yesButton, noButton);

       alert.showAndWait().ifPresent(type -> {
           if (type == yesButton) {
               deleteRecipe(recipe);
           }
       });
   }
   //удаление рецепта
   private void deleteRecipe(CustomRecipe recipe) {
       try {
           // Удаляем из кастомных рецептов
           cafe.getCustomRecipes().remove(recipe);

           // Удаляем из основного меню
           cafe.getMenu().remove(recipe);

           log("🗑️ Удалено блюдо: " + recipe.getName());

           // Обновляем интерфейс
           updateRecipeEditorContent();

           // Показываем подтверждение
           showAlert(Alert.AlertType.INFORMATION, "Успех!", 
               "Блюдо удалено", 
               "Блюдо \"" + recipe.getName() + "\" успешно удалено из меню.");

       } catch (Exception e) {
           showAlert(Alert.AlertType.ERROR, "Ошибка", 
               "Не удалось удалить блюдо", 
               e.getMessage());
       }
   }
   
   //изменение рецепта
   private void showEditRecipeDialog(CustomRecipe recipe) {
       Dialog<CustomRecipe> dialog = new Dialog<>();
       dialog.setTitle("Редактирование блюда");
       dialog.setHeaderText("Редактируйте блюдо: " + recipe.getName());

       ButtonType saveButton = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
       dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

       GridPane grid = new GridPane();
       grid.setHgap(10);
       grid.setVgap(10);
       grid.setPadding(new Insets(20, 150, 10, 10));

       // Поля для редактирования
       Label nameLabel = new Label(recipe.getName());
       nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

       // Только цена, время и репутация можно менять
       TextField priceField = new TextField(String.valueOf(recipe.getPrice()));
       priceField.setPromptText("Цена");

       TextField timeField = new TextField(String.valueOf(recipe.getPreparationTime()));
       timeField.setPromptText("Время приготовления");

       TextField repField = new TextField(String.valueOf(recipe.getReputationReward()));
       repField.setPromptText("Бонус репутации");

       // Ингредиенты (только просмотр)
       Label ingLabel = new Label("Ингредиенты (нельзя изменить):");
       ingLabel.setStyle("-fx-font-weight: bold;");

       VBox ingredientsBox = new VBox(5);
       for (String ing : recipe.getIngredients().keySet()) {
           Label ingItem = new Label("• " + ing + ": " + recipe.getIngredients().get(ing) + " ед.");
           ingredientsBox.getChildren().add(ingItem);
       }

       // Расположение элементов
       grid.add(new Label("Название:"), 0, 0);
       grid.add(nameLabel, 1, 0);
       grid.add(new Label("Цена:"), 0, 1);
       grid.add(priceField, 1, 1);
       grid.add(new Label("Время:"), 0, 2);
       grid.add(timeField, 1, 2);
       grid.add(new Label("Репутация:"), 0, 3);
       grid.add(repField, 1, 3);
       grid.add(ingLabel, 0, 4);
       grid.add(ingredientsBox, 1, 4);

       dialog.getDialogPane().setContent(grid);

       dialog.setResultConverter(dialogButton -> {
           if (dialogButton == saveButton) {
               try {
                   // Проверяем новые значения
                   int newPrice = Integer.parseInt(priceField.getText());
                   int newTime = Integer.parseInt(timeField.getText());
                   int newRep = Integer.parseInt(repField.getText());

                   // Валидация
                   if (newPrice <= 0 || newPrice > 1000) {
                       showAlert(Alert.AlertType.ERROR, "Ошибка", 
                           "Некорректная цена", "Цена должна быть от 1 до 1000 монет");
                       return null;
                   }

                   if (newTime <= 0 || newTime > 60) {
                       showAlert(Alert.AlertType.ERROR, "Ошибка", 
                           "Некорректное время", "Время должно быть от 1 до 60 единиц");
                       return null;
                   }

                   if (newRep < 0 || newRep > 50) {
                       showAlert(Alert.AlertType.ERROR, "Ошибка", 
                           "Некорректная репутация", "Репутация должна быть от 0 до 50");
                       return null;
                   }

                   // Обновляем рецепт
                   recipe.setPrice(newPrice);
                   recipe.setPreparationTime(newTime);
                   recipe.setReputationReward(newRep);

                   return recipe; // Возвращаем обновленный рецепт

               } catch (NumberFormatException e) {
                   showAlert(Alert.AlertType.ERROR, "Ошибка", 
                       "Некорректный ввод", "Введите корректные числа");
                   return null;
               }
           }
           return null;
       });

       dialog.showAndWait().ifPresent(updatedRecipe -> {
           if (updatedRecipe != null) {
               log("✏️ Обновлено блюдо: " + recipe.getName());
               updateRecipeEditorContent();

               showAlert(Alert.AlertType.INFORMATION, "Успех!", 
                   "Блюдо обновлено", 
                   "Блюдо \"" + recipe.getName() + "\" успешно обновлено.");
           }
       });
   }
    
   //создание дизайна кнопки
    private Button createStyledButton(String text, Color color) {
        Button btn = new Button(text);
        btn.setStyle(String.format(
            "-fx-background-color: %s; -fx-font-size: 14px; -fx-padding: 12 24; " +
            "-fx-font-weight: bold; -fx-background-radius: 8;",
            color.toString().replace("0x", "#")
        ));
        btn.setMinWidth(200);
        return btn;
    }
    
    //показать сцену
    private void showScene(Pane scene) {
        rootStack.getChildren().clear();
        rootStack.getChildren().add(scene);
    }
    
    private void log(String message) {
        String time = String.format("[День %d] ", cafe.getDay());
        logArea.appendText(time + message + "\n");
        System.out.println(message);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}