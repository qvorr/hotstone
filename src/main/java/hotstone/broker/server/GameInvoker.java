package hotstone.broker.server;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import frds.broker.Invoker;
import frds.broker.ReplyObject;
import frds.broker.RequestObject;
import hotstone.broker.common.OperationNames;
import hotstone.framework.Card;
import hotstone.framework.Game;
import hotstone.framework.Hero;
import hotstone.framework.Player;
import jakarta.servlet.http.HttpServletResponse;

import java.util.ArrayList;
import java.util.List;

public class GameInvoker implements Invoker {
  private final Game game;
  private final NameSpace namespace;
  private final Gson gson = new Gson();

  public GameInvoker(Game game, NameSpace namespace) {
    this.game = game;
    this.namespace = namespace;
  }

    @Override
    public String handleRequest(String request) {
      RequestObject requestObject = gson.fromJson(request, RequestObject.class);
      JsonArray array = JsonParser.parseString(requestObject.getPayload()).getAsJsonArray();
      String objectId = requestObject.getObjectId();


      ReplyObject reply;
      try {
        reply = switch (requestObject.getOperationName()) {
          case OperationNames.GAME_GET_TURN_NUMBER ->
                  new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(game.getTurnNumber()));
          case OperationNames.GAME_GET_DECK_SIZE ->
                  new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(game.getDeckSize(gson.fromJson(array.get(0), Player.class))));
          case OperationNames.GAME_GET_PLAYER_IN_TURN ->
                  new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(game.getPlayerInTurn()));
          case OperationNames.GAME_GET_HAND_SIZE ->
                  new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(game.getHandSize(gson.fromJson(array.get(0), Player.class))));
          case OperationNames.GAME_GET_FIELD_SIZE ->
                  new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(game.getFieldSize(gson.fromJson(array.get(0), Player.class))));
          case OperationNames.GAME_GET_WINNER ->
                  new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(game.getWinner()));
          case OperationNames.GAME_GET_HERO ->
                  new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(getHero(gson.fromJson(array.get(0), Player.class))));
          case OperationNames.GAME_GET_CARD_IN_HAND -> new ReplyObject(HttpServletResponse.SC_OK,
                  gson.toJson(getCardInHand(gson.fromJson(array.get(0), Player.class),
                          (gson.fromJson(array.get(1), Integer.class)))));
          case OperationNames.GAME_GET_CARD_IN_FIELD -> new ReplyObject(HttpServletResponse.SC_OK,
                  gson.toJson(getCardInField(gson.fromJson(array.get(0), Player.class),
                          (gson.fromJson(array.get(1), Integer.class)))));
          case OperationNames.GAME_GET_HAND -> new ReplyObject(HttpServletResponse.SC_OK,
                  gson.toJson(getHand(gson.fromJson(array.get(0), Player.class))));
          case OperationNames.GAME_GET_FIELD -> new ReplyObject(HttpServletResponse.SC_OK,
                  gson.toJson(getField(gson.fromJson(array.get(0), Player.class))));
          case OperationNames.GAME_END_OF_TURN -> endTurn();
          case OperationNames.GAME_PLAY_CARD -> new ReplyObject(HttpServletResponse.SC_OK,
                  gson.toJson(game.playCard(
                          gson.fromJson(array.get(0), Player.class),
                          lookupCard(gson.fromJson(array.get(1), String.class)),
                          gson.fromJson(array.get(2), Integer.class)
                  )));
          case OperationNames.GAME_ATTACK_CARD -> new ReplyObject(HttpServletResponse.SC_OK,
                  gson.toJson(game.attackCard(
                          gson.fromJson(array.get(0), Player.class),
                          lookupCard(gson.fromJson(array.get(1), String.class)),
                          lookupCard(gson.fromJson(array.get(2), String.class))
                  )));
          case OperationNames.GAME_ATTACK_HERO -> new ReplyObject(HttpServletResponse.SC_OK,
                  gson.toJson(game.attackHero(
                          gson.fromJson(array.get(0), Player.class),
                          lookupCard(gson.fromJson(array.get(1), String.class))
                  )));
          case OperationNames.GAME_USE_POWER -> new ReplyObject(HttpServletResponse.SC_OK,
                  gson.toJson(game.usePower(
                          gson.fromJson(array.get(0), Player.class)
                  )));
          default -> new ReplyObject(HttpServletResponse.SC_NOT_IMPLEMENTED, "Something went wrong");
        };

      } catch (Exception e) {
        reply = new ReplyObject(HttpServletResponse.SC_NOT_IMPLEMENTED, e.getMessage());
      }

      return gson.toJson(reply);
    }
  private Card lookupCard(String objectId) {
    return namespace.lookupCard(objectId);
  }

  private Hero lookupHero(String objectId){
    return namespace.lookupHero(objectId);
  }

  private String getHero(Player who){
    Hero hero = game.getHero(who);
    return namespace.getHeroID(hero);
  }


  private String getCardInHand(Player who,  int indexInHand){
    Card card = game.getCardInHand(who, indexInHand);
    return namespace.getCardID(card);
  }

  private String getCardInField(Player who,  int indexInHand){
    Card card = game.getCardInField(who, indexInHand);
    return namespace.getCardID(card);
//    return null;
  }

  private List<String> getHand(Player who) {
    List<String> ids = new ArrayList<>();

    for (int i = 0; i < game.getHandSize(who); i++) {
      ids.add(getCardInHand(who, i));
    }

    return ids;
  }

  private List<String> getField(Player who) {
    List<String> ids = new ArrayList<>();

    for (int i = 0; i < game.getFieldSize(who); i++) {
      ids.add(getCardInField(who, i));
    }

    return ids;
  }

  private ReplyObject endTurn(){
    game.endTurn();
    return new ReplyObject(HttpServletResponse.SC_OK, null);
  }
}
