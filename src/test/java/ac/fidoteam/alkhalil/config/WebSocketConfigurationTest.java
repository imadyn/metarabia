package ac.fidoteam.alkhalil.config;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import ac.fidoteam.alkhalil.security.AuthoritiesConstants;
import ac.fidoteam.alkhalil.security.jwt.TokenProvider;
import io.github.jhipster.config.JHipsterProperties;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class WebSocketConfigurationTest {

    private TokenProvider tokenProvider;
    private ChannelInterceptor inboundInterceptor;

    private static class TestChannelRegistration extends ChannelRegistration {
        public List<ChannelInterceptor> getRegisteredInterceptors() {
            return super.getInterceptors();
        }
    }

    @BeforeEach
    public void setup() {
        JHipsterProperties jHipsterProperties = new JHipsterProperties();
        tokenProvider = new TokenProvider(jHipsterProperties);
        ReflectionTestUtils.setField(
            tokenProvider,
            "key",
            Keys.hmacShaKeyFor(
                Decoders.BASE64.decode("fd54a45s65fds737b9aafcb3412e07ed99b267f33413274720ddbb7f6c5e64e9f14075f2d7ed041592f0b7657baf8")
            )
        );
        ReflectionTestUtils.setField(tokenProvider, "tokenValidityInMilliseconds", 60000L);

        WebSocketConfiguration configuration = new WebSocketConfiguration(jHipsterProperties, tokenProvider);
        TestChannelRegistration registration = new TestChannelRegistration();
        configuration.configureClientInboundChannel(registration);
        inboundInterceptor = registration.getRegisteredInterceptors().get(0);
    }

    @Test
    public void connectWithValidXAuthorizationSetsUserPrincipal() {
        String jwt = createToken("alice");
        StompHeaderAccessor accessor = createConnectAccessor("X-Authorization", "Bearer " + jwt);
        Message<byte[]> msg = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        inboundInterceptor.preSend(msg, mock(MessageChannel.class));

        assertThat(accessor.getUser()).isNotNull();
        assertThat(accessor.getUser().getName()).isEqualTo("alice");
    }

    @Test
    public void connectWithValidAuthorizationFallbackSetsUserPrincipal() {
        String jwt = createToken("bob");
        StompHeaderAccessor accessor = createConnectAccessor("Authorization", "Bearer " + jwt);
        Message<byte[]> msg = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        inboundInterceptor.preSend(msg, mock(MessageChannel.class));

        assertThat(accessor.getUser()).isNotNull();
        assertThat(accessor.getUser().getName()).isEqualTo("bob");
    }

    @Test
    public void connectWithoutOrInvalidHeaderDoesNotThrowAndLeavesUserNull() {
        StompHeaderAccessor missingHeader = createConnectAccessor(null, null);
        inboundInterceptor.preSend(MessageBuilder.createMessage(new byte[0], missingHeader.getMessageHeaders()), mock(MessageChannel.class));
        assertThat(missingHeader.getUser()).isNull();

        StompHeaderAccessor badScheme = createConnectAccessor("X-Authorization", "Basic abc");
        inboundInterceptor.preSend(MessageBuilder.createMessage(new byte[0], badScheme.getMessageHeaders()), mock(MessageChannel.class));
        assertThat(badScheme.getUser()).isNull();

        StompHeaderAccessor badJwt = createConnectAccessor("X-Authorization", "Bearer invalid.jwt.token");
        inboundInterceptor.preSend(MessageBuilder.createMessage(new byte[0], badJwt.getMessageHeaders()), mock(MessageChannel.class));
        assertThat(badJwt.getUser()).isNull();
    }

    private String createToken(String username) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
            username,
            "password",
            Collections.singletonList(new SimpleGrantedAuthority(AuthoritiesConstants.USER))
        );
        return tokenProvider.createToken(auth, false);
    }

    private StompHeaderAccessor createConnectAccessor(String headerName, String headerValue) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        accessor.setLeaveMutable(true);
        if (headerName != null && headerValue != null) {
            accessor.setNativeHeader(headerName, headerValue);
        }
        return accessor;
    }
}
