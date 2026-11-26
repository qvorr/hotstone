package hotstone.broker.server;

import hotstone.framework.Card;
import hotstone.framework.Hero;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NameSpace {
    private Map<String, Card> cards = new HashMap<>();
    private Map<String, Hero> heroes = new HashMap<>();

    public String addCard(Card card){
        String id = UUID.randomUUID().toString();
        cards.put(id, card);
        return id;
    }

    public String addHero(Hero hero){
        String id = UUID.randomUUID().toString();
        heroes.put(id, hero);
        return id;
    }

    public String getCardID(Card card){
        // return id if already made
        for (Map.Entry<String, Card> entry : cards.entrySet()) {
            if (entry.getValue() == card) {
                return entry.getKey();
            }
        }

        return addCard(card);
    }

    public String getHeroID(Hero hero){
        // return id if already made
        for (Map.Entry<String, Hero> entry : heroes.entrySet()) {
            if (entry.getValue() == hero) {
                return entry.getKey();
            }
        }
        return addHero(hero);
    }

    public Card lookupCard(String id){
        return cards.get(id);
    }

    public Hero lookupHero(String id){
        return heroes.get(id);
    }
}
