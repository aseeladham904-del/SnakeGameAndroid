package com.example.snake;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Random;

public class SnakeView extends View {
    private static final int COLS = 20, ROWS = 28;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ArrayDeque<Cell> snake = new ArrayDeque<>();
    private final Random random = new Random();
    private Cell food;
    private int dx = 1, dy = 0, score = 0;
    private boolean running = true, gameOver = false;
    private long lastStep = 0;
    private float cell, left, top, downX, downY;
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (running && !gameOver) {
                step();
                invalidate();
                postDelayed(this, Math.max(75, 145 - score * 2));
            }
        }
    };

    public SnakeView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        reset();
    }

    private void reset() {
        snake.clear();
        snake.add(new Cell(9, 14));
        snake.add(new Cell(8, 14));
        snake.add(new Cell(7, 14));
        dx = 1; dy = 0; score = 0; gameOver = false; running = true;
        placeFood();
        removeCallbacks(ticker);
        postDelayed(ticker, 350);
        invalidate();
    }

    private void placeFood() {
        do {
            food = new Cell(random.nextInt(COLS), random.nextInt(ROWS));
        } while (contains(food.x, food.y));
    }

    private boolean contains(int x, int y) {
        for (Cell c : snake) if (c.x == x && c.y == y) return true;
        return false;
    }

    private void step() {
        Cell head = snake.peekFirst();
        int nx = head.x + dx, ny = head.y + dy;
        if (nx < 0 || nx >= COLS || ny < 0 || ny >= ROWS ||
                (contains(nx, ny) && !(nx == snake.peekLast().x && ny == snake.peekLast().y))) {
            gameOver = true;
            return;
        }
        snake.addFirst(new Cell(nx, ny));
        if (nx == food.x && ny == food.y) {
            score++;
            placeFood();
        } else {
            snake.removeLast();
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float usableH = getHeight() - dp(50);
        cell = Math.min(getWidth() / (float) COLS, usableH / (float) ROWS);
        left = (getWidth() - cell * COLS) / 2f;
        top = (usableH - cell * ROWS) / 2f + dp(8);

        paint.setColor(0xFF101820);
        canvas.drawColor(0xFF101820);

        paint.setColor(0xFF1B2A34);
        canvas.drawRoundRect(new RectF(left - 5, top - 5, left + cell*COLS + 5,
                top + cell*ROWS + 5), 18, 18, paint);

        paint.setColor(0xFF263B46);
        paint.setStrokeWidth(1);
        for (int x = 0; x <= COLS; x++)
            canvas.drawLine(left + x*cell, top, left + x*cell, top + ROWS*cell, paint);
        for (int y = 0; y <= ROWS; y++)
            canvas.drawLine(left, top + y*cell, left + COLS*cell, top + y*cell, paint);

        paint.setColor(0xFFFFC857);
        canvas.drawCircle(left + (food.x + .5f)*cell, top + (food.y + .5f)*cell,
                cell*.34f, paint);

        int index = 0;
        for (Cell c : snake) {
            paint.setColor(index++ == 0 ? 0xFF8CFFB5 : 0xFF39D98A);
            float pad = cell * .09f;
            canvas.drawRoundRect(new RectF(left+c.x*cell+pad, top+c.y*cell+pad,
                    left+(c.x+1)*cell-pad, top+(c.y+1)*cell-pad),
                    cell*.22f, cell*.22f, paint);
        }

        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(android.graphics.Typeface.create("sans-serif", 1));
        paint.setTextSize(dp(25));
        paint.setColor(0xFFFFFFFF);
        canvas.drawText("النقاط: " + score, getWidth()/2f, dp(38), paint);

        if (gameOver) {
            paint.setColor(0xCC081018);
            canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
            paint.setColor(0xFFFFFFFF);
            paint.setTextSize(dp(30));
            canvas.drawText("انتهت اللعبة", getWidth()/2f, getHeight()/2f - dp(12), paint);
            paint.setTextSize(dp(16));
            canvas.drawText("اضغط للعب من جديد", getWidth()/2f, getHeight()/2f + dp(25), paint);
        }
    }

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + .5f);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            downX = event.getX(); downY = event.getY();
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float sx = event.getX() - downX, sy = event.getY() - downY;
            if (gameOver || (Math.abs(sx) < dp(18) && Math.abs(sy) < dp(18))) {
                reset();
                return true;
            }
            if (Math.abs(sx) > Math.abs(sy)) {
                if (sx > 0 && dx == 0) { dx = 1; dy = 0; }
                else if (sx < 0 && dx == 0) { dx = -1; dy = 0; }
            } else {
                if (sy > 0 && dy == 0) { dx = 0; dy = 1; }
                else if (sy < 0 && dy == 0) { dx = 0; dy = -1; }
            }
            return true;
        }
        return true;
    }

    private static class Cell {
        final int x, y;
        Cell(int x, int y) { this.x = x; this.y = y; }
    }
}
