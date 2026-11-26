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

package hotstone.view.tool;

import hotstone.framework.Game;
import hotstone.framework.Player;
import hotstone.view.figure.HotStoneFigure;
import hotstone.view.figure.HotStoneFigureType;
import minidraw.framework.DrawingEditor;
import minidraw.framework.Figure;
import minidraw.framework.Tool;
import minidraw.standard.NullTool;

import java.awt.event.MouseEvent;

/** Dispatches remote-player input and refreshes the board after each action. */
public class RemotePlayStateTool extends NullTool {
  private final DrawingEditor editor;
  private final Game game;
  private final Player player;
  private final Tool nullTool = new NullTool();
  private Tool state = nullTool;
  private boolean refreshAfterMouseUp;

  public RemotePlayStateTool(DrawingEditor editor, Game game, Player player) {
    this.editor = editor;
    this.game = game;
    this.player = player;
  }

  @Override
  public void mouseDown(MouseEvent e, int x, int y) {
    Figure figure = editor.drawing().findFigure(e.getX(), e.getY());
    if (figure instanceof HotStoneFigure hotStoneFigure) {
      switch (hotStoneFigure.getType()) {
        case CARD_FIGURE -> state = new PlayCardTool(editor, game, player);
        case TURN_BUTTON -> state = new EndTurnTool(editor, game);
        case MINION_FIGURE -> state = new MinionAttackTool(editor, game, player);
        case HERO_FIGURE -> state = new UsePowerTool(editor, game, player);
        case OPPONENT_ACTION_BUTTON -> state = nullTool;
        case SWAP_BUTTON, WIN_BUTTON -> state = nullTool;
      }
      refreshAfterMouseUp = hotStoneFigure.getType() != HotStoneFigureType.WIN_BUTTON
              && hotStoneFigure.getType() != HotStoneFigureType.SWAP_BUTTON;
    } else {
      state = nullTool;
      refreshAfterMouseUp = false;
    }
    state.mouseDown(e, x, y);
  }

  @Override
  public void mouseUp(MouseEvent e, int x, int y) {
    state.mouseUp(e, x, y);
    state = nullTool;
    if (refreshAfterMouseUp) {
      editor.drawing().requestUpdate();
    }
    refreshAfterMouseUp = false;
  }

  @Override
  public void mouseDrag(MouseEvent e, int x, int y) {
    state.mouseDrag(e, x, y);
  }

  @Override
  public void mouseMove(MouseEvent e, int x, int y) {
    state.mouseMove(e, x, y);
  }
}
