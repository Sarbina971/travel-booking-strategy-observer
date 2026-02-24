import java.util.*;

// =======================
// STRATEGY PATTERN
// =======================

interface ICostCalculationStrategy {
    double calculateCost(TravelRequest request);
}

class TravelRequest {
    double distance;
    int passengers;
    String serviceClass;
    boolean isChild;
    boolean isSenior;

    public TravelRequest(double distance, int passengers, String serviceClass, boolean isChild, boolean isSenior) {
        this.distance = distance;
        this.passengers = passengers;
        this.serviceClass = serviceClass;
        this.isChild = isChild;
        this.isSenior = isSenior;
    }
}

//  Самолет
class FlightStrategy implements ICostCalculationStrategy {
    public double calculateCost(TravelRequest request) {
        double base = request.distance * 0.5;

        if (request.serviceClass.equalsIgnoreCase("business")) base *= 1.5;
        if (request.isChild) base *= 0.7;
        if (request.isSenior) base *= 0.8;

        return base * request.passengers;
    }
}

//  Поезд
class TrainStrategy implements ICostCalculationStrategy {
    public double calculateCost(TravelRequest request) {
        double base = request.distance * 0.3;

        if (request.serviceClass.equalsIgnoreCase("business")) base *= 1.3;
        if (request.isChild) base *= 0.75;
        if (request.isSenior) base *= 0.85;

        return base * request.passengers;
    }
}

//  Автобус
class BusStrategy implements ICostCalculationStrategy {
    public double calculateCost(TravelRequest request) {
        double base = request.distance * 0.2;

        if (request.isChild) base *= 0.8;
        if (request.isSenior) base *= 0.9;

        return base * request.passengers;
    }
}

// Контекст
class TravelBookingContext {
    private ICostCalculationStrategy strategy;

    public void setStrategy(ICostCalculationStrategy strategy) {
        this.strategy = strategy;
    }

    public double calculate(TravelRequest request) {
        if (strategy == null) throw new IllegalStateException("Стратегия таңдалмаған!");
        return strategy.calculateCost(request);
    }
}

// =======================
// OBSERVER PATTERN
// =======================

interface IObserver {
    void update(String stock, double price);
}

interface ISubject {
    void subscribe(String stock, IObserver observer);
    void unsubscribe(String stock, IObserver observer);
    void notifyObservers(String stock);
}

// Биржа
class StockExchange implements ISubject {
    private Map<String, List<IObserver>> observers = new HashMap<>();
    private Map<String, Double> prices = new HashMap<>();

    public void setPrice(String stock, double price) {
        prices.put(stock, price);
        notifyObservers(stock);
    }

    public void subscribe(String stock, IObserver observer) {
        observers.computeIfAbsent(stock, k -> new ArrayList<>()).add(observer);
        System.out.println("Подписка: " + stock);
    }

    public void unsubscribe(String stock, IObserver observer) {
        if (observers.containsKey(stock)) {
            observers.get(stock).remove(observer);
        }
    }

    public void notifyObservers(String stock) {
        if (observers.containsKey(stock)) {
            for (IObserver o : observers.get(stock)) {
                o.update(stock, prices.get(stock));
            }
        }
    }
}

//  Трейдер
class Trader implements IObserver {
    private String name;

    public Trader(String name) {
        this.name = name;
    }

    public void update(String stock, double price) {
        System.out.println(name + " көрді: " + stock + " = " + price);
    }
}

//  Робот
class TradingRobot implements IObserver {
    private double threshold;

    public TradingRobot(double threshold) {
        this.threshold = threshold;
    }

    public void update(String stock, double price) {
        if (price > threshold) {
            System.out.println("Robot: Сату " + stock);
        } else {
            System.out.println("Robot: Сатып алу " + stock);
        }
    }
}

// =======================
// MAIN (БАРЛЫҒЫ ОСЫНДА)
// =======================

public class Main {
    public static void main(String[] args) {

        // ===== STRATEGY DEMO =====
        TravelBookingContext context = new TravelBookingContext();

        TravelRequest request = new TravelRequest(1000, 2, "business", false, false);

        context.setStrategy(new FlightStrategy());
        System.out.println(" Flight: " + context.calculate(request));

        context.setStrategy(new TrainStrategy());
        System.out.println(" Train: " + context.calculate(request));

        context.setStrategy(new BusStrategy());
        System.out.println(" Bus: " + context.calculate(request));


        System.out.println("\n===== БИРЖА =====");

        // ===== OBSERVER DEMO =====
        StockExchange exchange = new StockExchange();

        Trader t1 = new Trader("Aruzhan");
        Trader t2 = new Trader("Dias");

        TradingRobot robot = new TradingRobot(100);

        exchange.subscribe("AAPL", t1);
        exchange.subscribe("AAPL", robot);
        exchange.subscribe("GOOG", t2);

        exchange.setPrice("AAPL", 120);
        exchange.setPrice("GOOG", 80);
    }
}