
class Item {
    final String name;
    final ItemType type;

    // 소모품: count 사용
    int count = 1;

    // 장비: atk/def 사용 (count는 의미 없음)
    final int atk;
    final int def;

    Item(String name, ItemType type, int count) {
        this(name, type, count, 0, 0);
    }

    Item(String name, ItemType type, int count, int atk, int def) {
        this.name = name; this.type = type; this.count = count; this.atk = atk; this.def = def;
    }

    boolean isConsumable() { return type == ItemType.POTION || type == ItemType.BUFF_ATK; }

    Item copy() { return new Item(name, type, count, atk, def); }
    Item copyNoCount() { return new Item(name, type, 0, atk, def); }

    String describe() {
        return switch (type) {
            case POTION -> name + " x" + count + " (체력 회복)";
            case BUFF_ATK -> name + " x" + count + " (전투 중 공격력 +2)";
            case WEAPON -> name + " (ATK+" + atk + ")";
            case ARMOR -> name + " (DEF+" + def + ")";
        };
    }
}