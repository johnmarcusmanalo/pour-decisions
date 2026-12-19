import java.io.*;
import java.util.*;

/** Everything that changes during a run, plus saving and loading. */
public class GameState {
    public static final int HOME = 12;                       // last walk
    public static final int DROWSY_PER_WALK = 10;
    private static final int[] MEET_AT = {1, 2, 4, 6, 7, 9, 11};
    public static final String[] ITEMS = {"Tubig", "Kape", "Lambanog", "Sardinas"};

    int karma, coins = 20, drowsy, walk = 1, goodAdvice;
    boolean catFriend, homeRewarded;
    int answered = -1;                                       // chosen advice on this step
    String mood = "Neutral";
    final Map<String, Integer> items = new HashMap<>();
    final List<Integer> order = new ArrayList<>();           // who you meet, in order

    public GameState() {
        for (int i = 0; i < Encounter.ALL.length; i++) order.add(i);
        Collections.shuffle(order);
        items.put("Tubig", 1);
    }

    /** The person on this step, or null if the road is empty. */
    Encounter current() {
        for (int i = 0; i < MEET_AT.length; i++) {
            if (MEET_AT[i] == walk) return Encounter.ALL[order.get(i)];
        }
        return null;
    }

    int count(String item) { return items.getOrDefault(item, 0); }

    void addItem(String item, int n) { items.put(item, Math.max(0, count(item) + n)); }

    void changeDrowsy(int n) { drowsy = Math.max(0, Math.min(100, drowsy + n)); }

    boolean isAsleep() { return drowsy >= 100; }
    boolean isHome()   { return walk >= HOME; }

    boolean mustAnswer() { return current() != null && answered < 0; }

    /** Picks which player_*.jpeg to show. */
    String moodNow() {
        if (drowsy >= 70) return "Tipsy";
        if (mustAnswer()) return "Deep Thinking";
        return mood;
    }

    /** Applies an advice and returns a short summary of what changed. */
    String choose(int index) {
        Encounter who = current();
        if (who == null || answered >= 0) return "";
        Encounter.Advice a = who.choices[index];
        if (a.needsItem != null && count(a.needsItem) == 0) return "";
        if (a.needsItem != null) addItem(a.needsItem, -1);
        answered = index;

        int oldCoins = coins;
        karma += a.karma;
        coins += a.coins;
        changeDrowsy(a.drowsy);
        mood = a.karma > 0 ? "Cheerful" : a.karma < 0 ? "Fierce" : "Neutral";

        String quest = "";
        if (a.karma >= 3 && ++goodAdvice == 3) {
            coins += 15;
            quest = "   Quest done: Good Neighbor (+15 coins)";
        }
        if (who == Encounter.ALL[Encounter.CAT] && a.karma > 0 && !catFriend) {
            catFriend = true;
            coins += 10;
            quest += "   Quest done: Cat Friend (+10 coins)";
        }
        Helper.log("ADVICE", who.name + " choice=" + index + " karma=" + karma + " coins=" + coins);
        return String.format("karma %+d   coins %+d   drowsiness %+d%%%s",
                a.karma, coins - oldCoins, a.drowsy, quest);
    }

    void walkForward() {
        if (mustAnswer() || isHome() || isAsleep()) return;
        walk++;
        answered = -1;
        changeDrowsy(DROWSY_PER_WALK);
        if (isHome() && !isAsleep() && drowsy < 70 && !homeRewarded) {
            homeRewarded = true;
            coins += 20;
        }
        Helper.log("WALK", "step=" + walk + " drowsy=" + drowsy);
    }

    // ---------- Save / Load ----------
    static File saveFile() { return Helper.file("save.properties"); }

    boolean save() {
        Properties p = new Properties();
        p.setProperty("karma", "" + karma);
        p.setProperty("coins", "" + coins);
        p.setProperty("drowsy", "" + drowsy);
        p.setProperty("walk", "" + walk);
        p.setProperty("goodAdvice", "" + goodAdvice);
        p.setProperty("catFriend", "" + catFriend);
        p.setProperty("homeRewarded", "" + homeRewarded);
        p.setProperty("answered", "" + answered);
        p.setProperty("mood", mood);
        for (String item : ITEMS) p.setProperty("item." + item, "" + count(item));
        StringBuilder sb = new StringBuilder();
        for (int i : order) sb.append(i).append(',');
        p.setProperty("order", sb.toString());
        try (OutputStream out = new FileOutputStream(saveFile())) {
            p.store(out, "Pour Decisions save");
            return true;
        } catch (IOException e) {
            Helper.error("SAVE", "Could not save", e);
            return false;
        }
    }

    static GameState load() {
        try (InputStream in = new FileInputStream(saveFile())) {
            Properties p = new Properties();
            p.load(in);
            GameState s = new GameState();
            s.karma = Integer.parseInt(p.getProperty("karma"));
            s.coins = Integer.parseInt(p.getProperty("coins"));
            s.drowsy = Integer.parseInt(p.getProperty("drowsy"));
            s.walk = Integer.parseInt(p.getProperty("walk"));
            s.goodAdvice = Integer.parseInt(p.getProperty("goodAdvice"));
            s.catFriend = Boolean.parseBoolean(p.getProperty("catFriend"));
            s.homeRewarded = Boolean.parseBoolean(p.getProperty("homeRewarded"));
            s.answered = Integer.parseInt(p.getProperty("answered"));
            s.mood = p.getProperty("mood", "Neutral")
                    .replace("Happy", "Cheerful").replace("Sad", "Fierce");
            for (String item : ITEMS) s.items.put(item, Integer.parseInt(p.getProperty("item." + item, "0")));
            s.order.clear();
            for (String n : p.getProperty("order").split(",")) s.order.add(Integer.parseInt(n));
            return s;
        } catch (Exception e) {
            Helper.error("LOAD", "Save file is unreadable, starting a new game", e);
            return new GameState();
        }
    }
}
