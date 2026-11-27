package hotstone.broker.server;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import frds.broker.Invoker;
import frds.broker.ReplyObject;
import frds.broker.RequestObject;
import hotstone.broker.common.OperationNames;
import hotstone.framework.Card;
import hotstone.framework.Hero;
import jakarta.servlet.http.HttpServletResponse;

public class CardInvoker implements Invoker {

    private final Gson gson;
    private final NameSpace namespace;
    public CardInvoker(NameSpace namespace){
       this.namespace = namespace;
        gson = new Gson();
    }

  @Override
  public String handleRequest(String request) {
    RequestObject requestObject = gson.fromJson(request, RequestObject.class);
    JsonArray array = JsonParser.parseString(requestObject.getPayload()).getAsJsonArray();
    String objectId = requestObject.getObjectId();

    ReplyObject reply;
    try {

      Card card = lookupCard(objectId);
      reply = switch (requestObject.getOperationName()) {
        case OperationNames.CARD_GET_NAME ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(card.getName()));
        case OperationNames.CARD_GET_MANA_COST ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(card.getManaCost()));
        case OperationNames.CARD_GET_ATTACK ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(card.getAttack()));
        case OperationNames.CARD_GET_HEALTH ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(card.getHealth()));
        case OperationNames.CARD_GET_OWNER ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(card.getOwner()));
        case OperationNames.CARD_IS_ACTIVE ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(card.isActive()));
        case OperationNames.CARD_GET_EFFECT_DESCRIPTION ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(card.getEffectDescription()));
        default ->
                new ReplyObject(HttpServletResponse.SC_NOT_IMPLEMENTED, "Something went wrong");
      };
    } catch (Exception e) {
      reply = new ReplyObject(HttpServletResponse.SC_NOT_IMPLEMENTED, e.getMessage());
    }

    return gson.toJson(reply);
  }
  private Card lookupCard(String objectId) {
    return namespace.lookupCard(objectId);
  }

}
