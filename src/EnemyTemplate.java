import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class EnemyTemplate {
    final String name; final int hp; final int atk; final int def; final int exp; final int gold;
    EnemyTemplate(String name, int hp, int atk, int def, int exp, int gold) {
        this.name = name; this.hp = hp; this.atk = atk; this.def = def; this.exp = exp; this.gold = gold;
    }
    static EnemyTemplate random(int tier, Random rand) {
        List<EnemyTemplate> pool = new ArrayList<>();
        if (tier <= 1) {
            pool = List.of(
                    new EnemyTemplate("슬라임", 18, 5, 1, 6, 10),
                    new EnemyTemplate("들쥐", 16, 4, 1, 5, 9)
            );
        } else if (tier == 2) {
            pool = List.of(
                    new EnemyTemplate("고블린", 24, 6, 2, 8, 14),
                    new EnemyTemplate("늑대", 22, 7, 1, 9, 15)
            );
        } else {
            pool = List.of(
                    new EnemyTemplate("오우거", 32, 8, 2, 12, 20),
                    new EnemyTemplate("암살자", 26, 10, 1, 13, 22)
            );
        }
        return pool.get(rand.nextInt(pool.size()));
    }
}