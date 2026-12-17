package quiz;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import web.Http;
import web.Json;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Receives the requests from quiz.html.
 *
 *   GET  /api/quiz            the current question and score
 *   POST /api/quiz/answer     choice = A, B, C, D, S (skip) or Q (quit)
 *   POST /api/quiz/next       go to the next question
 *   POST /api/quiz/restart    start a new game
 */
public class QuizApi implements HttpHandler {

    private QuizSession game = new QuizSession();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        Map<String, String> p = Http.params(ex);
        String message = null;
        switch (Http.route(ex, "/api/quiz")) {
            case "/":
                break;
            case "/answer": {
                String text = p.getOrDefault("choice", "").trim().toUpperCase();
                char choice = text.isEmpty() ? ' ' : text.charAt(0);
                message = game.answer(choice);
                break;
            }
            case "/next":
                if (game.answeredCurrent()) game.moveToNext();
                break;
            case "/restart":
                game = new QuizSession();          // the old object is left for the garbage collector
                break;
            default:
                Http.error(ex, 404, "Unknown action");
                return;
        }
        Http.json(ex, 200, state(message));
    }

    /** Everything the page needs to draw the board. */
    private Json.Raw state(String message) {
        Object question = null;
        if (!game.finished()) {
            List<Object> opts = new ArrayList<>();
            for (String[] o : game.options()) opts.add(Json.obj("label", o[0], "text", o[1]));
            question = Json.obj("number", game.index() + 1, "text", game.questionText(), "options", opts,
                    "answered", game.answeredCurrent(),
                    "correctAnswer", game.answeredCurrent() ? String.valueOf(game.correctAnswer()) : null);
        }
        Object result = null;
        if (game.finished()) {
            List<Object> rows = new ArrayList<>();
            for (String[] r : game.result()) rows.add(Json.obj("name", r[0], "value", r[1]));
            result = rows;
        }
        return Json.obj("total", game.total(), "score", game.score(), "maxScore", game.total() * QuizSession.MARKS_PER_Q,
                "right", game.rightCount(), "skipped", (int) game.skipped(), "lamps", game.lamps(),
                "seconds", game.elapsedSeconds(), "question", question, "result", result, "message", message);
    }
}
