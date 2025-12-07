package com.example.enemy;

import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public abstract class Entity {
    protected double x, y;
    protected double speed;
    protected ImageView sprite;

    public abstract void update();
    public abstract void render(Pane layer);


}