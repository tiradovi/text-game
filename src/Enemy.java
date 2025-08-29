
class Enemy {
    final String name;
    int hp;
    final int atk;
    final int def;
    final int exp;
    final int gold;

    Enemy(String name, int hp, int atk, int def, int exp, int gold) {
        this.name = name; this.hp = hp; this.atk = atk; this.def = def; this.exp = exp; this.gold = gold;
    }

    @Override
    public String toString() {
        return name + "  HP " + hp + "  ATK " + atk + "  DEF " + def;
    }
}
