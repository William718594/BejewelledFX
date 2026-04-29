package com.example.inventory;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.util.Random;

public class BejeweledFX extends Application {

    static final int SIZE = 8;
    static final int TILE_SIZE = 50;
    static final int EMPTY = -1;

    Rectangle[][] tiles = new Rectangle[SIZE][SIZE];
    int[][] board = new int[SIZE][SIZE];

    int selectedRow = -1;
    int selectedCol = -1;

    Random rand = new Random();

    Color[] colors = {
            Color.RED, Color.BLUE, Color.GREEN,
            Color.YELLOW, Color.PURPLE, Color.ORANGE
    };

    @Override
    public void start(Stage stage) {
        GridPane grid = new GridPane();

        initializeBoard(grid);

        Scene scene = new Scene(grid);
        stage.setTitle("Bejeweled FX");
        stage.setScene(scene);
        stage.show();
    }

    void initializeBoard(GridPane grid) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                board[row][col] = rand.nextInt(colors.length);

                Rectangle rect = new Rectangle(TILE_SIZE, TILE_SIZE);
                rect.setFill(colors[board[row][col]]);

                final int r = row;
                final int c = col;

                rect.setOnMouseClicked(e -> handleClick(r, c));

                tiles[row][col] = rect;
                grid.add(rect, col, row);
            }
        }
    }

    void handleClick(int row, int col) {
        if (selectedRow == -1) {
            selectedRow = row;
            selectedCol = col;
            tiles[row][col].setStroke(Color.WHITE);
            tiles[row][col].setStrokeWidth(3);
        } else {
            swap(selectedRow, selectedCol, row, col);

            tiles[selectedRow][selectedCol].setStroke(null);

            selectedRow = -1;
            selectedCol = -1;

            processMatches();
            refreshBoard();
        }
    }

    void swap(int r1, int c1, int r2, int c2) {
        int temp = board[r1][c1];
        board[r1][c1] = board[r2][c2];
        board[r2][c2] = temp;
    }

    void processMatches() {
        boolean foundMatch;

        do {
            foundMatch = markMatches();

            if (foundMatch) {
                applyGravity();
                refillBoard();
            }

        } while (foundMatch);
    }

    boolean markMatches() {
        boolean[][] toClear = new boolean[SIZE][SIZE];
        boolean found = false;

        // Check rows
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE - 2; col++) {
                int value = board[row][col];

                if (value != EMPTY &&
                        value == board[row][col + 1] &&
                        value == board[row][col + 2]) {

                    toClear[row][col] = true;
                    toClear[row][col + 1] = true;
                    toClear[row][col + 2] = true;
                    found = true;
                }
            }
        }

        // Check columns
        for (int col = 0; col < SIZE; col++) {
            for (int row = 0; row < SIZE - 2; row++) {
                int value = board[row][col];

                if (value != EMPTY &&
                        value == board[row + 1][col] &&
                        value == board[row + 2][col]) {

                    toClear[row][col] = true;
                    toClear[row + 1][col] = true;
                    toClear[row + 2][col] = true;
                    found = true;
                }
            }
        }

        // Clear matched tiles
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (toClear[row][col]) {
                    board[row][col] = EMPTY;
                }
            }
        }

        return found;
    }

    void applyGravity() {
        for (int col = 0; col < SIZE; col++) {

            int writeRow = SIZE - 1;

            for (int row = SIZE - 1; row >= 0; row--) {
                if (board[row][col] != EMPTY) {
                    board[writeRow][col] = board[row][col];

                    if (writeRow != row) {
                        board[row][col] = EMPTY;
                    }

                    writeRow--;
                }
            }

            while (writeRow >= 0) {
                board[writeRow][col] = EMPTY;
                writeRow--;
            }
        }
    }

    void refillBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == EMPTY) {
                    board[row][col] = rand.nextInt(colors.length);
                }
            }
        }
    }

    void refreshBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                if (board[row][col] == EMPTY) {
                    tiles[row][col].setFill(Color.BLACK);
                } else {
                    tiles[row][col].setFill(colors[board[row][col]]);
                }
            }
        }
    }

    public static void main(String[] args) {
        launch();
    }
}