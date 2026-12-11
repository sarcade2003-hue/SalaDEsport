package md.club.sportiv;

/**
 * Modelul unui membru al clubului sportiv (cu abonamentul său).
 */
public class Member {
    private long id;
    private String name;
    private String phone;
    private int age;
    private String sport;          // Fitness, Box, Înot, Tenis, Yoga
    private String subscription;   // Lunar, Trimestrial, Anual
    private String startDate;      // dd.MM.yyyy
    private boolean sauna;
    private boolean personalTrainer;
    private int trainingsPerWeek;  // 1..7
    private boolean active;

    public Member() { }

    public Member(long id, String name, String phone, int age, String sport, String subscription,
                  String startDate, boolean sauna, boolean personalTrainer,
                  int trainingsPerWeek, boolean active) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.age = age;
        this.sport = sport;
        this.subscription = subscription;
        this.startDate = startDate;
        this.sauna = sauna;
        this.personalTrainer = personalTrainer;
        this.trainingsPerWeek = trainingsPerWeek;
        this.active = active;
    }

    /** Numărul de luni ale abonamentului. */
    public int getMonths() {
        if ("Anual".equals(subscription)) return 12;
        if ("Trimestrial".equals(subscription)) return 3;
        return 1;
    }

    /** Prețul lunar de bază în funcție de sport (lei). */
    public static int basePrice(String sport) {
        if (sport == null) return 400;
        switch (sport) {
            case "Box": return 500;
            case "Înot": return 600;
            case "Tenis": return 700;
            case "Yoga": return 350;
            default: return 400; // Fitness
        }
    }

    /** Calculul costului total al abonamentului (indicator specific domeniului). */
    public double getTotalPrice() {
        int months = getMonths();
        double price = basePrice(sport) * months;
        if (months == 3) price *= 0.90;   // reducere 10%
        if (months == 12) price *= 0.80;  // reducere 20%
        if (sauna) price += 100 * months;
        if (personalTrainer) price += 300 * months;
        return price;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
    public String getSubscription() { return subscription; }
    public void setSubscription(String subscription) { this.subscription = subscription; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public boolean isSauna() { return sauna; }
    public void setSauna(boolean sauna) { this.sauna = sauna; }
    public boolean isPersonalTrainer() { return personalTrainer; }
    public void setPersonalTrainer(boolean personalTrainer) { this.personalTrainer = personalTrainer; }
    public int getTrainingsPerWeek() { return trainingsPerWeek; }
    public void setTrainingsPerWeek(int trainingsPerWeek) { this.trainingsPerWeek = trainingsPerWeek; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return name;
    }
}
