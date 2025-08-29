import java.util.*;

public class TextRPG {
    public static void main(String[] args) {
        Game game = new Game();
        game.start();
    }
}


enum Job { WARRIOR, ROGUE, MAGE }

enum ItemType { POTION, BUFF_ATK, WEAPON, ARMOR }




