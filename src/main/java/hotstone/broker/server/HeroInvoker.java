package hotstone.broker.server;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import frds.broker.Invoker;
import frds.broker.ReplyObject;
import frds.broker.RequestObject;
import hotstone.broker.common.OperationNames;
import hotstone.framework.Hero;
import jakarta.servlet.http.HttpServletResponse;

public class HeroInvoker implements Invoker {
  private final Gson gson = new Gson();
  private final NameSpace namespace;

  public HeroInvoker(NameSpace namespace) {
    this.namespace = namespace;
  }

  @Override
  public String handleRequest(String request) {
    RequestObject requestObject = gson.fromJson(request, RequestObject.class);
    JsonArray array = JsonParser.parseString(requestObject.getPayload()).getAsJsonArray();
    String objectId = requestObject.getObjectId();

    ReplyObject reply;
    try {

      Hero hero = lookupHero(objectId);
      reply = switch (requestObject.getOperationName()) {
        case OperationNames.HERO_GET_MANA ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(hero.getMana()));
        case OperationNames.HERO_GET_HEALTH ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(hero.getHealth()));
        case OperationNames.HERO_GET_TYPE ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(hero.getType()));
        case OperationNames.HERO_GET_OWNER ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(hero.getOwner()));
        case OperationNames.HERO_GET_EFFECT_DESCRIPTION ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(hero.getEffectDescription()));
        case OperationNames.HERO_CAN_USE_POWER ->
                new ReplyObject(HttpServletResponse.SC_OK, gson.toJson(hero.canUsePower()));
        default ->
                new ReplyObject(HttpServletResponse.SC_NOT_IMPLEMENTED, "Something went wrong");
      };


    } catch (Exception e) {
      reply = new ReplyObject(HttpServletResponse.SC_NOT_IMPLEMENTED, e.getMessage());
    }

    return gson.toJson(reply);
  }
  private Hero lookupHero(String objectId){
    return namespace.lookupHero(objectId);
  }
}
