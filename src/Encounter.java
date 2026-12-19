/** The 7 characters and their lines. Edit this file to change the story. */
public class Encounter {

    /** One advice button: what you say, what they answer, and the effects. */
    public static class Advice {
        final String text, reply;
        final int karma, coins, drowsy;
        final String needsItem;   // null if no item is needed

        Advice(String text, String reply, int karma, int coins, int drowsy, String needsItem) {
            this.text = text;
            this.reply = reply;
            this.karma = karma;
            this.coins = coins;
            this.drowsy = drowsy;
            this.needsItem = needsItem;
        }
    }

    final String id, name, line;
    final Advice[] choices;

    Encounter(String id, String name, String line, Advice... choices) {
        this.id = id;
        this.name = name;
        this.line = line;
        this.choices = choices;
    }

    private static Advice a(String text, String reply, int karma, int coins, int drowsy) {
        return new Advice(text, reply, karma, coins, drowsy, null);
    }

    public static final int CAT = 6;   // index of Muning in ALL

    public static final Encounter[] ALL = {
        new Encounter("aling_nena", "Aling Nena",
            "Gusto ko na isara ang tindahan ko, pero paano na ako?",
            a("Isara mo na agad. Matulog ka na lang.",
              "Ha?! Ganun-ganon na lang? Lalo tuloy akong nalungkot.", -2, 0, 5),
            a("Subukan niyo po munang baguhin ang paninda o oras niyo.",
              "Oo nga 'no? Magluluto ako ng lugaw sa gabi. Salamat, anak! Heto, pambaon mo.", 3, 10, 0),
            a("Kayo po ang bahala.",
              "Hay... sige, pag-iisipan ko na lang.", 0, 0, 0)),
        new Encounter("mang_tomas", "Mang Tomas",
            "Sira na naman ang tricycle ko. Uutang ba ako sa 5-6 pampagawa?",
            a("Magtanong muna po kayo sa kooperatiba ng mga driver.",
              "May pautang nga pala kami roon, mababa ang interes! Salamat, boss.", 3, 10, 0),
            a("Umutang na kayo, bahala na si Batman.",
              "Si Batman ba ang magbabayad? Naku...", -2, 0, 0),
            a("Itulak niyo na lang po habambuhay.",
              "Aba, ikaw ang magtulak! Pinagod mo pa ako.", -1, 0, 10)),
        new Encounter("jessa", "Jessa",
            "May exam ako bukas pero wala pa akong naaral. Magpupuyat ba ako?",
            a("Mag-kopyahan na lang kayo ng katabi mo.",
              "Ayoko nga! Baka ma-zero pa ako.", -3, 0, 0),
            a("Mag-puyat ka hanggang umaga, kaya 'yan.",
              "Sige... pero baka makatulog ako sa mismong exam.", -1, 0, 5),
            a("Aralin ang pinaka-importante, tapos matulog ka.",
              "Tama! Summary muna, tapos tulog. Salamat, ang linaw mo kahit lasing!", 3, 8, -5)),
        new Encounter("kuya_ben", "Kuya Ben",
            "Tatlong taon kami, tapos 'seen' na lang ako. I-chat ko ba ulit?",
            a("Magpahinga ka muna at kausapin ang mga kaibigan mo.",
              "Kailangan ko nga siguro 'yon. Salamat, tol. Heto, pang-kape mo.", 3, 10, 0),
            a("I-chat mo ng isandaang beses!",
              "Naka-block na ako sa ika-pito... Salamat ha.", -2, 0, 0),
            a("Iinom na lang natin 'yan!",
              "Game! Tagay!... Uy, bakit parang umiikot ang poste?", -1, 0, 18)),
        new Encounter("lola_caring", "Lola Caring",
            "Hinihintay ko ang apo ko, hindi pa umuuwi. Ano kaya ang gagawin ko?",
            a("Matulog na lang po kayo, uuwi rin 'yon.",
              "Paano ako makakatulog, iho?", -1, 0, 0),
            a("Tawagan po natin. Sasamahan ko muna kayo.",
              "Sumagot na, pauwi na raw! Napakabait mo. Eto, may suman ako para sa 'yo.", 3, 8, -10),
            a("Baka po naligaw na nang tuluyan.",
              "Susmaryosep! Huwag ka namang ganyan!", -3, 0, 0)),
        new Encounter("tanod_rudy", "Tanod Rudy",
            "Ang ingay ng videoke ni Kap, pero siya ang boss ko. Sasawayin ko ba?",
            a("Hayaan niyo na, sumabay na lang kayo sa kanta.",
              "My Way pa naman ang kanta niya. Delikado 'yan.", -1, 0, 5),
            a("Hugutin niyo na lang po ang saksakan.",
              "Gusto mo ba akong mawalan ng trabaho?", -2, 0, 0),
            a("Kausapin niyo po nang magalang at banggitin ang oras.",
              "Sige, patas ang patakaran para sa lahat. Salamat sa lakas ng loob!", 3, 10, 0)),
        new Encounter("muning", "Muning (pusa)",
            "Meow... meow. (Nakatitig siya sa 'yo, mukhang gutom.)",
            a("\"Muning, magtrabaho ka rin minsan.\"",
              "Hsss! (Kinalmot ang tsinelas mo.)", -1, 0, 0),
            a("\"Pasensya na, wala akong dala.\" (haplos)",
              "Prrr... (Kumiskis sa binti mo. Gumaan ang loob mo.)", 1, 0, -3),
            new Advice("Bigyan ng sardinas (kailangan: Sardinas)",
              "MEOW! Prrrrr! (May iniwan siyang barya sa paanan mo.)", 4, 15, -10, "Sardinas"))
    };
}
