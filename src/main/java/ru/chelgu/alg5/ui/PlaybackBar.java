package ru.chelgu.alg5.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Панель управления пошаговой визуализацией: шаг, авто, пауза, сброс, скорость. */
public final class PlaybackBar extends VBox {
    public interface Listener {
        void onStep(int index);

        void onReset();
    }

    private final Button reset = new Button("⟲  Сброс");
    private final Button back = new Button("‹  Назад");
    private final Button step = new Button("Шаг  ›");
    private final Button auto = new Button("▶  Авто");
    private final Button pause = new Button("⏸  Пауза");
    private final Button end = new Button("В конец  ⇥");
    private final Slider speed = new Slider(0.5, 3.0, 1.0);
    private final Label speedValue = Ui.label("1.0×", "speed-value");
    private final ProgressBar progress = new ProgressBar(0);
    private final Label counter = Ui.label("0 / 0", "playback-counter");
    private final Timeline timer = new Timeline(new KeyFrame(Duration.millis(780), event -> next()));

    private Listener listener;
    private int total;
    private int current = -1;
    private boolean playing;

    public PlaybackBar() {
        getStyleClass().add("playback-bar");
        setSpacing(8);

        reset.getStyleClass().addAll("transport-button");
        back.getStyleClass().addAll("transport-button");
        step.getStyleClass().addAll("transport-button", "step-button");
        auto.getStyleClass().addAll("transport-button", "auto-button");
        pause.getStyleClass().addAll("transport-button", "pause-button");
        end.getStyleClass().addAll("transport-button");
        reset.setTooltip(new Tooltip("Сбросить только визуализацию к состоянию до первого шага"));
        back.setTooltip(new Tooltip("Предыдущий шаг"));
        step.setTooltip(new Tooltip("Следующий шаг алгоритма"));
        auto.setTooltip(new Tooltip("Автоматическое воспроизведение"));
        pause.setTooltip(new Tooltip("Пауза"));
        end.setTooltip(new Tooltip("Перейти к последнему шагу"));
        progress.setTooltip(new Tooltip("Нажмите на полосу, чтобы перейти к нужному шагу"));

        reset.setOnAction(event -> reset());
        back.setOnAction(event -> previous());
        step.setOnAction(event -> next());
        auto.setOnAction(event -> play());
        pause.setOnAction(event -> stopAuto());
        end.setOnAction(event -> jumpTo(total - 1));
        progress.setOnMousePressed(event -> {
            if (total == 0) {
                return;
            }
            double width = progress.getWidth();
            if (width > 0) {
                int target = (int) Math.floor(event.getX() / width * total);
                jumpTo(Math.max(0, Math.min(total - 1, target)));
            }
        });

        speed.setPrefWidth(78);
        speed.setMinWidth(52);
        speed.getStyleClass().add("speed-slider");
        speed.valueProperty().addListener((obs, oldValue, newValue) -> {
            speedValue.setText(String.format(java.util.Locale.ROOT, "%.1f×", newValue.doubleValue()));
            timer.setRate(newValue.doubleValue());
        });
        speedValue.setMinWidth(38);

        Label speedLabel = Ui.label("Скорость", "speed-label");
        GridPane controls = new GridPane();
        controls.setHgap(6);
        controls.setAlignment(Pos.CENTER);
        controls.getStyleClass().add("playback-row");
        Button[] transportButtons = {reset, back, step, auto, pause, end};
        for (int i = 0; i < transportButtons.length; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / transportButtons.length);
            column.setHgrow(Priority.ALWAYS);
            column.setFillWidth(true);
            controls.getColumnConstraints().add(column);
            Button button = transportButtons[i];
            button.setMaxWidth(Double.MAX_VALUE);
            button.setMinHeight(36);
            GridPane.setHgrow(button, Priority.ALWAYS);
            controls.add(button, i, 0);
        }

        progress.setMaxWidth(Double.MAX_VALUE);
        progress.getStyleClass().add("step-progress");
        HBox progressRow = new HBox(8, speedLabel, speed, speedValue, progress, counter);
        progressRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(progress, Priority.ALWAYS);
        progressRow.getStyleClass().add("playback-progress-row");

        getChildren().addAll(controls, progressRow);

        timer.setCycleCount(Timeline.INDEFINITE);
        update();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setRun(int totalSteps) {
        this.total = Math.max(0, totalSteps);
        this.current = -1;
        stopAuto();
        update();
    }

    public void setCurrent(int index) {
        this.current = Math.max(-1, Math.min(index, total - 1));
        update();
    }

    public void reset() {
        stopAuto();
        current = -1;
        update();
        if (listener != null) {
            listener.onReset();
        }
    }

    public void next() {
        if (total == 0 || current >= total - 1) {
            stopAuto();
            return;
        }
        current++;
        update();
        if (listener != null) {
            listener.onStep(current);
        }
        if (current >= total - 1) {
            stopAuto();
        }
    }

    private void previous() {
        stopAuto();
        if (current <= 0) {
            current = -1;
            update();
            if (listener != null) {
                listener.onStep(-1);
            }
            return;
        }
        current--;
        update();
        if (listener != null) {
            listener.onStep(current);
        }
    }

    private void play() {
        if (total == 0) {
            return;
        }
        if (current >= total - 1) {
            reset();
        }
        if (current < 0) {
            next();
        }
        if (current >= total - 1) {
            return;
        }
        playing = true;
        timer.setRate(speed.getValue());
        timer.play();
        update();
    }

    public void stopAuto() {
        playing = false;
        timer.stop();
        update();
    }

    private void jumpTo(int index) {
        if (total == 0) {
            return;
        }
        stopAuto();
        current = Math.max(0, Math.min(index, total - 1));
        update();
        if (listener != null) {
            listener.onStep(current);
        }
    }

    private void update() {
        boolean hasRun = total > 0;
        reset.setDisable(!hasRun);
        back.setDisable(!hasRun || current <= 0);
        step.setDisable(!hasRun || current >= total - 1);
        auto.setDisable(!hasRun || playing || current >= total - 1);
        pause.setDisable(!playing);
        end.setDisable(!hasRun || current >= total - 1);
        counter.setText(Math.max(0, current + 1) + " / " + total);
        progress.setProgress(total == 0 ? 0 : (current + 1.0) / total);
    }
}
