package hotstone.broker;

import frds.broker.ClientRequestHandler;
import frds.broker.Invoker;
import frds.broker.marshall.json.StandardJSONRequestor;
import hotstone.broker.client.CardClientProxy;
import hotstone.broker.client.GameClientProxy;
import hotstone.broker.doubles.LocalMethodClientRequestHandler;
import hotstone.broker.doubles.StubGameForBroker;
import hotstone.broker.server.HotStoneGameInvoker;
import hotstone.broker.server.NameSpace;
import hotstone.framework.Card;
import hotstone.framework.Game;
import hotstone.framework.Player;
import hotstone.standard.Factories.AlphaFactory;
import hotstone.standard.StandardHotStoneGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.*;

public class TestCardBroker {
    private Card card;
    private GameClientProxy game;
    private StandardJSONRequestor requestor;

    @BeforeEach
    public void setup(){
        Game servant = new StandardHotStoneGame(new AlphaFactory());
        Invoker invoker = new HotStoneGameInvoker(servant, new NameSpace());
        ClientRequestHandler crh =
                new LocalMethodClientRequestHandler(invoker);
        requestor = new StandardJSONRequestor(crh);
        game = new GameClientProxy(requestor);
        card = game.getCardInHand(Player.FINDUS, 0);
//        card = new CardClientProxy(requestor);
    }

    @Test
    public void getCardName(){
        String name = card.getName();
        assertThat(name, is("Tres"));
    }

    @Test
    public void getCardManaCost(){
        int mana = card.getManaCost();
        assertThat(mana, is(3));
    }

    @Test
    public void getCardAttack(){
        int atk = card.getAttack();
        assertThat(atk, is(3));
    }

    @Test
    public void getCardHealth(){
        int health = card.getHealth();
        assertThat(health, is(3));
    }

    @Test
    public void isCardActive(){
        boolean isActive = card.isActive();
        assertThat(isActive, is(false));
    }

    @Test
    public void getCardOwner(){
        Player owner = card.getOwner();
        assertThat(owner, is(Player.FINDUS));
    }

}
