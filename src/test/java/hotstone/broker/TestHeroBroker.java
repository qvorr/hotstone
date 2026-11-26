package hotstone.broker;

import frds.broker.ClientRequestHandler;
import frds.broker.Invoker;
import frds.broker.marshall.json.StandardJSONRequestor;
import hotstone.broker.client.GameClientProxy;
import hotstone.broker.client.HeroClientProxy;
import hotstone.broker.doubles.LocalMethodClientRequestHandler;
import hotstone.broker.doubles.StubGameForBroker;
import hotstone.broker.server.HotStoneGameInvoker;
import hotstone.broker.server.NameSpace;
import hotstone.framework.Game;
import hotstone.framework.Hero;
import hotstone.framework.Player;
import hotstone.standard.Factories.AlphaFactory;
import hotstone.standard.StandardHotStoneGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.*;

public class TestHeroBroker {
    private Hero hero;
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
        hero = game.getHero(Player.FINDUS);
    }

    @Test
    public void getHeroMana(){
        int mana = hero.getMana();
        assertThat(mana, is(3));
    }

    @Test
    public void getHeroHealth(){
        int health = hero.getHealth();
        assertThat(health, is(21));
    }

    @Test
    public void canHeroUsePower(){
        boolean can = hero.canUsePower();
        assertThat(can, is(true));
    }

    @Test
    public void getHeroOwner(){
        Player owner = hero.getOwner();
        assertThat(owner, is(Player.FINDUS));
    }

}
