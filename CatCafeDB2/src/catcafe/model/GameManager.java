package catcafe.model;

import java.util.ArrayList;
import java.util.Random;

public class GameManager {
    private Cafe cafe; //экземпляр кафе, хранит меню, репутацию, день
    private ArrayList<Customer> currentCustomers; //список текущих посетителей
    private Random random; //генератор случайных чисел
    
    // Константы
    private static final int MAX_CHAIRS = 5;      //стулья
    private static final int MAX_DAILY_ORDERS = 8;//посетители
    
    // ВСЕ СЧЕТЧИКИ ДЛЯ ОДНОГО ДНЯ
    private int totalCustomersForDay;      // Сколько ВСЕГО будет посетителей за день
    private int customersServedToday;      // Сколько уже ОБСЛУЖЕНО
    private int customersAddedToday;       // Сколько уже ДОБАВЛЕНО на стулья
    private int dayNumber;                 // Номер текущего дня
    
    //конструктор
    public GameManager(Cafe cafe) {
        this.cafe = cafe;
        this.currentCustomers = new ArrayList<>();
        this.random = new Random();
        resetForNewDay();}//инициализируем счетчики для нового дня
    
    
    // СБРОС ДЛЯ НОВОГО ДНЯ
    public void resetForNewDay() {
        currentCustomers.clear(); //очищаем список посетителей
        totalCustomersForDay = 0; //сбрасываем все счетчики
        customersServedToday = 0;
        customersAddedToday = 0;
        dayNumber = cafe.getDay();}//получаем текущий день
    
    
    // НАЧАТЬ НОВЫЙ ДЕНЬ 
    public void startNewDay() {
        resetForNewDay();//инициализируем счетчики
        // Сколько всего посетителей будет сегодня (4-8)
        totalCustomersForDay = random.nextInt(MAX_DAILY_ORDERS - 3) + 4;
        
        // Создаем первых посетителей (сколько поместится на стулья)
        //делим посетители на партии, тк сначала сядет только 5
        int firstBatch = Math.min(totalCustomersForDay, MAX_CHAIRS);
        createNewCustomers(firstBatch);//создаем посетителей!(сколько влезает)
        
        System.out.println("=== ДЕНЬ " + dayNumber + " ===");
        System.out.println("Всего посетителей: " + totalCustomersForDay);
        System.out.println("Первая партия: " + firstBatch);}
    
    
    //СОЗДАТЬ НОВЫХ ПОСЕТИТЕЛЕЙ 
    private void createNewCustomers(int count) {
        String[] catNames = {"Мурзик", "Барсик", "Рыжик", "Снежок", "Васька", "Мурка"};
        String[] catEmojis = {"😸", "😺", "😻", "😽", "😼", "😾"};
        //цикл создания
        for (int i = 0; i < count; i++) {
            // Находим свободный стул
            int freeChair = findFreeChair();
            if (freeChair == -1) break; // Нет свободных стульев
            
            //генерируем имя, эмодзи, блюдо рандомом из меню или из выше списка строк
            String name = catNames[random.nextInt(catNames.length)] + " " + (customersAddedToday + 1);
            String emoji = catEmojis[random.nextInt(catEmojis.length)];
            Recipe randomRecipe = cafe.getMenu().get(random.nextInt(cafe.getMenu().size()));
            
            //создаем посетителя и устанавливаем ему после эмодзи и позицию стула
            Customer customer = new Customer(name, randomRecipe);
            customer.setEmoji(emoji);
            customer.setChairPosition(freeChair);
            
            //добавляем в список текущих посетителей, обновляем счетчик сегодняшних
            currentCustomers.add(customer);
            customersAddedToday++;
            
            System.out.println("Создан: " + name + " на стуле " + freeChair);
        } }
    
    // НАЙТИ СВОБОДНЫЙ СТУЛ 
    private int findFreeChair() {
        //массив для отслеживания занятых тульев
        boolean[] occupied = new boolean[MAX_CHAIRS];
        
        //отмечаем занятые стулья( клиент не ушел и не обслужен, тогда его сажают)
        for (Customer customer : currentCustomers) {
            if (!customer.isServed() && !customer.hasLeft()) {
                int chair = customer.getChairPosition();
                //проверяем номер стула -- отмечаем занятым
                if (chair >= 0 && chair < MAX_CHAIRS) {
                    occupied[chair] = true;
                }
            }
        }
        //ищем первый свободный стул 
        for (int i = 0; i < MAX_CHAIRS; i++) {
            if (!occupied[i]) return i;//возвращаем его номер
        }
        return -1;}
    
    
    //ОБСЛУЖИТЬ ПОСЕТИТЕЛЯ
    public void serveCustomer(Customer customer) {
        //посетитель существует + не обслужен
        if (customer != null && !customer.isServed()) {
            customer.serve();//обслуживаем
            customersServedToday++; //  увеличиваем счетчик обслуженых сегодня
            System.out.println("✅ Обслужен: " + customer.getName() + 
                             " (" + customersServedToday + "/" + totalCustomersForDay + ")");
        }}
    
    
    // ДОБАВИТЬ НОВОГО НА СВОБОДНЫЙ СТУЛ 
    public boolean addNewCustomerToEmptyChair() {
        // Проверяем можно ли добавить еще
        if (!canAddMoreCustomers()) return false;
        
        //проверяем наличие стула
        int freeChair = findFreeChair();
        if (freeChair == -1) return false; // Нет свободных стульев
        
        // Создаем нового
        String[] names = {"Новый гость", "Свежий кот"};
        String[] emojis = {"😺", "😸"};
        
        //рандом имя, эмодзи, рецепт
        String name = names[random.nextInt(names.length)] + " " + (customersAddedToday + 1);
        String emoji = emojis[random.nextInt(emojis.length)];
        Recipe randomRecipe = cafe.getMenu().get(random.nextInt(cafe.getMenu().size()));
        
        //создаем посетителя
        Customer newCustomer = new Customer(name, randomRecipe);
        newCustomer.setEmoji(emoji);
        newCustomer.setChairPosition(freeChair);
        
        //добавляем к сегодняшним(текущим), +обновляем счетчик
        currentCustomers.add(newCustomer);
        customersAddedToday++;
        
        System.out.println("➕ Новый на стуле " + freeChair + ": " + name);
        return true;}
    
    
    // ПРОВЕРКИ
    //МОЖНО ли добавить в зал ещё клиентов
    public boolean canAddMoreCustomers() {
        // Можно добавить если:
        // 1. Еще не все посетители дня добавлены 2. И есть свободные стулья
        return customersAddedToday < totalCustomersForDay && findFreeChair() != -1;}
    
    
   // Закончен ли день
    public boolean isDayFinished() {
        // День завершен когда:
        // 1. Все посетители дня либо обслужены, либо ушли 2. И нет ожидающих на стульях
        System.out.println("=== Проверка завершения дня ===");
        System.out.println("Добавлено сегодня: " + customersAddedToday + "/" + totalCustomersForDay);
        System.out.println("Обслужено сегодня: " + customersServedToday + "/" + totalCustomersForDay);
        System.out.println("Ожидающих: " + getWaitingCustomersCount());

        // Проверяем все ли посетители дня добавлены
        if (customersAddedToday < totalCustomersForDay) {
            System.out.println("Еще не все посетители добавлены!");
            return false;}

        // Проверяем все ли обслужены
        if (customersServedToday < totalCustomersForDay) {
            System.out.println("Еще не все посетители обслужены!");
            return false;}

        // Проверяем нет ли ожидающих
        if (getWaitingCustomersCount() > 0) {
            System.out.println("Есть ожидающие посетители!");
            return false;}

        System.out.println("День завершен!");
        return true;}
    
    //количество ожидающих котят
    private int getWaitingCustomersCount() {
        int waiting = 0;
        for (Customer customer : currentCustomers) {
            if (!customer.isServed() && !customer.hasLeft()) {
                waiting++;
            }}
        return waiting;}
    
    
    //убираем ушедших котят
    public void removeLeftCustomers() {
        ArrayList<Customer> toRemove = new ArrayList<>();
        for (Customer customer : currentCustomers) {
            if (customer.hasLeft()) {
                toRemove.add(customer);
                cafe.updateReputation(-5);//штраф к репутации, если котик ушёл)
                System.out.println("😿 Ушел: " + customer.getName());
            }}
        currentCustomers.removeAll(toRemove); }
   
    // Убираем обслуженных котят
    public void cleanServedCustomers() {
        ArrayList<Customer> toRemove = new ArrayList<>();
        for (Customer customer : currentCustomers) {
            if (customer.isServed()) {
                toRemove.add(customer);
                System.out.println("Удален обслуженный: " + customer.getName());
            }}
        
        currentCustomers.removeAll(toRemove);}
    
    // ============ ГЕТТЕРЫ ============
    public ArrayList<Customer> getCurrentCustomers() { return currentCustomers; }
    public int getTotalCustomersForDay() { return totalCustomersForDay; }
    public int getCustomersServedToday() { return customersServedToday; }
    public int getCustomersAddedToday() { return customersAddedToday; }
    public Cafe getCafe() { return cafe; }
}