/*
 * Copyright (C) 2022 - 2026. Henrik Bærbak Christensen, Aarhus University.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 *
 * You may obtain a copy of the License at
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package hotstone.broker;

import frds.broker.ClientRequestHandler;
import frds.broker.Invoker;
import frds.broker.Requestor;
import frds.broker.marshall.json.StandardJSONRequestor;
import hotstone.broker.client.GameClientProxy;
import hotstone.broker.doubles.StubGameForBroker;
import hotstone.broker.doubles.LocalMethodClientRequestHandler;
import hotstone.broker.server.HotStoneGameInvoker;
import hotstone.broker.server.NameSpace;
import hotstone.framework.*;

import hotstone.standard.Factories.AlphaFactory;
import hotstone.standard.GameConstants;
import hotstone.standard.StandardHotStoneGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.*;


/** Skeleton test case for a 'depth-first' test-driven
 * development process to develop the Broker implementation
 * of client proxies and invokers, for all 'primitive' methods
 * in Game, that is, methods that do NOT take objects as
 * parameters, only primitive types and Strings.
 */
public class TestGameBroker {
  // The client side's game client proxy
  private Game gameClientProxy;

  @BeforeEach
  public void setup() {
    // === We start at the server side of the Broker pattern:
    // define the servant, next the invoker

    // Given a Servant game, here a test stub with canned output
    Game servant = new StandardHotStoneGame(new AlphaFactory());
    // Which is injected into the dedicated Invoker which you must
    // develop
    Invoker invoker = new HotStoneGameInvoker(servant, new NameSpace());

    // === Next define the client side of the pattern:
    // the client request handler, the requestor, and the client proxy

    // Instead of a network-based client- and server request handler
    // we make a fake object CRH that talks directly with the injected
    // invoker
    ClientRequestHandler crh =
            new LocalMethodClientRequestHandler(invoker);

    // Which is injected into the standard JSON requestor of the
    // FRDS.Broker library
    Requestor requestor = new StandardJSONRequestor(crh);

    // Which is finally injected into the GameClientProxy that
    // you must develop...
    gameClientProxy = new GameClientProxy(requestor);
  }

  // TODO: TDD the 'clientproxy' and 'invoker' implementation
  // to support remote method call of getTurnNumber()
  @Test
  public void shouldHaveTurnNumber312() {
    // Given a stub game which is hard coded to
    // return 312 as turn number

    // When I ask for that turn number on the client side
    int turnNumber = gameClientProxy.getTurnNumber();

    // Then the broker chain (clientProxy -> requestor ->
    // client request handler -> invoker -> servant) will
    // return the stub's 312 reply.
    assertThat(turnNumber, is(0));
  }

  @Test
  public void shouldReturnFindusInTurn(){
    Player playerinTurn = gameClientProxy.getPlayerInTurn();
    assertThat(playerinTurn, is(Player.FINDUS));
  }

  @Test
  public void shouldReturnNoWinner(){
    Player winner = gameClientProxy.getWinner();
    assertThat(winner, is(nullValue()));
  }

  @Test
  public void shouldGet1DeckSizeForFindusAnd2ForPeddersen(){
    int deckSize = gameClientProxy.getDeckSize(Player.FINDUS);
    assertThat(deckSize, is(4));
    deckSize = gameClientProxy.getDeckSize(Player.PEDDERSEN);
    assertThat(deckSize, is(4));
  }

  @Test
  public void shouldGet1HandSizeForFindusAnd2ForPeddersen(){
    int handSize = gameClientProxy.getHandSize(Player.FINDUS);
    assertThat(handSize, is(3));
    handSize = gameClientProxy.getHandSize(Player.PEDDERSEN);
    assertThat(handSize, is(3));
  }

  @Test
  public void shouldGetCardInHand(){
   Card card = gameClientProxy.getCardInHand(Player.FINDUS, 0);
    assertThat(card, is(notNullValue()));
    assertThat(card.getName(), is("Tres"));
    assertThat(card.getAttack(), is(3));
  }

    @Test
    public void getHand(){
        Iterable<? extends Card> hand = gameClientProxy.getHand(Player.FINDUS);

        int count = 0;
        Card firstCard = null;

        for (Card card : hand) {
            assertThat(card, is(notNullValue()));

            if (count == 0) {
                firstCard = card;
            }
            count++;
        }

        assertThat(count, is(gameClientProxy.getHandSize(Player.FINDUS)));

        assertThat(firstCard, is(notNullValue()));
        assertThat(firstCard.getName(), is("Tres"));
        assertThat(firstCard.getAttack(), is(3));
    }

    @Test
    public void shouldUseRemoteCardIdentityWhenLookingUpHandFigures(){
        Card cardFromHand = gameClientProxy.getHand(Player.FINDUS)
                .iterator().next();
        Map<Card, String> figuresByCard = new HashMap<>();
        figuresByCard.put(cardFromHand, "figure");

        Card cardFromIndex = gameClientProxy.getCardInHand(Player.FINDUS, 0);

        assertThat(figuresByCard.get(cardFromIndex), is("figure"));
    }

    @Test
    public void getField(){
      gameClientProxy.playCard(Player.FINDUS,
              gameClientProxy.getCardInHand(Player.FINDUS, 0), 0);
        Iterable<? extends Card> hand = gameClientProxy.getField(Player.FINDUS);

        int count = 0;
        Card firstCard = null;

        for (Card card : hand) {
            assertThat(card, is(notNullValue()));

            if (count == 0) {
                firstCard = card;
            }
            count++;
        }

        assertThat(count, is(gameClientProxy.getFieldSize(Player.FINDUS)));

        assertThat(firstCard, is(notNullValue()));
        assertThat(firstCard.getName(), is("Tres"));
        assertThat(firstCard.getAttack(), is(3));
    }

    @Test
    public void getFieldSize(){
      assertThat(gameClientProxy.getFieldSize(Player.FINDUS), is(0));
    }

    @Test
    public void getHandSize(){
        assertThat(gameClientProxy.getHandSize(Player.FINDUS), is(3));
    }

    @Test
    public void shouldEndTurn(){
      gameClientProxy.endTurn();
      assertThat(gameClientProxy.getTurnNumber(), is(1));
      assertThat(gameClientProxy.getPlayerInTurn(), is(Player.PEDDERSEN));
    }

    @Test
    public void shouldPlayCard(){
      Status status = gameClientProxy.playCard(Player.FINDUS,
              gameClientProxy.getCardInHand(Player.FINDUS, 0), 0);
      assertThat(gameClientProxy.getFieldSize(Player.FINDUS), is(1));
      assertThat(status, is(Status.OK));
    }

    @Test
    public void shouldAttackCard(){
        gameClientProxy.playCard(Player.FINDUS,
                gameClientProxy.getCardInHand(Player.FINDUS, 0), 0);
        gameClientProxy.endTurn();
        gameClientProxy.playCard(Player.PEDDERSEN,
                gameClientProxy.getCardInHand(Player.PEDDERSEN, 2), 0);
        gameClientProxy.endTurn();
        Status status = gameClientProxy.attackCard(Player.FINDUS,
                gameClientProxy.getCardInField(Player.FINDUS, 0),
                gameClientProxy.getCardInField(Player.PEDDERSEN, 0));
        assertThat(status, is(Status.OK));
    }

    @Test
    public void shouldAttackHero(){
        gameClientProxy.playCard(Player.FINDUS,
                gameClientProxy.getCardInHand(Player.FINDUS, 0), 0);
        gameClientProxy.endTurn();
        gameClientProxy.endTurn();
        Status status = gameClientProxy.attackHero(Player.FINDUS,
                gameClientProxy.getCardInField(Player.FINDUS, 0));
        assertThat(status, is(Status.OK));
    }

    @Test
    public void shouldUsePower(){
      Status status = gameClientProxy.usePower(Player.FINDUS);
      assertThat(status, is(Status.OK));
    }







}
