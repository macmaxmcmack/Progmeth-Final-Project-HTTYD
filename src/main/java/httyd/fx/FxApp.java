package httyd.fx;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * JavaFX application class: creates the shared game objects and opens the window.
 */
public final class FxApp extends Application {

    /** Created by JavaFX when the application starts. */
    public FxApp() {
    }

    @Override
    public void start(Stage stage) {
        GameContext context = GameContext.createDefault();
        GameWindow window = new GameWindow(stage, context);
        window.showMenu();
        stage.show();

        if (getParameters().getRaw().contains("--smoke")) {
            // used by the automatic build: wait a moment on another thread, then check the window and quit
            Thread checker = new Thread(() -> {
                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    return;
                }
                Platform.runLater(() -> {
                    boolean ok = stage.isShowing() && stage.getScene().getWidth() > 0;
                    System.out.println("smoke test " + (ok ? "OK" : "FAILED"));
                    System.exit(ok ? 0 : 1);
                });
            });
            checker.start();
        }
    }

    @Override
    public void stop() {
        System.exit(0);
    }
}
