import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import com.tgbot.Bot.handlerUnits.*;



public class Handler implements Function<Request, Response> {
    private Integer statusCode = 200;
    private Boolean isBase64Encoded = false;

    @Override
    public Response apply(Request request) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "text/plain");

        String name = request.queryStringParameters.get("name");
        return new Response(statusCode, headers, isBase64Encoded, String.format("Hello, %s!", name));
    }
}