import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class Player {
    final String name;
    final Job job;

    int level = 1;
    int exp = 0;

    int maxHp;
    int hp;
    int baseAtk;
    int baseDef;

    int gold = 30;

    // 장비
    Item weapon = null;
    Item armor = null;

    // 일시 버프 (전투 한정)
    int tempAtkBuff = 0;

    boolean isGuarding = false;

    final List<Item> inventory = new ArrayList<>();

    Player(String name, Job job) {
        this.name = name;
        this.job = job;
        switch (job) {
            case WARRIOR -> {
                maxHp = 40; hp = maxHp; baseAtk = 6; baseDef = 3;
            }
            case ROGUE -> {
                maxHp = 34; hp = maxHp; baseAtk = 7; baseDef = 2;
            }
            case MAGE -> {
                maxHp = 28; hp = maxHp; baseAtk = 8; baseDef = 1;
            }
        }
        // 시작 아이템
        addItem(new Item("치유 물약", ItemType.POTION, 2));
    }

    String getIntro() {
        return "환영합니다, " + name + "(" + jobKo(job) + ") 님! 초기 능력치 - HP:" + maxHp + ", ATK:" + baseAtk + ", DEF:" + baseDef + ".";
    }

    private String jobKo(Job j) {
        return switch (j) {
            case WARRIOR -> "전사";
            case ROGUE -> "도적";
            case MAGE -> "마법사";
        };
    }

    int getAttack() {
        int w = (weapon != null ? weapon.atk : 0);
        return baseAtk + w + tempAtkBuff;
    }

    int getDefense() {
        int a = (armor != null ? armor.def : 0);
        return baseDef + a;
    }

    void addItem(Item item) {
        // 같은 이름의 소모품은 스택
        if (item.isConsumable()) {
            for (Item it : inventory) {
                if (it.name.equals(item.name) && it.type == item.type) {
                    it.count += item.count;
                    return;
                }
            }
        }
        inventory.add(item);
    }

    void equip(Item item) {
        if (item.type == ItemType.WEAPON) {
            weapon = item.copyNoCount();
        } else if (item.type == ItemType.ARMOR) {
            armor = item.copyNoCount();
        }
    }

    void takeDamage(int dmg) {
        hp = Math.max(0, hp - dmg);
    }

    void gainExp(int amount) {
        exp += amount;
        while (exp >= needExpForNext()) {
            exp -= needExpForNext();
            levelUp();
        }
    }

    private int needExpForNext() {
        return 10 + (level - 1) * 5; // 선형 성장
    }

    private void levelUp() {
        level++;
        int hpGain = 5 + new Random().nextInt(4);
        int atkGain = 1 + new Random().nextInt(2);
        int defGain = (new Random().nextInt(2));
        maxHp += hpGain;
        hp = maxHp;
        baseAtk += atkGain;
        baseDef += defGain;
        System.out.println("레벨 업! Lv." + level + " (HP+" + hpGain + ", ATK+" + atkGain + ", DEF+" + defGain + ")");
    }

    void resetTempBuffs() {
        tempAtkBuff = 0;
        isGuarding = false;
    }

    @Override
    public String toString() {
        String w = (weapon == null ? "없음" : weapon.name + "+ATK" + weapon.atk);
        String a = (armor == null ? "없음" : armor.name + "+DEF" + armor.def);
        return String.format("이름:%s  직업:%s  Lv.%d  HP:%d/%d  ATK:%d  DEF:%d  골드:%d  EXP:%d/%d\n무기:%s  방어구:%s",
                name, job, level, hp, maxHp, getAttack(), getDefense(), gold, exp, needExpForNext(), w, a);
    }
}