import java.util.Random;
import java.util.Scanner;
import java.util.List;

class Game {
    private final Scanner sc = new Scanner(System.in);
    private final Random rand = new Random();

    private Player player;
    private boolean running = true;

    void start() {
        printTitle();
        createPlayer();
        println("\n모험을 시작합니다! 무엇을 할까요?\n");
        loop();
        println("\n게임을 종료합니다. 플레이해주셔서 감사합니다!");
    }

    private void loop() {
        while (running) {
            showMainMenu();
            int sel = inputInt("선택 ▶ ", 1, 6);
            switch (sel) {
                case 1 -> explore();
                case 2 -> rest();
                case 3 -> shop();
                case 4 -> showStatus();
                case 5 -> inventory();
                case 6 -> running = false;
            }
        }
    }

    private void printTitle() {
        println("==============================");
        println("      텍스트 기반 RPG v1.0     ");
        println("==============================");
    }

    private void createPlayer() {
        print("플레이어 이름을 입력하세요: ");
        String name;
        while (true) {
            name = sc.nextLine().trim();
            if (!name.isEmpty()) break;
            print("이름은 비워둘 수 없습니다. 다시 입력: ");
        }
        println("직업을 선택하세요: 1) 전사  2) 도적  3) 마법사");
        int jobSel = inputInt("선택 ▶ ", 1, 3);

        Job job = switch (jobSel) {
            case 1 -> Job.WARRIOR;
            case 2 -> Job.ROGUE;
            default -> Job.MAGE;
        };

        this.player = new Player(name, job);
        println("\n" + player.getIntro());
    }

    private void showMainMenu() {
        println("\n==== 메인 메뉴 ====");
        println("1) 탐험하기  2) 휴식  3) 상점  4) 상태  5) 인벤토리  6) 종료");
    }

    private void explore() {
        println("\n[탐험을 시작합니다...]");
        int roll = rand.nextInt(100);
        if (roll < 65) {
            // 전투
            battle(newEnemy());
        } else if (roll < 80) {
            // 이벤트: 상자
            int gold = 10 + rand.nextInt(21);
            println("낡은 상자를 발견! " + gold + "골드를 얻었습니다.");
            player.gold += gold;
        } else if (roll < 92) {
            // 이벤트: 함정
            int dmg = Math.max(1, player.level + rand.nextInt(4));
            println("발 밑이 푹 꺼졌습니다! 함정에 걸려 " + dmg + " 피해.");
            player.takeDamage(dmg);
            checkPlayerAlive();
        } else {
            // 이벤트: 친절한 여행자
            println("길 잃은 여행자를 도와주었습니다. 보답으로 물약 1개를 받았습니다.");
            player.addItem(new Item("치유 물약", ItemType.POTION, 1));
        }
    }

    private void rest() {
        println("\n[안전한 곳에서 휴식을 취합니다...]");
        int heal = Math.max(1, (int) (player.maxHp * 0.35));
        player.hp = Math.min(player.maxHp, player.hp + heal);
        println("체력이 " + heal + "만큼 회복되어 (" + player.hp + "/" + player.maxHp + ") 이 되었습니다.");
    }

    private void shop() {
        println("\n[상점]");
        List<ShopEntry> goods = List.of(
                new ShopEntry(new Item("치유 물약", ItemType.POTION, 1), 15),
                new ShopEntry(new Item("강화 물약", ItemType.BUFF_ATK, 1), 25),
                new ShopEntry(new Item("가죽 갑옷", ItemType.ARMOR, 0, 1, 2), 45),
                new ShopEntry(new Item("청동 검", ItemType.WEAPON, 0, 3, 0), 55)
        );

        boolean inShop = true;
        while (inShop) {
            println("\n소지금: " + player.gold + "골드");
            for (int i = 0; i < goods.size(); i++) {
                ShopEntry e = goods.get(i);
                println((i + 1) + ") " + e.item.describe() + " - " + e.price + "G");
            }
            println((goods.size() + 1) + ") 돌아가기");

            int sel = inputInt("구매 ▶ ", 1, goods.size() + 1);
            if (sel == goods.size() + 1) {
                inShop = false;
                continue;
            }
            ShopEntry pick = goods.get(sel - 1);
            if (player.gold < pick.price) {
                println("골드가 부족합니다.");
                continue;
            }
            player.gold -= pick.price;
            if (pick.item.type == ItemType.WEAPON || pick.item.type == ItemType.ARMOR) {
                player.equip(pick.item);
                println("구매한 장비를 착용했습니다: " + pick.item.name + ". 현재 공격력:" + player.getAttack() + ", 방어력:" + player.getDefense());
            } else {
                player.addItem(pick.item.copy());
                println("아이템을 구매했습니다: " + pick.item.name);
            }
        }
    }

    private void showStatus() {
        println("\n==== 상태 ====");
        println(String.valueOf(player));
        if (!player.inventory.isEmpty()) {
            println("보유 아이템:");
            for (int i = 0; i < player.inventory.size(); i++) {
                println("  - " + (i + 1) + ") " + player.inventory.get(i).describe());
            }
        } else {
            println("보유 아이템이 없습니다.");
        }
    }

    private void inventory() {
        if (player.inventory.isEmpty()) {
            println("인벤토리가 비어 있습니다.");
            return;
        }
        println("\n[인벤토리]");
        for (int i = 0; i < player.inventory.size(); i++) {
            println((i + 1) + ") " + player.inventory.get(i).describe());
        }
        println((player.inventory.size() + 1) + ") 돌아가기");
        int sel = inputInt("사용/관리 ▶ ", 1, player.inventory.size() + 1);
        if (sel == player.inventory.size() + 1) return;
        Item it = player.inventory.get(sel - 1);

        if (it.type == ItemType.POTION || it.type == ItemType.BUFF_ATK) {
            useItem(it);
        } else if (it.type == ItemType.WEAPON || it.type == ItemType.ARMOR) {
            player.equip(it);
            println("장비를 착용했습니다: " + it.name);
        }

        if (it.count <= 0 && it.isConsumable()) {
            player.inventory.remove(it);
        }
    }

    private void useItem(Item it) {
        switch (it.type) {
            case POTION -> {
                int heal = 15 + rand.nextInt(11);
                player.hp = Math.min(player.maxHp, player.hp + heal);
                it.count--;
                println("물약을 사용했습니다. 체력 +" + heal + " → (" + player.hp + "/" + player.maxHp + ")");
            }
            case BUFF_ATK -> {
                player.tempAtkBuff += 2;
                it.count--;
                println("공격력이 일시적으로 +2 증가합니다. (이번 전투 동안 유지)");
            }
            default -> println("사용할 수 없는 아이템입니다.");
        }
    }

    private Enemy newEnemy() {
        int tier = Math.max(1, player.level + rand.nextInt(2));
        EnemyTemplate t = EnemyTemplate.random(tier, rand);
        return new Enemy(t.name, t.hp, t.atk, t.def, t.exp, t.gold);
    }

    private void battle(Enemy enemy) {
        println("\n[전투 발생!] : " + enemy.name + " 이(가) 나타났다!");
        player.resetTempBuffs();
        boolean inBattle = true;
        while (inBattle) {
            println("\n==== 전투 ====");
            println("적: " + enemy);
            println("나:  HP " + player.hp + "/" + player.maxHp + "  ATK " + player.getAttack() + "  DEF " + player.getDefense());
            println("1) 공격  2) 방어  3) 아이템  4) 도망");
            int sel = inputInt("선택 ▶ ", 1, 4);

            switch (sel) {
                case 1 -> {
                    int dmg = Math.max(1, player.getAttack() - enemy.def + rand.nextInt(3));
                    enemy.hp -= dmg;
                    println("당신의 공격! " + dmg + " 피해를 입혔습니다.");
                }
                case 2 -> {
                    player.isGuarding = true;
                    println("방어 자세를 취했습니다. (다음 적 공격 피해 절반)");
                }
                case 3 -> {
                    if (player.inventory.isEmpty()) {
                        println("사용 가능한 아이템이 없습니다.");
                    } else {
                        inventory();
                    }
                }
                case 4 -> {
                    if (rand.nextInt(100) < 45) {
                        println("성공적으로 도망쳤습니다!");
                        return;
                    } else {
                        println("도망에 실패했습니다!");
                    }
                }
            }

            if (enemy.hp <= 0) {
                println("\n승리! " + enemy.name + " 을(를) 처치했습니다.");
                int g = enemy.gold;
                int e = enemy.exp;
                println("보상: 골드 " + g + ", 경험치 " + e);
                player.gold += g;
                player.gainExp(e);
                inBattle = false;
                continue;
            }

            // 적의 차례
            int edmg = Math.max(1, enemy.atk - player.getDefense() + rand.nextInt(3));
            if (player.isGuarding) {
                edmg = (int) Math.ceil(edmg / 2.0);
                player.isGuarding = false;
            }
            player.takeDamage(edmg);
            println(enemy.name + " 의 공격! " + edmg + " 피해를 받았습니다.");
            if (!checkPlayerAlive()) return;
        }
    }

    private boolean checkPlayerAlive() {
        if (player.hp <= 0) {
            println("\n당신은 쓰러졌습니다... (레벨 " + player.level + ")");
            running = false;
            return false;
        }
        return true;
    }

    private int inputInt(String prompt, int min, int max) {
        while (true) {
            print(prompt);
            String s = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) throw new NumberFormatException();
                return v;
            } catch (NumberFormatException e) {
                println("잘못된 입력입니다. " + min + "~" + max + " 사이의 숫자를 입력하세요.");
            }
        }
    }

    private void print(String s) { System.out.print(s); }
    private void println(String s) { System.out.println(s); }
}
