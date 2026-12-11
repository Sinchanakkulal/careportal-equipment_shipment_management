package actions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import play.mvc.Action;
import play.mvc.Http;
import play.mvc.Result;
import play.mvc.Results;
import services.JwtService;

class UserContextActionTest {

    private JwtService jwtService;
    private Action<?> delegate;          // stands for "the controller method that runs next"
    private UserContextAction action;

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);

        delegate = mock(Action.class);
        when(delegate.call(any(Http.Request.class)))
                .thenReturn(CompletableFuture.completedFuture(Results.ok()));

        action = new UserContextAction(jwtService);
        action.delegate = delegate;
    }

    private Result callWith(String authorizationHeader) throws Exception {
        Http.RequestBuilder builder = new Http.RequestBuilder();
        if (authorizationHeader != null) {
            builder.header("Authorization", authorizationHeader);
        }
        return action.call(builder.build()).toCompletableFuture().get();
    }

    @Test
    void noAuthorizationHeaderGives401() throws Exception {
        Result result = callWith(null);

        assertEquals(401, result.status());
        verify(delegate, never()).call(any(Http.Request.class));
    }

    @Test
    void headerWithoutSpaceAfterBearerGives401() throws Exception {
        Result result = callWith("Bearergood-token");

        assertEquals(401, result.status());
        verify(jwtService, never()).getUsername(any());          // the token must not even be checked
    }

    @Test
    void invalidOrRevokedTokenGives401() throws Exception {
        when(jwtService.getUsername("bad-token")).thenReturn(Optional.empty());

        Result result = callWith("Bearer bad-token");

        assertEquals(401, result.status());
        verify(delegate, never()).call(any(Http.Request.class));
    }

    @Test
    void validTokenContinuesAndPassesTheUsername() throws Exception {
        when(jwtService.getUsername("good-token")).thenReturn(Optional.of("sinchana123"));

        Result result = callWith("Bearer good-token");

        assertEquals(200, result.status());

        ArgumentCaptor<Http.Request> captor = ArgumentCaptor.forClass(Http.Request.class);
        verify(delegate).call(captor.capture());
        assertEquals("sinchana123", captor.getValue().attrs().get(UserContextAction.USER_ID));
    }
}