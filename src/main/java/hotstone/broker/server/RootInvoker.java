package hotstone.broker.server;

import com.google.gson.Gson;
import frds.broker.Invoker;
import frds.broker.ReplyObject;
import frds.broker.RequestObject;
import hotstone.broker.common.OperationNames;
import hotstone.framework.Game;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

public class RootInvoker implements Invoker {
  private final Gson gson = new Gson();
  private final Map<String, Invoker> subInvokers;

  public RootInvoker(Game game, NameSpace namespace) {
    subInvokers = Map.of(
            OperationNames.GAME_PREFIX, new GameInvoker(game, namespace),
            OperationNames.CARD_PREFIX, new CardInvoker(namespace),
            OperationNames.HERO_PREFIX, new HeroInvoker(namespace));
  }

  @Override
  public String handleRequest(String request) {
    RequestObject requestObject = gson.fromJson(request, RequestObject.class);
    String operationName = requestObject.getOperationName();
    int separator = operationName.indexOf(OperationNames.SEPARATOR);
    String role = operationName.substring(0, separator);
    Invoker subInvoker = subInvokers.get(role);
    if (subInvoker == null) {
      return gson.toJson(new ReplyObject(
              HttpServletResponse.SC_NOT_IMPLEMENTED, "Unknown op prefix"));
    }
    return subInvoker.handleRequest(request);
  }
}
