package fr.cordonnier.tcg.net;

import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.modelsBis.state.*;
import java.util.*;
import java.util.stream.Collectors;

/** Traduction entre Command et lignes texte. Les verbes d'origine sont conservés. */
public final class Protocol {
    private Protocol() {}

    public static String encode(Command c) {
        return switch (c) {
            case Ready r -> "over";
            case ChooseCharacter ch -> "switch." + ch.newCharacter().name();
            case UseSkill s -> "skill." + s.skillId();
            case UseCard u -> "card." + u.card().id + "." + u.target();
            case TrashCard t -> "trash." + t.card().id;
            case EndRound e -> "endRound." + (e.leftover().isEmpty() ? "-"
                    : e.leftover().stream().map(Enum::name).collect(Collectors.joining(":")));
        };
    }

    /** {@code seat} est le siège de l'expéditeur. Renvoie null si la ligne est inconnue. */
    public static Command decode(String line, int seat) {
        String[] p = line.split("\\.");
        try {
            return switch (p[0]) {
                case "over" -> new Ready(seat);
                case "switch" -> new ChooseCharacter(seat, CharacterList.valueOf(p[1]));
                case "skill" -> new UseSkill(seat, p[1]);
                case "card" -> new UseCard(seat, CardInfo.byId(Integer.parseInt(p[1])), Integer.parseInt(p[2]));
                case "trash" -> new TrashCard(seat, CardInfo.byId(Integer.parseInt(p[1])));
                case "endRound" -> new EndRound(seat, p[1].equals("-") ? List.of()
                        : Arrays.stream(p[1].split(":")).map(Element::valueOf).toList());
                default -> null;
            };
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            return null;
        }
    }
}
