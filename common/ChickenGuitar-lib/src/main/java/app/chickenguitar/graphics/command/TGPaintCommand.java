package app.chickenguitar.graphics.command;

import app.chickenguitar.ui.resource.UIPainter;

public interface TGPaintCommand {

	void paint(UIPainter painter, float x, float y, float scale);

	float getMaximumX();

	float getMaximumY();

	float getMinimumX();

	float getMinimumY();
}
