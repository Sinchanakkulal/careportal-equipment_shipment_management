package controllers;

import javax.inject.Inject;

import actions.UserContextAction;
import common.ApiResponses;
import play.mvc.Controller;
import play.mvc.Result;
import play.mvc.With;
import services.ActivityService;

/** Read-only. There is deliberately no create, update or delete action here. */
@With(UserContextAction.class)
public class ActivityController extends Controller {

    private final ActivityService activityService;

    @Inject
    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

/** GET /api/activity  ->  200 (plain list, newest first) */
    public Result list() {
        return ApiResponses.ok(activityService.list());
    }
}