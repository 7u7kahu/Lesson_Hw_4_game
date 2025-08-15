import java.util.Random;

public class Lesson_Hw_4_game {
    public static int bossHealth = 700;
    public static int bossDamage = 50;
    public static String bossDefence;
    public static int[] heroesHealth = {280, 270, 250, 280, 500, 250, 220, 280};
    public static int[] heroesDamage = {20, 15, 10, 0, 5, 15, 0, 25};
    public static String[] heroesAttackType = {"Physical", "Magical", "Kinetic", "Medic", "Golem", "Lucky", "Witcher", "Thor"};
    public static int roundNumber;
    public static boolean witcherUsedAbility = false;
    public static boolean bossStunned = false;

    public static Random random = new Random();

    public static void main(String[] args) {
        printStatistics();
        while (!isGameOver()) {
            playRound();
        }
    }

    public static void witcherRevive() {
        int witcherIndex = 6;
        if (!witcherUsedAbility && heroesHealth[witcherIndex] > 0) {
            for (int i = 0; i < heroesHealth.length; i++) {
                if (heroesHealth[i] <= 0 && i != witcherIndex) {
                    heroesHealth[i] = heroesHealth[witcherIndex];
                    heroesHealth[witcherIndex] = 0;
                    witcherUsedAbility = true;
                    System.out.println("Witcher revived " + heroesAttackType[i] + " and sacrificed himself!");
                    break;
                }
            }
        }
    }

    public static void medicHeal() {
        int healAmount = 40;
        int medicIndex = 3;
        if (heroesHealth[medicIndex] > 0) {
            for (int i = 0; i < heroesHealth.length; i++) {
                if (i != medicIndex && heroesHealth[i] > 0 && heroesHealth[i] < 100) {
                    heroesHealth[i] += healAmount;
                    System.out.println("Medic healed " + heroesAttackType[i] + " for " + healAmount + " HP");
                    break;
                }
            }
        }
    }

    public static boolean isGameOver() {
        if (bossHealth <= 0) {
            System.out.println("Heroes won!!!");
            return true;
        }
        boolean allHeroesDead = true;
        for (int health : heroesHealth) {
            if (health > 0) {
                allHeroesDead = false;
                break;
            }
        }
        if (allHeroesDead) {
            System.out.println("Boss won!!!");
            return true;
        }
        return false;
    }

    public static void playRound() {
        roundNumber++;
        chooseBossDefence();

        if (!bossStunned) {
            bossAttack();
        } else {
            System.out.println("Boss is stunned and skips this round!");
            bossStunned = false;
        }

        medicHeal();
        heroesAttack();
        witcherRevive();
        printStatistics();
    }

    public static void chooseBossDefence() {
        int randomIndex = random.nextInt(heroesAttackType.length);
        bossDefence = heroesAttackType[randomIndex];
    }

    public static void heroesAttack() {
        for (int i = 0; i < heroesDamage.length; i++) {
            if (i == 3 || i == 6) continue; // Medic и Witcher не атакуют
            if (heroesHealth[i] > 0 && bossHealth > 0) {
                int damage = heroesDamage[i];
                if (bossDefence != null && bossDefence.equals(heroesAttackType[i])) {
                    int coef = random.nextInt(9) + 2; // 2..10
                    damage *= coef;
                    System.out.println(heroesAttackType[i] + " hero did CRITICAL damage: " + damage);
                }
                bossHealth -= damage;
                if (bossHealth < 0) bossHealth = 0;

                // Проверяем Thor
                if (i == 7 && random.nextBoolean() && bossHealth > 0) {
                    bossStunned = true;
                    System.out.println("Thor stunned the boss! Boss will skip the next round.");
                }
            }
        }
    }

    public static void bossAttack() {
        int golemIndex = 4;
        int absorbedPerHero = bossDamage / 5;
        int totalAbsorbed = 0;

        for (int i = 0; i < heroesHealth.length; i++) {
            if (heroesHealth[i] > 0 && i != golemIndex) {
                if (!luckyDodge(i)) {
                    int damageToHero = heroesHealth[golemIndex] > 0 ? bossDamage - absorbedPerHero : bossDamage;
                    heroesHealth[i] -= damageToHero;
                    if (heroesHealth[i] < 0) heroesHealth[i] = 0;

                    if (heroesHealth[golemIndex] > 0) totalAbsorbed += absorbedPerHero;
                }
            }
        }
        
        if (heroesHealth[golemIndex] > 0) {
            heroesHealth[golemIndex] -= totalAbsorbed;
            if (heroesHealth[golemIndex] < 0) heroesHealth[golemIndex] = 0;
            System.out.println("Golem absorbed a total of: " + totalAbsorbed);
        }
    }

    public static boolean luckyDodge(int heroIndex) {
        int luckyIndex = 5;
        if (heroIndex == luckyIndex) {
            if (random.nextInt(100) < 25) {
                System.out.println("Lucky avoided the attack!");
                return true;
            }
        }
        return false;
    }

    public static void printStatistics() {
        System.out.println("ROUND " + roundNumber + " -------------");
        System.out.println("Boss health: " + bossHealth + " damage: " + bossDamage
                + " defence: " + (bossDefence == null ? "No defence" : bossDefence));
        for (int i = 0; i < heroesAttackType.length; i++) {
            System.out.println(heroesAttackType[i]
                    + " health: " + heroesHealth[i]
                    + " damage: " + heroesDamage[i]);
        }
    }
}
