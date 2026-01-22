package io.github.some_example_name;

import java.util.ArrayList;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private Texture dukelingTexture, bgTexture, satanTexture;
    private Sprite satanSprite;
    private Music impend;
    private Sound flashbang, duke;
    private SpriteBatch spriteBatch;
    private FitViewport viewport;
    private Array<Sprite> dukelingDrops;
    private ArrayList<Float> dukelingTimers;
    private float dropTimer, moveTimer;
    private Rectangle satanRectangle;
    private Rectangle dukelingRectangle;
    private int lives;
    private float flashTimer = 0; 

    @Override
    public void create() {
        dukelingTexture = new Texture("dukeling-256.png");
        satanTexture = new Texture("doom.png");

        satanSprite = new Sprite(satanTexture);

        satanSprite.setSize(1, 1);

        bgTexture = new Texture("tuvalu.png");
        flashbang = Gdx.audio.newSound(Gdx.files.internal("flashbang.wav"));
        duke = Gdx.audio.newSound(Gdx.files.internal("duke.mp3"));
        impend = Gdx.audio.newMusic(Gdx.files.internal("impend.mp3"));

        spriteBatch = new SpriteBatch();
        viewport = new FitViewport(8, 8);

        dukelingDrops = new Array<>();
        dukelingTimers = new ArrayList<Float>();

        satanRectangle = new Rectangle();
        dukelingRectangle = new Rectangle();

        impend.setLooping(true);
        impend.setVolume(1f);
        impend.play();

        lives = 5;

        createDukeling();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true); // true centers the camera
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);
        spriteBatch.begin();

        float worldWidth = viewport.getWorldWidth(), worldHeight = viewport.getWorldHeight();

        spriteBatch.draw(bgTexture, 0, 0, worldWidth, worldHeight);
    
        for (Sprite dukelingSprite : dukelingDrops) {
            dukelingSprite.draw(spriteBatch);
        }

        satanSprite.draw(spriteBatch);

        spriteBatch.end();
    }

    private void createDukeling() {
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();
        Sprite dukelingSprite = new Sprite(dukelingTexture);
        dukelingSprite.setSize(1f, 1f);
        dukelingSprite.setX(MathUtils.random(0f, worldWidth - 1f)); 
        dukelingSprite.setY(worldHeight);
        dukelingDrops.add(dukelingSprite);
        dukelingTimers.add(new Float(Gdx.graphics.getDeltaTime() + MathUtils.random(0f, 1f)));
        duke.play();
    }

    private void input() {
        moveTimer -= Gdx.graphics.getDeltaTime();
        if (moveTimer > 0f) return; // prevent moving every frame
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            satanSprite.translateX(1f);
            moveTimer = 0.25f;
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            satanSprite.translateX(-1f);
            moveTimer = 0.25f;
        }
    }

    private void logic() {
        float satanWidth = satanSprite.getWidth();
        float satanHeight = satanSprite.getHeight();

        float worldWidth = viewport.getWorldWidth();

        satanSprite.setX(MathUtils.clamp(satanSprite.getX(), 0, worldWidth - satanWidth));

        float delta = Gdx.graphics.getDeltaTime();

        satanRectangle.set(satanSprite.getX(), satanSprite.getY(), satanWidth, satanHeight);

        for (int i = dukelingDrops.size - 1; i >= 0; i--) {
            Sprite dukelingSprite = dukelingDrops.get(i);

            float dropWidth = dukelingSprite.getWidth();
            float dropHeight = dukelingSprite.getHeight();

            float timer = dukelingTimers.get(i).floatValue() + delta;

            if (timer > 0.5f) {
                dukelingSprite.translateY(-dukelingSprite.getHeight());
                dukelingTimers.set(i, Float.valueOf(0));
            } else {
                dukelingTimers.set(i, Float.valueOf(timer));
            }

            dukelingRectangle.set(dukelingSprite.getX(), dukelingSprite.getY(), dropWidth, dropHeight);

            if (dukelingSprite.getY() < -dropHeight) { dukelingDrops.removeIndex(i); dukelingTimers.remove(i); }
            else if (satanRectangle.overlaps(dukelingRectangle)) {
                dukelingDrops.removeIndex(i);
                dukelingTimers.remove(i);
                flashbang.play(0.25f);
                lives -= 1;
                if (lives == 0) {
                    flashbang.play(2f);
                    impend.stop();
                }
            }
        }

        dropTimer += delta;
        if (dropTimer > 1f) {
            dropTimer = 0;
            createDukeling();
        }
    }

    @Override
    public void render() {
        if (lives == 0) {
            ScreenUtils.clear(Color.WHITE);
            flashTimer += Gdx.graphics.getDeltaTime(); 
            if (flashTimer >= 4f) { Gdx.app.exit(); }
        } else {
            input();
            logic();
            draw();   
        }
    }

    @Override
    public void dispose() {
        spriteBatch.dispose();
        satanTexture.dispose();
        dukelingTexture.dispose();
        bgTexture.dispose();
        impend.dispose();
        flashbang.dispose();
    }
}
