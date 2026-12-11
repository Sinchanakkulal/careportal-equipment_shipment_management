package actions;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import javax.inject.Inject;

import play.libs.Json;
import play.libs.typedmap.TypedKey;
import play.mvc.Action;
import play.mvc.Http;
import play.mvc.Result;
import play.mvc.Results;
import services.JwtService;
import java.time.Duration;

/** Checks the login cookie, then attaches the logged-in username to the request. */
public class UserContextAction extends Action.Simple {

    /** Key used by controllers to read the user from the request */
    public static final TypedKey<String> USER_ID = TypedKey.create("userId");

    private final JwtService jwtService;

    @Inject
    public UserContextAction(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public CompletionStage<Result> call(Http.Request request) {
        // String token = request.cookie("token").map(Http.Cookie::value).orElse(null);
        // Optional<String> username = (token == null) ? Optional.empty() : jwtService.getUsername(token);

        String header = request.header("Authorization").orElse(null);
        String token = (header != null && header.startsWith("Bearer ")) ? header.substring(7).trim() : null;
        Optional<String> username = (token == null) ? Optional.empty() : jwtService.getUsername(token);
        
        if (username.isEmpty() || token == null) {
            // // 3. delete the bad cookie and answer 401
            // Http.Cookie expired = Http.Cookie.builder("token", "")
            //         .withPath("/")
            //         .withMaxAge(Duration.ZERO)
            //         .withHttpOnly(true)
            //         .withSecure(false)
            //         .withSameSite(Http.Cookie.SameSite.STRICT)
            //         .build();

            return CompletableFuture.completedFuture(Results.unauthorized(Json.newObject()
                    .put("status", 401)
                    .put("error", "Unauthorized")
                    .put("message", "Please log in.")));
                    // .withCookies(expired));
                    // .discardingCookie("token"));     // also removes a bad cookie
        }

        return delegate.call(request.addAttr(USER_ID, username.get()));
    }
}