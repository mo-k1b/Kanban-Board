package kanbanboard.storage;

import kanbanboard.model.CardData;

import java.util.List;

/**
 * Everything that is saved: the cards of the four columns (in their order) and the window settings.
 * "window" can be null when no window settings are known.
 */
public record SavedState(List<List<CardData>> columns, WindowSettings window) {
}