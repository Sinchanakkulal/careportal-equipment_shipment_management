package controllers;

import play.mvc.Controller;
import play.mvc.Result;
import actions.UserContextAction;
import play.mvc.With;
import javax.inject.Inject;
import play.mvc.Http;
import play.libs.Json;


public class HomeController extends Controller {

    @Inject
    public HomeController() {}


    /** GET /  ->  the frontend home page */
    public Result index() {
        return redirect("/assets/index.html");
    }

    
    /** GET /api/auth/index  ->  200 when the cookie is valid, 401 otherwise */
    @With(UserContextAction.class)
    public Result check(Http.Request request) {
        String username = request.attrs().get(UserContextAction.USER_ID);
        return ok(Json.newObject()
                .put("status", 200)
                .put("message", "Valid session")
                .put("username", username));
    }
}   