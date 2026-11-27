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

package hotstone.broker.client;

import com.google.gson.reflect.TypeToken;
import frds.broker.ClientProxy;
import frds.broker.Requestor;
import hotstone.framework.*;
import hotstone.observer.GameObserver;
import hotstone.broker.common.OperationNames;

import java.lang.reflect.Type;
import java.util.List;

/** TODO: Template/starter code for your ClientProxy of Game.
 */
public class GameClientProxy implements Game, ClientProxy {
  private final Requestor requestor;
  private String singletonid = "one-game";


  public GameClientProxy(Requestor requestor) {
    this.requestor = requestor;
  }

  @Override
  public Player getPlayerInTurn() {
    return requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_GET_PLAYER_IN_TURN, Player.class);
  }

  @Override
  public Hero getHero(Player who) {
    String id = requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_GET_HERO, String.class, who);
    return new HeroClientProxy(requestor, id);
  }

  @Override
  public Player getWinner() {
    return requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_GET_WINNER, Player.class);
  }

  @Override
  public int getTurnNumber() {
    return requestor.sendRequestAndAwaitReply(singletonid,
            OperationNames.GAME_GET_TURN_NUMBER, Integer.class);
  }

  @Override
  public int getDeckSize(Player who) {
    return requestor.sendRequestAndAwaitReply(singletonid,
            OperationNames.GAME_GET_DECK_SIZE, Integer.class, who);
  }

  @Override
  public Card getCardInHand(Player who, int indexInHand) {
    String id =  requestor.sendRequestAndAwaitReply(singletonid,
            OperationNames.GAME_GET_CARD_IN_HAND, String.class, who, indexInHand);
    return new CardClientProxy(id, requestor);
  }

  @Override
  public Iterable<? extends Card> getHand(Player who) {
    Type listOfString = new TypeToken<List<String>>() {}.getType();

    List<String> ids = requestor.sendRequestAndAwaitReply(
            singletonid,
            OperationNames.GAME_GET_HAND,
            listOfString,
            who
    );

    return ids.stream()
            .map(id -> new CardClientProxy(id, requestor))
            .toList();
  }

  @Override
  public int getHandSize(Player who) {
    return requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_GET_HAND_SIZE, Integer.class, who);
  }

  @Override
  public Card getCardInField(Player who, int indexInField) {
    String id =  requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_GET_CARD_IN_FIELD, String.class, who, indexInField);
    return new CardClientProxy(id, requestor);
  }

  @Override
  public Iterable<? extends Card> getField(Player who) {
    Type listOfString = new TypeToken<List<String>>() {}.getType();

    List<String> ids = requestor.sendRequestAndAwaitReply(
            singletonid,
            OperationNames.GAME_GET_FIELD,
            listOfString,
            who
    );

    return ids.stream()
            .map(id -> new CardClientProxy(id, requestor))
            .toList();
  }

  @Override
  public int getFieldSize(Player who) {
    return requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_GET_FIELD_SIZE, Integer.class, who);
  }

  @Override
  public void endTurn() {
    requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_END_OF_TURN, null);
  }

  @Override
  public Status playCard(Player who, Card card, int atIndex) {
    return requestor.sendRequestAndAwaitReply(singletonid,
            OperationNames.GAME_PLAY_CARD, Status.class, who,
            ((CardClientProxy) card).getId(), atIndex);
  }

  @Override
  public Status attackCard(Player playerAttacking, Card attackingCard, Card defendingCard) {
    String attackerId = ((CardClientProxy) attackingCard).getId();
    String defenderId = ((CardClientProxy) defendingCard).getId();
    return requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_ATTACK_CARD, Status.class, playerAttacking, attackerId, defenderId);
  }

  @Override
  public Status attackHero(Player playerAttacking, Card attackingCard) {
    String attackerId = ((CardClientProxy) attackingCard).getId();
    return requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_ATTACK_HERO, Status.class, playerAttacking, attackerId);
  }

  @Override
  public Status usePower(Player who) {
    return requestor.sendRequestAndAwaitReply(singletonid, OperationNames.GAME_USE_POWER, Status.class, who);
  }

  @Override
  public void addObserver(GameObserver observer) {

  }
}
