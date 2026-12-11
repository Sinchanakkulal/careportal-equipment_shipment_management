package controllers;

import javax.inject.Inject;
import common.ApiResponses;
import common.JsonBody;
import dto.AuthRequest;
import dto.AuthResponse;
import services.AuthService;
import play.mvc.Controller;
import play.mvc.Http;
import play.mvc.Result;
import play.libs.Json;
import services.JwtService;


public class AuthController extends Controller {
    private final AuthService authService;
    private final JwtService jwtService;

    @Inject 
    public AuthController(AuthService authService,JwtService jwtService){
        this.authService = authService;
        this.jwtService = jwtService;
    }

    //post /api/auth/signup 
    public Result signup(Http.Request request){
        AuthRequest body = JsonBody.parse(request,AuthRequest.class);
        return ApiResponses.created(authService.signup(body));
    }

    //post /api/auth/login
    public Result login(Http.Request request){
        AuthRequest body = JsonBody.parse(request, AuthRequest.class);
        AuthResponse result = authService.login(body);

        if (result == null){
            return unauthorized(Json.newObject()
                .put("status",401)
                .put("error","Unauthorized")
                .put("message","Invalid username or password"));
        }

        // Http.Cookie cookie = Http.Cookie.builder("token",result.getToken())  //cookie name is "token" is created,add the JWT into this
        //     .withPath("/")      //cookie available for all the request throughout the website
        //     .withMaxAge(Duration.ofMinutes(60))     //cookie lifespan 60 minutes
        //     .withHttpOnly(true)                    //javascript cannot read the cookie ,browser automatically handle the cookie ,when making appropriate request
        //     .withSecure(false)
        //     .withSameSite(Http.Cookie.SameSite.STRICT)
        //     .build();     
        
        //token is not sent in the body,only in the cookie

        return ApiResponses.ok(
            new AuthResponse(
                result.getToken(), 
                result.getUsername(),
                result.getFullName()
            )
        );                 //.withCookies(cookie)
    }

    //post /api/auth/logout
    public Result logout(Http.Request request) {
        String header = request.header("Authorization").orElse(null);
        if(header != null && header.startsWith("Bearer ")){
            jwtService.revoke(header.substring(7).trim());
        }
        return ok(Json.newObject().put("message", "Logged out"));
    }
}
